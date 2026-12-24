package io.github.nishiki001.rttc.content.rail;

import io.github.nishiki001.rttc.registry.ModAttachments;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.world.chunk.TicketHelper;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.EntityTravelToDimensionEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import org.jetbrains.annotations.Nullable;

/** All trains in a level: found when a coupled cart or a locomotive comes, and found again when one goes. Single vanilla carts cost nothing. */
public final class Trains {
    /** Slower than this is standing. */
    private static final double STANDS = 0.01;
    /** How close carts must be to couple them. */
    private static final double REACH = 2.5;
    /** Ticks until a cart that can't be found is given up. */
    private static final int PATIENCE = 40;
    /** The same for a locomotive that kept chunks loaded, after the world has started. */
    private static final int CLAIM_PATIENCE = 1200;
    /** Ticks until a train tries again to get through a portal. */
    private static final int TRY_PORTAL = 60, TRY_SOON = 10;

    private final ServerLevel level;
    private final Map<AbstractMinecart, Train> byCart = new IdentityHashMap<>();
    private final Set<Train> trains = new LinkedHashSet<>();
    /** Chunks that were kept loaded when the world was saved, by the locomotive that must still be there. */
    private final Map<UUID, LongSet> claims = new HashMap<>();
    private int claimedFor;
    /** With the first cart in a portal, in this tick. */
    private final Set<Train> atPortals = new LinkedHashSet<>();
    private boolean crossing;
    private final Set<AbstractMinecart> alone = new LinkedHashSet<>(); // to look at in this tick

    public Trains(ServerLevel level) {
        this.level = level;
    }

    private static Trains of(ServerLevel level) {
        return level.getData(ModAttachments.TRAINS);
    }

    /** All carts of the train that has one in here, or a single one, or none while they roll. */
    static List<AbstractMinecart> standing(ServerLevel level, AABB place) {
        List<AbstractMinecart> here = level.getEntitiesOfClass(AbstractMinecart.class, place);
        if (here.isEmpty()) {
            return here;
        }
        List<AbstractMinecart> train = trainOf(here.getFirst()), carts = train.isEmpty() ? here : train;
        return carts.stream().allMatch(cart -> cart.getDeltaMovement().horizontalDistance() < STANDS) ? carts : List.of();
    }

    /** Carts of one train don't push or block each other. */
    public static boolean areTogether(AbstractMinecart cart, Entity other) {
        if (!(cart.level() instanceof ServerLevel level) || !(other instanceof AbstractMinecart)) {
            return false;
        }
        Train train = of(level).byCart.get(cart);
        return train != null && train.carts.size() > 1 && train == of(level).byCart.get(other);
    }

    public static void onJoin(EntityJoinLevelEvent event) {
        if (event.getLevel() instanceof ServerLevel level && event.getEntity() instanceof AbstractMinecart cart && (cart instanceof Locomotive || !Couplings.of(cart).isEmpty())) {
            of(level).alone.add(cart);
        }
    }

    public static void onLeave(EntityLeaveLevelEvent event) {
        if (event.getLevel() instanceof ServerLevel level && event.getEntity() instanceof AbstractMinecart cart) {
            Trains trains = of(level);
            trains.alone.remove(cart);
            trains.split(trains.byCart.get(cart));
            trains.alone.remove(cart);
            Entity.RemovalReason reason = cart.getRemovalReason();
            if (reason != null && reason != Entity.RemovalReason.UNLOADED_TO_CHUNK && reason != Entity.RemovalReason.UNLOADED_WITH_PLAYER) {
                if (!trains.crossing) {
                    trains.uncouple(cart);
                }
                Signals.of(level).remove(cart);
            }
        }
    }

    /** Vanilla would take one cart, but trains go through a portal as a whole, when all carts have had their tick. */
    public static void onTravel(EntityTravelToDimensionEvent event) {
        if (!(event.getEntity() instanceof AbstractMinecart cart) || !(cart.level() instanceof ServerLevel level) || !(cart instanceof Locomotive) && Couplings.of(cart).isEmpty()) {
            return;
        }
        Trains trains = of(level);
        if (trains.crossing) {
            return;
        }
        if (cart.portalProcess == null) { // a command or another mod takes just this one
            trains.uncouple(cart);
            return;
        }
        event.setCanceled(true);
        Train train = trains.byCart.get(cart);
        if (train == null || train.incomplete) {
            cart.setPortalCooldown(0); // again when it is complete
        } else if (train.carts.getFirst() == cart) {
            trains.atPortals.add(train);
        }
    }

    /** While that runs, carts leave with their couplings. */
    void sendAway(Runnable all) {
        this.crossing = true;
        try {
            all.run();
        } finally {
            this.crossing = false;
        }
    }

    /** Found, or come through a portal. */
    void arrive(Train train) {
        this.trains.add(train);
        train.carts.forEach(cart -> {
            this.byCart.put(cart, train);
            this.alone.remove(cart);
        });
    }

    /** Vanilla takes a cart away with the player in it, which would tear the train. */
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity().getVehicle() instanceof AbstractMinecart cart && (cart instanceof Locomotive || !Couplings.of(cart).isEmpty())) {
            event.getEntity().stopRiding();
        }
    }

    public static void onLevelTick(LevelTickEvent.Post event) {
        if (event.getLevel() instanceof ServerLevel level) {
            level.getExistingData(ModAttachments.TRAINS).ifPresent(Trains::tick);
        }
    }

    /** Chunk tickets and entities are saved apart, so after a crash one may be left without the other. */
    void check(TicketHelper tickets) {
        tickets.getEntityTickets().forEach((owner, chunks) -> claim(owner, chunks.ticking()));
    }

    void claim(UUID owner, LongSet chunks) {
        this.claims.put(owner, new LongOpenHashSet(chunks));
    }

    private void tick() {
        if (!this.claims.isEmpty() && ++this.claimedFor >= CLAIM_PATIENCE) {
            this.claims.forEach((owner, chunks) -> {
                Locomotive engine = this.level.getEntity(owner) instanceof Locomotive found ? found : null;
                chunks.forEach(c -> {
                    if (engine == null || !engine.keepsLoaded(new ChunkPos(c))) {
                        Locomotive.TICKETS.forceChunk(this.level, owner, ChunkPos.getX(c), ChunkPos.getZ(c), false, true);
                    }
                });
            });
            this.claims.clear();
        }
        settle();
        List<Train> givenUp = new ArrayList<>(0);
        for (Train train : this.trains) {
            train.tick();
            if (train.incomplete && ++train.waited >= PATIENCE) {
                train.waited = 0;
                if (train.isMissingForGood()) {
                    givenUp.add(train);
                }
            }
        }
        if (!this.atPortals.isEmpty()) {
            List<Train> ready = List.copyOf(this.atPortals);
            this.atPortals.clear();
            for (Train train : ready) {
                String problem = this.trains.contains(train) ? Crossing.cross(this, this.level, train) : null;
                if (problem != null) {
                    train.waitAtPortal(problem, problem.equals(Crossing.LOADING) ? TRY_SOON : TRY_PORTAL);
                }
            }
        }
        for (Train train : givenUp) {
            for (AbstractMinecart cart : train.carts) {
                for (UUID other : partners(cart)) {
                    if (cart(other) == null) {
                        Couplings.of(cart).without(other).save(cart);
                    }
                }
            }
            split(train);
        }
    }

    /** Finds the trains of the carts that have come or changed. */
    private void settle() {
        if (!this.alone.isEmpty()) {
            List<AbstractMinecart> carts = List.copyOf(this.alone);
            this.alone.clear();
            carts.stream().filter(c -> !c.isRemoved() && !this.byCart.containsKey(c)).forEach(this::find);
        }
    }

    static boolean areEntitiesLoaded(AbstractMinecart cart, BlockPos pos) {
        return ((ServerLevel) cart.level()).areEntitiesLoaded(ChunkPos.asLong(pos));
    }

    @Nullable
    private AbstractMinecart cart(UUID id) {
        return this.level.getEntity(id) instanceof AbstractMinecart cart && !cart.isRemoved() ? cart : null;
    }

    private static List<UUID> partners(AbstractMinecart cart) {
        Couplings couplings = Couplings.of(cart);
        return Stream.concat(couplings.first().stream(), couplings.second().stream()).toList();
    }

    private void find(AbstractMinecart start) {
        List<AbstractMinecart> carts = new ArrayList<>();
        carts.add(start);
        boolean incomplete = false;
        List<UUID> ends = partners(start);
        for (int i = 0; i < ends.size(); i++) {
            AbstractMinecart from = start;
            UUID next = ends.get(i);
            while (next != null) {
                AbstractMinecart cart = cart(next);
                if (cart == null) {
                    incomplete = true;
                    break;
                }
                if (!Couplings.of(cart).has(from.getUUID()) || carts.contains(cart)) {
                    Couplings.of(from).without(next).save(from);
                    break;
                }
                carts.add(i == 0 ? carts.size() : 0, cart);
                UUID came = from.getUUID();
                next = partners(cart).stream().filter(p -> !p.equals(came)).findFirst().orElse(null);
                from = cart;
            }
        }
        if (carts.size() == 1 && !incomplete && !(start instanceof Locomotive)) {
            return;
        }
        for (AbstractMinecart cart : carts) {
            split(this.byCart.get(cart));
        }
        arrive(new Train(carts, incomplete));
    }

    /** Forgets a train; its carts are looked at again. */
    private void split(@Nullable Train train) {
        if (train != null && this.trains.remove(train)) {
            train.carts.forEach(this.byCart::remove);
            this.alone.addAll(train.carts);
        }
    }

    /** A right-click with a chain. */
    public static void onInteract(PlayerInteractEvent.EntityInteract event) {
        ItemStack stack = event.getItemStack();
        if (!stack.is(Items.CHAIN) || !(event.getTarget() instanceof AbstractMinecart cart)) {
            return;
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(event.getLevel().isClientSide));
        if (event.getLevel() instanceof ServerLevel level) {
            Player player = event.getEntity();
            Trains trains = of(level);
            if (player.isSecondaryUseActive()) {
                trains.uncouple(cart);
                return;
            }
            String problem = trains.couple(cart);
            if (problem == null) {
                stack.consume(1, player);
                level.playSound(null, cart.blockPosition(), SoundEvents.CHAIN_PLACE, SoundSource.NEUTRAL, 1, 1);
            } else {
                player.displayClientMessage(Component.translatable("message.rttc.train." + problem, Train.MOST), true);
            }
        }
    }

    private boolean isIncomplete(AbstractMinecart cart) {
        Train train = this.byCart.get(cart);
        return train != null && train.incomplete;
    }

    private int size(AbstractMinecart cart) {
        Train train = this.byCart.get(cart);
        return train == null ? 1 : train.carts.size();
    }

    /** With the closest cart that has a free end. Returns what is wrong, or null. */
    @Nullable
    String couple(AbstractMinecart cart) {
        settle(); // somebody else may have coupled it in this tick
        if (Couplings.of(cart).isFull()) {
            return "full";
        }
        Train train = this.byCart.get(cart);
        AbstractMinecart closest = null;
        for (AbstractMinecart other : this.level.getEntitiesOfClass(AbstractMinecart.class, cart.getBoundingBox().inflate(REACH),
                c -> c != cart && !Couplings.of(c).isFull() && (train == null || this.byCart.get(c) != train))) {
            if (other.distanceTo(cart) <= REACH && (closest == null || other.distanceToSqr(cart) < closest.distanceToSqr(cart))) {
                closest = other;
            }
        }
        if (closest == null) {
            return "nothing_near";
        }
        if (isIncomplete(cart) || isIncomplete(closest)) {
            return "incomplete";
        }
        if (size(cart) + size(closest) > Train.MOST) {
            return "too_long";
        }
        Couplings.of(cart).with(closest.getUUID()).save(cart);
        Couplings.of(closest).with(cart.getUUID()).save(closest);
        again(cart);
        again(closest);
        return null;
    }

    private void again(AbstractMinecart cart) {
        split(this.byCart.get(cart));
        if (!cart.isRemoved()) {
            this.alone.add(cart);
        }
    }

    /** From everything it hangs on. The chains drop. */
    void uncouple(AbstractMinecart cart) {
        for (UUID id : partners(cart)) {
            AbstractMinecart other = cart(id);
            if (other != null && Couplings.of(other).has(cart.getUUID())) {
                Couplings.of(other).without(cart.getUUID()).save(other);
                again(other);
                Vec3 middle = cart.position().add(other.position()).scale(0.5);
                Containers.dropItemStack(this.level, middle.x, middle.y + 0.5, middle.z, new ItemStack(Items.CHAIN));
            }
        }
        Couplings.NONE.save(cart);
        again(cart);
    }

    /** The carts of the train this one belongs to, first one first. Empty if it belongs to none. */
    static List<AbstractMinecart> trainOf(AbstractMinecart cart) {
        Train train = cart.level() instanceof ServerLevel level ? of(level).byCart.get(cart) : null;
        return train == null ? List.of() : train.carts;
    }

    /** Those that go to this station next, from all dimensions, the first one first. */
    static List<Timetable.Visitor> visitors(MinecraftServer server, String station) {
        return StreamSupport.stream(server.getAllLevels().spliterator(), false).flatMap(level -> of(level).trains.stream()).map(train -> train.visits(station)).filter(Objects::nonNull)
                .sorted(Comparator.comparingInt(Timetable.Visitor::ticks)).toList();
    }

    /** Where a train is, the dye of its line, and where it goes, which may be empty. */
    record Place(Vec3 at, int dye, String to) {}

    static Stream<Place> places(ServerLevel level) {
        return of(level).trains.stream().map(Train::place);
    }

    /** Whether another train stands in that station or is on its way there. */
    static boolean isTaken(MinecraftServer server, GlobalPos station, Train but) {
        for (ServerLevel level : server.getAllLevels()) { // one may be on its way from another dimension
            if (of(level).trains.stream().anyMatch(train -> train != but && train.takes(station))) {
                return true;
            }
        }
        return false;
    }

    /** Why its train can't go on, or null. */
    @Nullable
    static String problem(Locomotive engine) {
        Train train = engine.level() instanceof ServerLevel level ? of(level).byCart.get(engine) : null;
        return train == null ? null : train.problem();
    }

    /** What the train of a running locomotive is up to. */
    static Component describe(Locomotive engine) {
        Train train = engine.level() instanceof ServerLevel level ? of(level).byCart.get(engine) : null;
        if (train != null && train.problem() != null) {
            return Component.translatable("message.rttc.train.problem." + train.problem());
        }
        return train == null || engine.nextStop() == null ? engine.status() : train.describe(engine.nextStop());
    }

    /** Of all trains that are loaded. */
    Stream<AbstractMinecart> carts() {
        return this.byCart.keySet().stream();
    }

    static void drive(Locomotive leader) {
        Train train = leader.level() instanceof ServerLevel level ? of(level).byCart.get(leader) : null;
        if (train != null) {
            train.drive(leader);
        }
    }

    static Trains in(ServerLevel level) {
        return of(level);
    }
}
