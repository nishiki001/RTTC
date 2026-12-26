package io.github.nishiki001.rttc.content.cablecar;

import io.github.nishiki001.rttc.machine.Carrier;
import io.github.nishiki001.rttc.network.BlockNetworks;
import io.github.nishiki001.rttc.registry.ModEntities;
import io.github.nishiki001.rttc.rope.RopeLine;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityMountEvent;

/** A cabin for four. It waits at its station until somebody gets in or the one at the other end leaves, rides over all pylons to the other end, and waits there. */
public class CableCar extends Carrier {
    /** From the rope down to the bottom, how wide it is, and how high without what it hangs on. */
    public static final double HANGS = 2.75, WIDTH = 1.9, HEIGHT = 2.1;
    private static final int PLACES = 4;
    /** Ticks from the first one getting in until it leaves. */
    static final int WAIT = 100;
    private static final int SECOND = 20, RATTLE = 12;
    /** Along the rope from the station to where one gets in or out, and where the riders stand. */
    private static final double DOCK = 2, FLOOR = 0.1, CORNER = 0.45;
    /** How far from the cabin there may be a floor to get out on. */
    private static final int REACH = 3;
    private BlockPos station = BlockPos.ZERO, from = BlockPos.ZERO, to = BlockPos.ZERO;
    /** The station that turns the rope now: where somebody got in, not always the one it came from. */
    private BlockPos drive = BlockPos.ZERO;
    private double way = DOCK;
    double speed;
    private int wait = WAIT;
    private boolean away, over;
    /** Something is in its way. */
    boolean stuck;
    /** Where the riders stood before. */
    private final Map<UUID, Vec3> before = new HashMap<>();

    public CableCar(EntityType<?> type, Level level) {
        super(type, level);
    }

    CableCar(ServerLevel level, BlockPos station, BlockPos to) {
        this(ModEntities.CABLE_CAR.get(), level);
        this.station = this.from = station;
        this.to = to;
        hang(CablePostBlockEntity.lane(level, station, to));
        setOldPosAndRot();
    }

    /** Where it is on its rope. Its sides stay along the arms of the pylons, so it turns slowly from one to the next. */
    private void hang(RopeLine lane) {
        double part = Mth.clamp(this.way / lane.length(), 0, 1);
        Vec3 rope = lane.at(part), middle = Vec3.atBottomCenterOf(this.from).lerp(Vec3.atBottomCenterOf(this.to), part);
        Vec3 right = new Vec3(rope.x - middle.x, 0, rope.z - middle.z);
        setPos(rope.subtract(0, HANGS, 0));
        setYRot((float) Math.toDegrees(Mth.atan2(-right.z, -right.x)) + 180);
    }

    @Override
    protected void serverTick(ServerLevel level) {
        if (this.away) {
            ride(level);
            return;
        }
        if (!(level.getBlockEntity(this.station) instanceof CableCarStationBlockEntity home) || home.waiting() != this) {
            close();
        } else if (!isVehicle()) {
            this.wait = WAIT;
        } else if (--this.wait <= 0) {
            this.speed = home.cabinSpeed();
            if (this.speed > 0) {
                leave(level, home, home);
                CableCarStationBlockEntity other = home.otherEnd(level);
                if (other != null && other.waiting() != null && !other.waiting().isRemoved()) {
                    home.expect(other.waiting());
                    other.expect(this);
                    other.waiting().leave(level, other, home);
                }
            } else if (this.wait % SECOND == 0) {
                tell(Component.translatable("message.rttc.cable_car.no_power", CableCarStationBlockEntity.POWER));
            }
        } else if (this.wait % SECOND == 0) {
            tell(Component.translatable("message.rttc.cable_car.leaves", this.wait / SECOND, PLACES - getPassengers().size()));
        }
    }

    private void leave(ServerLevel level, CableCarStationBlockEntity home, CableCarStationBlockEntity drive) {
        this.speed = drive.cabinSpeed();
        this.drive = drive.getBlockPos();
        this.away = true;
        home.leaves(this);
        level.playSound(null, this, SoundEvents.BELL_BLOCK, SoundSource.NEUTRAL, 1, 1);
    }

    boolean isOnItsWayFrom(BlockPos station) {
        return !isRemoved() && this.away && this.station.equals(station);
    }

    /** Everybody gets out, and it waits for the way back. */
    private void arrive(CableCarStationBlockEntity end) {
        this.over = true;
        letEverybodyOut();
        if (!end.takesIn(this)) {
            discard();
            return;
        }
        this.to = this.from;
        this.from = this.station = end.getBlockPos();
        this.way = DOCK;
        this.speed = 0;
        this.wait = WAIT;
        this.away = this.over = false;
        this.before.clear();
        hang(CablePostBlockEntity.lane(level(), this.from, this.to));
    }

    private void tell(Component message) {
        getPassengers().forEach(rider -> {
            if (rider instanceof Player player) {
                player.displayClientMessage(message, true);
            }
        });
    }

    private void ride(ServerLevel level) {
        if (BlockNetworks.loadedChunk(level, this.to) == null) {
            if (!isVehicle()) {
                discard();
            }
            return; // it will be soon: the riders are on their way there
        }
        if (!(level.getBlockEntity(this.to) instanceof CablePostBlockEntity end) || !end.leadsTo(this.from)) {
            close(); // somebody has taken the rope away
            return;
        }
        RopeLine lane = CablePostBlockEntity.lane(level, this.from, this.to);
        if (BlockNetworks.loadedChunk(level, this.drive) != null && level.getBlockEntity(this.drive) instanceof CableCarStationBlockEntity home) {
            this.speed = Math.max(this.speed, home.cabinSpeed()); // the wheel may have just begun to turn when it left
        }
        double next = this.way + this.speed, length = lane.length();
        this.stuck = !CablePostBlockEntity.isNearPost(next, length) && !CablePostBlockEntity.hasRoom(level, lane.at(next / length));
        if (this.stuck) {
            if (this.tickCount % SECOND == 0) {
                tell(Component.translatable("message.rttc.cable_car.stuck"));
            }
            if (!isVehicle()) {
                discard();
            }
            return;
        }
        this.way = next;
        if (end instanceof CableCarStationBlockEntity last && this.way >= length - DOCK) {
            this.way = length - DOCK;
            hang(lane);
            level.playSound(null, this, SoundEvents.BELL_BLOCK, SoundSource.NEUTRAL, 1, 1.2F);
            arrive(last);
            return;
        }
        if (this.way >= length) {
            BlockPos before = this.from;
            BlockPos after = end.others().stream().filter(pos -> !pos.equals(before)).findFirst().orElse(null);
            if (after == null) { // the line ends in the air
                close();
                return;
            }
            this.from = this.to;
            this.to = after;
            this.way -= length;
            lane = CablePostBlockEntity.lane(level, this.from, this.to);
        }
        hang(lane);
        getPassengers().forEach(Entity::resetFallDistance);
        if (this.tickCount % RATTLE == 0) {
            level.playSound(null, this, SoundEvents.CHAIN_STEP, SoundSource.NEUTRAL, 0.4F, 0.7F);
        }
    }

    /** Everybody gets out, and it is gone. */
    void close() {
        this.over = true;
        letEverybodyOut();
        discard();
    }

    private void letEverybodyOut() {
        for (Entity rider : List.copyOf(getPassengers())) {
            if (rider instanceof LivingEntity living) {
                letGo(living);
            }
        }
    }

    @Override
    protected void carry(ServerLevel level, LivingEntity rider) {}

    /** The others go on. */
    @Override
    protected void release(LivingEntity rider) {
        rider.setShiftKeyDown(false); // or it could be held back, see below
        rider.stopRiding();
        rider.resetFallDistance();
    }

    /** Back to where they got in: at the other end there may be nothing yet. */
    @Override
    protected void bringToSafety(Player rider) {
        Vec3 place = this.before.get(rider.getUUID());
        if (place != null) {
            rider.moveTo(place);
        }
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (player.isSecondaryUseActive() || !canAddPassenger(player)) {
            return InteractionResult.PASS;
        }
        if (!level().isClientSide) {
            board(player);
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    boolean board(Entity rider) {
        Vec3 place = rider.position();
        if (this.away || !rider.startRiding(this)) {
            return false;
        }
        this.before.put(rider.getUUID(), place);
        this.wait = Math.max(this.wait, SECOND); // for those who come running
        return true;
    }

    /** Nobody gets out by accident high up in the air, but they may if it can't go on. */
    public static void onDismount(EntityMountEvent event) {
        if (event.isDismounting() && event.getEntityBeingMounted() instanceof CableCar car && car.away && !car.stuck && !car.over && !car.isRemoved()
                && event.getEntityMounting() instanceof ServerPlayer player && player.isAlive() && player.isShiftKeyDown() && car.exit(player) == null) {
            event.setCanceled(true);
            player.displayClientMessage(Component.translatable("message.rttc.cable_car.no_floor"), true);
        }
    }

    /** The closest floor to stand on. */
    @Nullable
    private Vec3 exit(LivingEntity rider) {
        AABB body = rider.getLocalBoundsForPose(rider.getPose());
        for (BlockPos pos : BlockPos.withinManhattan(BlockPos.containing(getX(), getY() + 0.5, getZ()), REACH, 1, REACH)) {
            double height = level().getBlockFloorHeight(pos);
            Vec3 at = Vec3.upFromBottomCenterOf(pos, height);
            if (DismountHelper.isBlockFloorValid(height) && DismountHelper.canDismountTo(level(), rider, body.move(at))) {
                return at;
            }
        }
        return null;
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity rider) {
        Vec3 exit = exit(rider);
        return exit != null ? exit : position();
    }

    @Override
    protected boolean canAddPassenger(Entity rider) {
        return getPassengers().size() < PLACES;
    }

    /** One in each corner. */
    @Override
    protected void positionRider(Entity rider, MoveFunction move) {
        int place = Math.max(0, getPassengers().indexOf(rider));
        Vec3 corner = new Vec3(place % 2 == 0 ? CORNER : -CORNER, 0, place < 2 ? CORNER : -CORNER).yRot((float) Math.toRadians(-getYRot()));
        move.accept(rider, getX() + corner.x, getY() + FLOOR, getZ() + corner.z);
    }

    @Override
    public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps) {
        super.lerpTo(x, y, z, yRot, xRot, steps);
        setYRot(yRot);
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }

    /** With what it hangs on. */
    @Override
    public AABB getBoundingBoxForCulling() {
        return getBoundingBox().expandTowards(0, HANGS - HEIGHT, 0);
    }
}
