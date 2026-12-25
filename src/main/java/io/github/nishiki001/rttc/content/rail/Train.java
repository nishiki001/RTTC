package io.github.nishiki001.rttc.content.rail;

import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.PoweredRailBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Carts that hang together. The one in front moves on the rails like any cart of vanilla's; the others are put on the way it took, each
 * at a fixed distance behind the one before. So they always take the same turns, and nothing can swing or tear. When the train goes the
 * other way, its last cart becomes the first. Not saved: the way is found again from where the carts stand.
 */
final class Train {
    /** So that all of it fits into the 3 x 3 chunks around its locomotive. */
    static final int MOST = 10;
    /** Along the rails, from the middle of a cart to the middle of the next. */
    private static final double DISTANCE = 1.6;
    /** How fast a cart that is too far behind gets closer, in blocks a tick. */
    private static final double CATCH_UP = 0.1;
    private static final double ACCELERATION = 0.02;
    /** Vanilla slows down a cart with somebody in it when it moves. */
    private static final double RIDDEN = 0.75;
    /** In blocks a tick: one that is slower than that, or stands, is expected to go on like this. */
    private static final double SLOW = 0.2;
    private static final double LITTLE = 1.0E-4, FAR = 3;
    /** In a station: how often it looks into the carts, how long nothing must happen there, and how hard it pushes a train off. */
    private static final int LOOK_INTERVAL = 20, QUIET = 100;
    private static final double PUSH = 0.3;
    /** Ticks that a cart needs at most to notice a portal. */
    private static final int NOTICE = 5;
    /** From the middle of the last rail; from there it touches the portal. */
    private static final double AT_PORTAL = 0.3;

    /** The first one is in front. */
    final List<AbstractMinecart> carts;
    /** Whether a cart is missing at one end, because it isn't loaded. Then the train stands still. */
    final boolean incomplete;
    private final Vec3[] held;
    int waited;

    /** Where the first cart was, latest first; and how far back on that the others are. */
    private Deque<Vec3> way = new ArrayDeque<>();
    private double[] behind;
    private Vec3 ahead; // which way the first one goes, horizontal
    /** Which way each one went in the last tick, or zero. */
    private Vec3[] before;
    private double speed;
    private boolean driven; // by a locomotive, in this tick
    private final Maglev maglev = new Maglev();
    private double glided; // on it in the last tick
    private boolean stopped; // by a signal or in a station

    /** Where the first cart is or has just been, whether it may leave, and how long nothing has changed in the carts. */
    @Nullable
    private BlockPos station;
    private boolean mayLeave;
    private double push; // to get it off, less than 0 if backwards
    private int quiet, here, cargo;

    /** The signal under the first cart and the way it leads, and the ticks until it asks again; 0 if it may go. */
    @Nullable
    private Signals.End signal;
    private int waitsFor;

    final Autopilot autopilot;

    /** The last one that {@link Tracks} has heard of. */
    private static final DyeColor[] BRIGHT = {DyeColor.RED, DyeColor.YELLOW, DyeColor.BLUE, DyeColor.LIME, DyeColor.ORANGE, DyeColor.LIGHT_BLUE, DyeColor.MAGENTA};
    private long square = ChunkPos.INVALID_CHUNK_POS;

    /** It stands at a signal that lets nobody through this way. */
    private boolean wrongWay;

    /** If it couldn't go through a portal, why not, and for how long it waits. */
    @Nullable
    private String problem;
    private int waitsAtPortal;

    Train(List<AbstractMinecart> carts, boolean incomplete) {
        this(carts, incomplete, new Autopilot());
        this.ahead = carts.size() > 1 ? horizontal(this.held[0].subtract(this.held[1])) : Vec3.ZERO;
    }

    /** The one that was before, on the other side of a portal. */
    Train(List<AbstractMinecart> carts, boolean incomplete, Train before, Vec3 ahead) {
        this(carts, incomplete, before.autopilot);
        this.ahead = ahead;
        this.speed = before.speed;
    }

    private Train(List<AbstractMinecart> carts, boolean incomplete, Autopilot autopilot) {
        this.autopilot = autopilot;
        this.carts = carts;
        this.incomplete = incomplete;
        this.held = carts.stream().map(AbstractMinecart::position).toArray(Vec3[]::new);
        this.before = new Vec3[carts.size()];
        Arrays.fill(this.before, Vec3.ZERO);
        findWay();
    }

    private void findWay() {
        this.way.clear();
        this.behind = new double[this.carts.size()];
        for (int i = 0; i < this.behind.length; i++) {
            Vec3 pos = this.carts.get(i).position();
            this.behind[i] = i == 0 ? 0 : this.behind[i - 1] + pos.distanceTo(this.way.getLast());
            this.way.addLast(pos);
        }
    }

    private static Vec3 horizontal(Vec3 vec) {
        return vec.multiply(1, 0, 1).normalize();
    }

    /** After all carts have had their tick. */
    void tick() {
        if (this.incomplete) {
            for (int i = 0; i < this.held.length; i++) {
                AbstractMinecart cart = this.carts.get(i);
                cart.setDeltaMovement(Vec3.ZERO);
                if (!cart.position().equals(this.held[i])) {
                    cart.setPos(this.held[i]);
                }
            }
            return;
        }
        AbstractMinecart first = this.carts.getFirst();
        if (this.stopped) {
            first.setPos(this.way.getFirst()); // or it would creep down a slope
        }
        double moved = advance(first);
        Locomotive pilot = pilot();
        if (pilot == null) {
            this.autopilot.forget(); // others may have the platform
        }
        double speed = speed(first, moved, pilot);
        if (this.stopped) {
            this.speed = 0;
            this.maglev.stop();
            first.setDeltaMovement(Vec3.ZERO);
            follow(moved);
            return;
        }
        if (moved == 0 && speed == 0) {
            this.speed = 0;
            this.maglev.stop();
            first.setDeltaMovement(0, first.getDeltaMovement().y, 0);
            return;
        }
        if (speed < 0) {
            turnAround();
            this.maglev.stop();
            first = this.carts.getFirst();
            moved = 0;
        }
        this.speed = Math.abs(speed);
        this.glided = this.maglev.move(this.carts, this.ahead, this.speed, this.driven ? glider() : null);
        if (this.glided > 0) {
            first.setPos(first.position().add(this.ahead.scale(this.glided)));
            this.way.addFirst(first.position());
        }
        follow(moved + this.glided);
        first.setDeltaMovement(this.ahead.x * this.speed, first.getDeltaMovement().y, this.ahead.z * this.speed);
    }

    /** Remembers where the first cart is now, and returns how far that is from where it was. */
    private double advance(AbstractMinecart first) {
        double moved = first.position().distanceTo(this.way.getFirst());
        if (moved > FAR) { // somebody has moved it
            findWay();
            return 0;
        }
        if (moved < LITTLE) {
            return 0;
        }
        this.way.addFirst(first.position());
        long square = Tracks.square(first.blockPosition());
        if (square != this.square) {
            ServerLevel level = (ServerLevel) first.level();
            Tracks.of(level).drives(square, this.square, line(), level.getGameTime());
            this.square = square;
        }
        return moved;
    }

    /** How fast it goes on, less than 0 if backwards. */
    private double speed(AbstractMinecart first, double moved, @Nullable Locomotive pilot) {
        Vec3 motion = first.getDeltaMovement();
        double speed = motion.horizontalDistance();
        if (speed < LITTLE) {
            speed = 0;
        } else {
            Vec3 direction = horizontal(motion);
            if (this.ahead.equals(Vec3.ZERO) || direction.dot(this.ahead) > -0.1) { // it can be 0 in a curve
                this.ahead = direction;
            } else {
                speed = -speed;
            }
        }
        this.driven = false;
        int pull = 0;
        boolean engines = false;
        double pushes = 0; // what slopes and players did to the others
        for (int i = 0; i < this.carts.size(); i++) {
            AbstractMinecart cart = this.carts.get(i);
            Vec3 direction = direction(i);
            if (i > 0) {
                pushes += cart.getDeltaMovement().dot(direction);
                cart.setDeltaMovement(Vec3.ZERO);
            }
            Vec3 heading = cart instanceof PaintedCart painted ? painted.follow(this.before[i].equals(Vec3.ZERO) ? direction : this.before[i], direction) : Vec3.ZERO;
            if (cart instanceof Locomotive engine) {
                if (this.ahead.equals(Vec3.ZERO)) {
                    this.ahead = heading;
                }
                engines = true;
                pull += !engine.isRunning() ? 0 : heading.dot(direction) < 0 ? -1 : 1;
            }
            this.before[i] = direction;
        }
        this.waitsAtPortal = pull < 0 ? 0 : this.waitsAtPortal;
        this.stopped = pull >= 0 && (waitsAtPortal(first) || (pull > 0 || !engines) && (waitsInStation(first, engines, pilot) || waitsForWay(pilot) || waitsAtSignal(first, engines)) || pull > 0 && (isSignal(first) || first instanceof TunnelBore bore && bore.isRunning() && bore.dig(this.carts)));
        if (this.stopped) {
            return 0;
        }
        if (pilot != null && (moved > 0 || pilot.hasFuel())) { // without fuel it isn't lost
            this.autopilot.steer((ServerLevel) first.level(), first, moved + this.glided);
        }
        if (this.push != 0) {
            speed = this.push;
            this.push = 0;
            return speed;
        }
        if (pull != 0 && burn()) {
            this.driven = true;
            double most = first.getMaxSpeedWithRail() / (first.isVehicle() ? RIDDEN : 1);
            double before = moved < this.speed * RIDDEN / 2 ? Math.min(moved, this.speed) : this.speed; // something is in the way
            before = speed < 0 ? speed : before;
            return Mth.clamp(before + Math.signum(pull) * ACCELERATION, -most, most);
        }
        speed += pushes / this.carts.size();
        return Math.abs(speed) < LITTLE ? 0 : speed;
    }

    /** Which way a cart goes: to the one before, or like that one if both are in the same place. */
    private Vec3 direction(int cart) {
        Vec3 direction = cart == 0 ? this.ahead : horizontal(this.carts.get(cart - 1).position().subtract(this.carts.get(cart).position()));
        return cart > 0 && direction.equals(Vec3.ZERO) ? direction(cart - 1) : direction;
    }

    Direction direction() {
        return Direction.getNearest(this.ahead.x, 0, this.ahead.z);
    }

    double speed() {
        return this.speed;
    }

    /** Before it comes out of a portal, where all of it goes that way. */
    void turnCarts(Vec3 ahead) {
        for (int i = 0; i < this.carts.size(); i++) {
            if (this.carts.get(i) instanceof PaintedCart cart) {
                cart.turn(cart.heading().dot(direction(i)) < 0 ? ahead.scale(-1) : ahead);
            }
        }
    }

    /** It couldn't go through, and tries again after that many ticks. The first cart must not wait in the portal, where it has no rail. */
    void waitAtPortal(String problem, int ticks) {
        AbstractMinecart first = this.carts.getFirst();
        BlockPos last = first.getCurrentRailPosition().relative(direction().getOpposite());
        if (!BaseRailBlock.isRail(first.level(), first.getCurrentRailPosition()) && BaseRailBlock.isRail(first.level(), last)) {
            first.setPos(Vec3.atBottomCenterOf(last).add(0, 0.0625, 0).add(this.ahead.scale(AT_PORTAL)));
            findWay();
        }
        this.problem = problem;
        this.waitsAtPortal = ticks;
    }

    private boolean waitsAtPortal(AbstractMinecart first) {
        if (this.waitsAtPortal <= 0) {
            this.problem = null;
            return false;
        }
        if (--this.waitsAtPortal == NOTICE) {
            first.setPortalCooldown(0); // then it soon touches the portal again, if that is still there
        }
        return true;
    }

    @Nullable
    String problem() {
        return this.wrongWay ? "wrong_way" : this.problem;
    }

    /** The locomotive with the schedule, if it runs. */
    @Nullable
    private Locomotive pilot() {
        for (AbstractMinecart cart : this.carts) {
            if (cart instanceof Locomotive engine && engine.isRunning() && engine.nextStop() != null) {
                return engine;
            }
        }
        return null;
    }

    /** The locomotive that can glide just now. */
    @Nullable
    private SuperconductingLocomotive glider() {
        for (AbstractMinecart cart : this.carts) {
            if (cart instanceof SuperconductingLocomotive engine && engine.canGlide()) {
                return engine;
            }
        }
        return null;
    }

    /** The dye of its line on the map: that of its locomotive, or one of the bright ones that stays the same for this train. */
    private int line() {
        for (AbstractMinecart cart : this.carts) {
            if (cart instanceof Locomotive locomotive) {
                return locomotive.color() > 0 ? locomotive.color() - 1 : BRIGHT[Math.floorMod(locomotive.getUUID().hashCode(), BRIGHT.length)].getId();
            }
        }
        return DyeColor.LIGHT_GRAY.getId();
    }

    /** For the map. */
    Trains.Place place() {
        Locomotive pilot = pilot();
        return new Trains.Place(this.carts.getFirst().position(), line(), pilot == null ? "" : pilot.nextStop().station());
    }

    /** For the board at a station: null if this train doesn't go there next. */
    @Nullable
    Timetable.Visitor visits(String station) {
        Locomotive pilot = pilot();
        if (pilot == null || !pilot.nextStop().station().equals(station)) {
            return null;
        }
        double left = this.autopilot.left();
        int ticks = this.station != null && !this.mayLeave && station.equals(Stations.of((ServerLevel) pilot.level()).name(this.station)) ? 0
                : left < 0 ? Timetable.Visitor.SOMETIME : 1 + (int) (left / Math.max(this.speed + this.maglev.glide(), SLOW));
        return new Timetable.Visitor(pilot.stopAfterNext().station(), ticks);
    }

    /** Until the way to the next stop is known. */
    private boolean waitsForWay(@Nullable Locomotive pilot) {
        ServerLevel level = (ServerLevel) this.carts.getFirst().level();
        return pilot != null && !this.autopilot.knowsWay(level, this.carts, this.ahead, pilot.nextStop().station(), pos -> Trains.isTaken(level.getServer(), pos, this));
    }

    /** Whether one of its carts stands there, or it is on its way there. */
    boolean takes(GlobalPos station) {
        return station.equals(this.autopilot.goal()) || this.carts.stream().anyMatch(c -> c.level().dimension().equals(station.dimension()) && c.getCurrentRailPosition().equals(station.pos()));
    }

    Component describe(Schedule.Stop stop) {
        return this.autopilot.describe(stop.station());
    }

    /** Until no other train is on the stretch ahead. */
    private boolean waitsAtSignal(AbstractMinecart first, boolean pulled) {
        BlockPos pos = first.getCurrentRailPosition();
        ServerLevel level = (ServerLevel) first.level();
        BlockState state = level.getBlockState(pos);
        this.wrongWay = false;
        if (!state.is(ModBlocks.SIGNAL_RAIL)) {
            this.signal = null;
            return false;
        }
        Direction side = Direction.getNearest(this.ahead.x, 0, this.ahead.z);
        if (!SignalRailBlock.lets(state, side)) {
            this.wrongWay = true;
            this.signal = null;
            this.autopilot.leaveRoute(); // somebody has turned the signal since; there may be another way
            return true;
        }
        if (this.signal == null || !this.signal.signal().equals(pos) || this.signal.side() != side) {
            this.signal = new Signals.End(pos, side);
            this.waitsFor = -1;
        }
        if (this.waitsFor == 0) {
            return false;
        }
        boolean red = this.waitsFor > 0;
        if (--this.waitsFor <= 0) {
            this.waitsFor = Signals.of(level).enter(level, this.carts, pos, side);
            SignalRailBlock.show(level, pos, this.waitsFor > 0);
            if (red && this.waitsFor == 0 && !pulled) {
                this.push = PUSH;
            }
        }
        return this.waitsFor > 0;
    }

    /** Until nothing has been put into the carts or taken out for a while, or redstone says go. With a schedule only at the next stop, and for what that says. */
    private boolean waitsInStation(AbstractMinecart first, boolean pulled, @Nullable Locomotive pilot) {
        BlockPos pos = first.getCurrentRailPosition();
        if (!first.level().getBlockState(pos).is(ModBlocks.STATION_RAIL)) {
            this.station = null;
            return false;
        }
        if (!pos.equals(this.station)) {
            this.station = pos;
            this.mayLeave = false;
            this.quiet = 0;
            this.here = 0;
            this.cargo = cargo();
        }
        ServerLevel level = (ServerLevel) first.level();
        if (this.mayLeave || pilot != null && !pilot.nextStop().station().equals(Stations.of(level).name(pos))) {
            return false;
        }
        if (this.here == 0 && Stations.of(level).name(pos) != null) {
            announce(Component.translatable("message.rttc.station.name", Stations.of(level).name(pos)));
        }
        if (this.here++ % LOOK_INTERVAL == 0) {
            Timetable.of(level).waits(pos, level.getGameTime());
        }
        boolean signal = level.hasNeighborSignal(pos);
        if (!signal && ++this.quiet % LOOK_INTERVAL == 0) {
            int cargo = cargo();
            if (cargo != this.cargo) {
                this.cargo = cargo;
                this.quiet = 0;
            }
        }
        this.mayLeave = signal || (pilot == null ? this.quiet >= QUIET : isDone(pilot.nextStop().leave()));
        if (this.mayLeave) {
            Timetable.of(level).leaves(pos);
            if (pilot == null) {
                leave(first, pos, pulled);
            } else {
                pilot.goOn();
                this.autopilot.forget();
                announce(Component.translatable("message.rttc.schedule.next", pilot.nextStop().station()));
            }
        }
        return !this.mayLeave;
    }

    /** To everybody on board. */
    private void announce(Component text) {
        for (AbstractMinecart cart : this.carts) {
            for (Entity passenger : cart.getPassengers()) {
                if (passenger instanceof Player player) {
                    player.displayClientMessage(text, true);
                    player.playNotifySound(SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.NEUTRAL, 0.5F, 1.2F);
                }
            }
        }
    }

    private boolean isDone(Schedule.Leave leave) {
        return switch (leave) {
            case DONE -> this.quiet >= QUIET;
            case SIGNAL -> false;
            case FULL -> this.here % LOOK_INTERVAL == 0 && this.carts.stream().allMatch(c -> c instanceof Locomotive || Cargo.isFull(c));
            case EMPTY -> this.here % LOOK_INTERVAL == 0 && this.carts.stream().noneMatch(Cargo::isLoaded);
            default -> this.here >= leave.seconds * SharedConstants.TICKS_PER_SECOND;
        };
    }

    /** Back where it came from if the rails end here. Without a locomotive it gets a push. */
    private void leave(AbstractMinecart first, BlockPos pos, boolean pulled) {
        BlockPos next = pos.relative(Direction.getNearest(this.ahead.x, 0, this.ahead.z));
        boolean ends = BlockPos.betweenClosedStream(next.below(), next.above()).noneMatch(p -> BaseRailBlock.isRail(first.level(), p));
        if (pulled && ends) {
            this.carts.forEach(c -> {
                if (c instanceof Locomotive engine) {
                    engine.turnAround();
                }
            });
        } else if (!pulled) {
            this.push = ends ? -PUSH : PUSH;
        }
    }

    /** Changes when anything in the carts does. */
    private int cargo() {
        int hash = 0;
        for (AbstractMinecart cart : this.carts) {
            hash = 31 * hash + Cargo.hash(cart);
        }
        return hash;
    }

    /** Like for all carts, a powered rail without power is a stop. */
    private static boolean isSignal(AbstractMinecart first) {
        BlockState rail = first.level().getBlockState(first.getCurrentRailPosition());
        return rail.getBlock() instanceof PoweredRailBlock powered && !powered.isActivatorRail() && !rail.getValue(PoweredRailBlock.POWERED);
    }

    /** All its locomotives pull together: they go on or stop when this one does, and pull the same way. */
    void drive(Locomotive leader) {
        int way = way(leader);
        for (AbstractMinecart cart : this.carts) {
            if (cart instanceof Locomotive engine && engine != leader) {
                if (leader.isRunning() && way(engine) != way) {
                    engine.turnAround();
                }
                engine.setRunning(leader.isRunning());
            }
        }
    }

    /** 1 if its front points to the first cart, or -1. */
    private int way(Locomotive engine) {
        int i = this.carts.indexOf(engine);
        return engine.heading().dot(direction(i)) < 0 ? -1 : 1;
    }

    private boolean burn() {
        boolean burns = false;
        for (AbstractMinecart cart : this.carts) {
            burns |= cart instanceof Locomotive engine && engine.burn();
        }
        return burns;
    }

    private void turnAround() {
        int last = this.carts.size() - 1;
        Vec3[] before = this.before.clone();
        Arrays.setAll(this.before, i -> before[last - i].scale(-1));
        if (last == 0) {
            this.ahead = this.ahead.scale(-1);
            return;
        }
        Vec3 end = this.carts.get(last).position();
        this.ahead = horizontal(end.subtract(this.carts.get(last - 1).position()));
        double length = this.behind[last];
        double[] turned = new double[last + 1];
        for (int i = 0; i <= last; i++) {
            turned[i] = length - this.behind[last - i];
        }
        this.behind = turned;
        Collections.reverse(this.carts);
        List<Vec3> way = new ArrayList<>(this.way); // it ends at the last cart or just behind it
        if (way.size() > 1) {
            way.removeLast();
        }
        way.add(end);
        Collections.reverse(way);
        this.way = new ArrayDeque<>(way);
    }

    /** Puts the others where they belong and forgets the way behind the last one. */
    private void follow(double moved) {
        if (this.carts.size() == 1) {
            while (this.way.size() > 1) {
                this.way.removeLast();
            }
            return;
        }
        Iterator<Vec3> points = this.way.iterator();
        Vec3 from = points.next(), to = points.next();
        double passed = 0, length = from.distanceTo(to);
        int used = 2;
        for (int i = 1; i < this.behind.length; i++) {
            double stands = this.behind[i] + moved, target = this.behind[i - 1] + DISTANCE;
            this.behind[i] = stands <= target ? stands : Math.max(target, stands - moved - CATCH_UP);
            while (passed + length < this.behind[i] && points.hasNext()) {
                passed += length;
                from = to;
                to = points.next();
                length = from.distanceTo(to);
                used++;
            }
            AbstractMinecart cart = this.carts.get(i);
            Vec3 pos = length < LITTLE ? to : from.lerp(to, Math.min(1, (this.behind[i] - passed) / length));
            if (pos.distanceToSqr(cart.position()) > LITTLE * LITTLE) {
                cart.setPos(pos);
                cart.setYRot((float) Math.toDegrees(Mth.atan2(from.z - to.z, from.x - to.x)));
            }
        }
        while (this.way.size() > used) {
            this.way.removeLast();
        }
    }

    /** Whether everything where the missing cart must be is loaded; then it doesn't exist any more. */
    boolean isMissingForGood() {
        return this.carts.stream().allMatch(c -> BlockPos.betweenClosedStream(c.blockPosition().offset(-3, 0, -3), c.blockPosition().offset(3, 0, 3))
                .allMatch(p -> Trains.areEntitiesLoaded(c, p)));
    }
}
