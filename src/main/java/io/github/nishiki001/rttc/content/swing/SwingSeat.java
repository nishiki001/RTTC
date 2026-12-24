package io.github.nishiki001.rttc.content.swing;

import io.github.nishiki001.rttc.machine.Carrier;
import io.github.nishiki001.rttc.mixin.LivingEntityAccessor;
import io.github.nishiki001.rttc.registry.ModEntities;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * A pendulum. The server only says how far it swings; where it is follows from its age, and each game works that out by itself, so the ride is smooth.
 * It stays until it hangs still again.
 */
public class SwingSeat extends Carrier {
    private static final EntityDataAccessor<BlockPos> HOME = SynchedEntityData.defineId(SwingSeat.class, EntityDataSerializers.BLOCK_POS);
    private static final EntityDataAccessor<Direction> FACING = SynchedEntityData.defineId(SwingSeat.class, EntityDataSerializers.DIRECTION);
    private static final EntityDataAccessor<Float> ROPES = SynchedEntityData.defineId(SwingSeat.class, EntityDataSerializers.FLOAT);
    /** In radians, to each side. */
    private static final EntityDataAccessor<Float> SWING = SynchedEntityData.defineId(SwingSeat.class, EntityDataSerializers.FLOAT);
    /** In blocks a tick, for each tick. */
    private static final double GRAVITY = 0.0245;
    private static final float START = 0.12F, MOST = 1.25F, PUMP = 0.005F, STILL = 0.02F, CREAKS = 0.4F;
    /** What a tick leaves of the swing with somebody on it who does nothing, and without anybody. */
    private static final float RIDDEN = 0.998F, EMPTY = 0.985F;
    /** How often the server tells how far it swings, how soon the others follow, and how often it looks after its ropes. */
    private static final int TELL = 4, LOOK = 20;
    private static final float FOLLOW = 0.1F;
    /** Who has just sat down doesn't jump off yet. A jump also goes up by so much. */
    private static final int SETTLE = 10;
    private static final double HOP = 0.25;
    /** The feet of somebody who sits are drawn this much above where they really are; and the room that they need. */
    private static final double LOWER = 0.6, WIDE = 0.25, TALL = 1.2;

    private float swing, lastSwing;
    private int ridden;
    /** Who has just jumped off. Vanilla puts a player who gets off in place at the end of that tick, which stops them, so their game hears of the push in the next one. */
    @Nullable
    private LivingEntity thrown;
    private Vec3 push = Vec3.ZERO;

    public SwingSeat(EntityType<?> type, Level level) {
        super(type, level);
    }

    static SwingSeat hang(ServerLevel level, BlockPos home, double ropes, Direction facing) {
        SwingSeat seat = new SwingSeat(ModEntities.SWING_SEAT.get(), level);
        seat.entityData.set(HOME, home);
        seat.entityData.set(FACING, facing);
        seat.entityData.set(ROPES, (float) ropes);
        seat.setPos(seat.at(0));
        level.addFreshEntity(seat);
        return seat;
    }

    void take(LivingEntity rider) {
        this.ridden = 0;
        this.swing = Math.max(this.swing, START);
        rider.startRiding(this);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(HOME, BlockPos.ZERO).define(FACING, Direction.NORTH).define(ROPES, 2F).define(SWING, START);
    }

    BlockPos home() {
        return this.entityData.get(HOME);
    }

    float swing() {
        return this.swing;
    }

    private double pace() {
        return Math.sqrt(GRAVITY / this.entityData.get(ROPES));
    }

    /** From hanging straight down, forwards, in radians. */
    public double angle(float partialTick) {
        return Mth.lerp(partialTick, this.lastSwing, this.swing) * Math.sin(pace() * (this.tickCount + partialTick - 1));
    }

    /** The middle of the seat at an angle. */
    private Vec3 at(double angle) {
        double ropes = this.entityData.get(ROPES);
        Direction ahead = this.entityData.get(FACING);
        return Vec3.atBottomCenterOf(home()).add(Math.sin(angle) * ropes * ahead.getStepX(), SwingBlock.SEAT + ropes * (1 - Math.cos(angle)), Math.sin(angle) * ropes * ahead.getStepZ());
    }

    @Override
    public void tick() {
        this.lastSwing = this.swing;
        super.tick();
        if (level().isClientSide) {
            this.swing += (this.entityData.get(SWING) - this.swing) * FOLLOW;
            if (level().getBlockEntity(home()) instanceof SwingBlockEntity block) {
                block.moves(this);
            }
        }
        setPos(at(angle(1)));
    }

    @Override
    protected void serverTick(ServerLevel level) {
        if (this.thrown != null) {
            this.thrown.setDeltaMovement(this.push);
            this.thrown.hurtMarked = true;
            this.thrown = null;
        }
        if (this.tickCount % LOOK == 0 && (!(level.getBlockState(home()).getBlock() instanceof SwingBlock) || Math.abs(SwingBlock.ropes(level, home()) - this.entityData.get(ROPES)) > 0.01)) {
            if (getFirstPassenger() instanceof LivingEntity rider) {
                letGo(rider);
            }
            discard();
            return;
        }
        if (getFirstPassenger() instanceof LivingEntity rider) {
            carry(level, rider);
        } else {
            this.swing *= EMPTY;
            if (this.swing < STILL) {
                discard();
            }
        }
        if (this.tickCount % TELL == 0) {
            this.entityData.set(SWING, this.swing);
        }
    }

    @Override
    protected void carry(ServerLevel level, LivingEntity rider) {
        this.ridden++;
        this.swing = rider.zza > 0.01F ? Math.min(MOST, this.swing + PUMP) : this.swing * RIDDEN;
        double angle = angle(1);
        Vec3 at = at(angle);
        if (!level.noCollision(new AABB(at.x - WIDE, at.y, at.z - WIDE, at.x + WIDE, at.y + TALL, at.z + WIDE))) { // not through a wall
            this.swing = Math.max(0, Math.min(this.swing, (float) Math.abs(angle)) - 2 * PUMP);
        }
        double before = Math.cos(pace() * (this.tickCount - 1)), now = Math.cos(pace() * this.tickCount);
        if (this.swing > CREAKS && before * now <= 0) { // it turns around
            level.playSound(null, home().above((int) (double) this.entityData.get(ROPES)), SoundEvents.LEASH_KNOT_PLACE, SoundSource.BLOCKS, 0.5F, 0.7F);
        }
        if (this.ridden > SETTLE && ((LivingEntityAccessor) rider).rttc$isJumping()) {
            jumpOff(rider, now);
        }
    }

    /** As fast as the seat is, and a hop. The swing goes on without them. */
    private void jumpOff(LivingEntity rider, double phase) {
        Direction ahead = this.entityData.get(FACING);
        double angle = angle(1), speed = this.swing * pace() * phase * this.entityData.get(ROPES);
        rider.stopRiding();
        rider.resetFallDistance();
        rider.setDeltaMovement(ahead.getStepX() * speed * Math.cos(angle), speed * Math.sin(angle) + HOP, ahead.getStepZ() * speed * Math.cos(angle));
        this.thrown = rider;
        this.push = rider.getDeltaMovement();
    }

    /** It knows better where it is. */
    @Override
    public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps) {}

    @Override
    public boolean shouldRiderSit() {
        return true;
    }

    @Override
    protected void positionRider(Entity passenger, MoveFunction move) {
        move.accept(passenger, getX(), getY() - LOWER, getZ());
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        return position();
    }

    @Override
    protected void bringToSafety(Player rider) {
        rider.moveTo(Vec3.atBottomCenterOf(home()));
    }
}
