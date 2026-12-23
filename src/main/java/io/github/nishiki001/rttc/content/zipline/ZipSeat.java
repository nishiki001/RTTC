package io.github.nishiki001.rttc.content.zipline;

import io.github.nishiki001.rttc.network.BlockNetworks;
import io.github.nishiki001.rttc.registry.ModEntities;
import io.github.nishiki001.rttc.rope.RopeLine;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** Slides down a rope with whoever holds on to it, and is gone when they are. Never saved. */
public class ZipSeat extends Entity {
    /** Of the seat below the rope: hands up, feet in the air. */
    private static final double BELOW = 1.9;
    /** In blocks a tick. */
    private static final double SLOWEST = 0.3, FASTEST = 1.4, PULL = 0.06, DRAG = 0.98;
    private static final int RATTLE = 5;

    private BlockPos from = BlockPos.ZERO, to = BlockPos.ZERO;
    private double way, speed = SLOWEST;
    private Vec3 target = Vec3.ZERO;
    private int lerpSteps;

    public ZipSeat(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    ZipSeat(ServerLevel level, BlockPos from, BlockPos to) {
        this(ModEntities.ZIP_SEAT.get(), level);
        this.from = from;
        this.to = to;
        setPos(place(0));
    }

    private Vec3 place(double part) {
        return RopeLine.between(this.from, this.to).at(part).subtract(0, BELOW, 0);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel level)) {
            if (this.lerpSteps > 0) {
                setPos(position().lerp(this.target, 1.0 / this.lerpSteps--));
            }
            return;
        }
        if (!(getFirstPassenger() instanceof LivingEntity rider)) {
            discard();
            return;
        }
        if (BlockNetworks.loadedChunk(level, this.to) == null || !(level.getBlockEntity(this.to) instanceof ZipPostBlockEntity post) || !post.leadsTo(this.from)) {
            letGo(rider); // somebody has taken the rope away
            return;
        }
        double length = RopeLine.between(this.from, this.to).length(), slope = (this.from.getY() - this.to.getY()) / length;
        this.speed = Mth.clamp(this.speed * DRAG + slope * PULL, SLOWEST, FASTEST);
        this.way += this.speed;
        if (this.way >= length - 1) { // the post is in the way
            setPos(place(Math.max(0, length - 1) / length));
            letGo(rider);
            return;
        }
        Vec3 next = place(this.way / length), last = place(Math.max(1, this.way - this.speed) / length);
        // only the upper half: near the posts the feet may drag over the ground
        AABB body = new AABB(next.add(-0.2, 1.1, -0.2), next.add(0.2, 1.7, 0.2)).expandTowards(last.subtract(next)); // all the way, or thin walls would be skipped
        if (this.way > 1 && !level.noBlockCollision(this, body)) {
            letGo(rider);
            return;
        }
        setPos(next);
        rider.resetFallDistance();
        if (this.tickCount % RATTLE == 0) {
            level.playSound(null, this, SoundEvents.CHAIN_STEP, SoundSource.NEUTRAL, 0.5F, 0.8F + (float) this.speed);
        }
    }

    /** Before the player is saved: when they come back there is no seat any more, so they arrive now, or are back at the start if something is in the way. */
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity().getVehicle() instanceof ZipSeat seat) {
            Player rider = event.getEntity();
            seat.letGo(rider);
            boolean free = RopeLine.between(seat.from, seat.to).isFree(rider.level());
            for (BlockPos post : free ? List.of(seat.to, seat.from) : List.of(seat.from)) {
                Vec3 top = Vec3.atBottomCenterOf(post.above());
                if (rider.level().noCollision(rider, rider.getDimensions(Pose.STANDING).makeBoundingBox(top))) {
                    rider.moveTo(top);
                    return;
                }
            }
        }
    }

    private void letGo(LivingEntity rider) {
        rider.stopRiding();
        rider.resetFallDistance();
        discard();
    }

    @Override
    public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps) {
        this.target = new Vec3(x, y, z);
        this.lerpSteps = steps;
    }

    @Override
    public boolean shouldRiderSit() {
        return false;
    }

    @Override
    protected void positionRider(Entity passenger, MoveFunction move) {
        move.accept(passenger, getX(), getY(), getZ());
    }

    /** Where they hang, or on top of the ground if that is higher. */
    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        Vec3 here = position();
        for (int up = 0; up <= 4; up++) {
            Vec3 place = here.add(0, up * 0.5, 0);
            if (level().noCollision(passenger, passenger.getDimensions(passenger.getPose()).makeBoundingBox(place))) {
                return place;
            }
        }
        return here.add(0, 2, 0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {}

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {}

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {}
}
