package io.github.nishiki001.rttc.content.road;

import io.github.nishiki001.rttc.content.field.ForceFields;
import io.github.nishiki001.rttc.kinetic.Digging;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * An iron ball on a rope. Looking up or down pulls it up or lets it down, and the key for jumping swings it. What it hits breaks and falls down,
 * until it has lost its swing or meets something too hard. Both sides work out where the ball is from the length of the rope and the time.
 */
public class WreckingCrane extends RoadCar {
    public static final float WIDTH = 2.4F, HEIGHT = 2.8F;
    /** Where the rope hangs from the boom, from the middle of the crane, and the size of the ball. */
    public static final double AHEAD = 5, UP = 12, BALL = 0.75;
    private static final double SPEED = 0.15, REACH = 1.7;
    private static final float SHORT = 2.5F, LONG = 10.8F, WINCH = 0.12F;
    /** Of the driver's look, for the longest and the shortest rope. */
    private static final float LOOK_DOWN = 25, LOOK_UP = -45;
    /** In ticks: back, forwards, and until it hangs still again. */
    private static final int BACK = 16, FORWARDS = 12, REST = 30;
    private static final float START = -45, END = 65;
    /** What the ball gets through: how hard, and how much in one swing. */
    private static final float HARDEST = 9, FORCE = 60;
    private static final float DAMAGE = 14;
    private static final EntityDataAccessor<Float> ROPE = SynchedEntityData.defineId(WreckingCrane.class, EntityDataSerializers.FLOAT);
    /** The time when it began to swing, and when it was stopped or got to its end. */
    private static final EntityDataAccessor<Long> SWUNG = SynchedEntityData.defineId(WreckingCrane.class, EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Long> STOPPED = SynchedEntityData.defineId(WreckingCrane.class, EntityDataSerializers.LONG);
    private static final long NEVER = Long.MIN_VALUE / 2;

    private float force;
    private float rope = SHORT, oldRope = SHORT;

    public WreckingCrane(EntityType<? extends WreckingCrane> type, Level level) {
        super(type, level);
        setColour(DyeColor.YELLOW);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ROPE, SHORT).define(SWUNG, NEVER).define(STOPPED, NEVER);
    }

    /** In blocks, from the boom to the middle of the ball. */
    public float rope(float partialTick) {
        return level().isClientSide ? Mth.lerp(partialTick, this.oldRope, this.rope) : this.entityData.get(ROPE);
    }

    /** Of the rope: degrees ahead. */
    public float angle(float partialTick) {
        float since = level().getGameTime() - this.entityData.get(SWUNG) + partialTick, stopped = this.entityData.get(STOPPED) - this.entityData.get(SWUNG);
        if (since < 0 || since > BACK + FORWARDS + REST) {
            return 0;
        }
        if (stopped < 0 || since < stopped) {
            return forwards(since);
        }
        float left = 1 - (since - stopped) / REST;
        return left <= 0 ? 0 : forwards(stopped) * left * left * Mth.cos((1 - left) * Mth.TWO_PI * 1.25F);
    }

    /** It slows down where it turns, and is fastest at the bottom. */
    private static float forwards(float since) {
        if (since < BACK) {
            return START * (1 - Mth.cos(Mth.PI * since / BACK)) / 2;
        }
        return Mth.lerp((1 - Mth.cos(Mth.PI * Math.min(1, (since - BACK) / FORWARDS))) / 2, START, END);
    }

    private boolean isSwinging() {
        return level().getGameTime() - this.entityData.get(SWUNG) <= BACK + FORWARDS + REST;
    }

    /** The middle of the ball. */
    Vec3 ball(float partialTick) {
        float angle = angle(partialTick) * Mth.DEG_TO_RAD, rope = rope(partialTick);
        return position().add(heading().scale(AHEAD + Mth.sin(angle) * rope)).add(0, UP - Mth.cos(angle) * rope, 0);
    }

    @Override
    protected void jumped(ServerPlayer driver) {
        if (isFuelled() && !isSwinging() && driver.mayBuild()) {
            this.entityData.set(SWUNG, level().getGameTime());
            this.entityData.set(STOPPED, NEVER);
            this.force = FORCE;
            playSound(SoundEvents.CHAIN_PLACE, 1.5F, 0.6F);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel level)) {
            this.oldRope = this.rope;
            this.rope = Mth.approach(this.rope, this.entityData.get(ROPE), WINCH);
            return;
        }
        long since = level.getGameTime() - this.entityData.get(SWUNG);
        if (getControllingPassenger() instanceof ServerPlayer driver) {
            if (!isSwinging() && isFuelled()) {
                float wanted = Mth.clampedMap(driver.getXRot(), LOOK_UP, LOOK_DOWN, SHORT, LONG), rope = Mth.approach(this.entityData.get(ROPE), wanted, WINCH);
                this.entityData.set(ROPE, rope);
            } else if (since > BACK && since <= BACK + FORWARDS && this.entityData.get(STOPPED) < 0 && (hit(level, driver) || since == BACK + FORWARDS)) {
                this.entityData.set(STOPPED, level.getGameTime());
            }
        } else if (since > 0 && since <= BACK + FORWARDS && this.entityData.get(STOPPED) < 0) {
            this.entityData.set(STOPPED, level.getGameTime()); // nobody aims it any more
        }
    }

    /** Whatever the ball touches. Returns whether that has stopped it. */
    private boolean hit(ServerLevel level, ServerPlayer driver) {
        Vec3 ball = ball(0);
        for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, new AABB(ball, ball).inflate(REACH), victim -> victim != driver && !victim.isSpectator() && victim.getVehicle() != this)) {
            if (victim.hurt(damageSources().mobAttack(driver), DAMAGE)) {
                victim.knockback(2, -heading().x, -heading().z);
            }
        }
        boolean broke = false, stopped = false;
        for (BlockPos at : BlockPos.betweenClosed(BlockPos.containing(ball.subtract(REACH, REACH, REACH)), BlockPos.containing(ball.add(REACH, REACH, REACH)))) {
            if (Vec3.atCenterOf(at).distanceToSqr(ball) > REACH * REACH || !level.isLoaded(at)) {
                continue;
            }
            BlockState state = level.getBlockState(at);
            if (state.isAir() || !state.getFluidState().isEmpty() && !state.blocksMotion()) {
                continue;
            }
            BlockPos pos = at.immutable();
            float hardness = state.getExplosionResistance(level, pos, null);
            if (hardness > HARDEST || !Digging.isDiggable(level, pos, state) || ForceFields.covers(level, Vec3.atCenterOf(pos)) || !Digging.isAllowed(level, pos, state, driver)) {
                stopped = true;
            } else if (this.force > 0) {
                broke = true;
                this.force -= 1 + hardness / 4;
                level.destroyBlock(pos, true, driver);
            }
        }
        stopped |= this.force <= 0;
        if (broke || stopped) {
            level.playSound(null, ball.x, ball.y, ball.z, broke ? SoundEvents.GENERIC_EXPLODE.value() : SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 1.2F, 0.7F);
        }
        return stopped;
    }

    @Override
    protected double top() {
        return SPEED;
    }

    @Override
    protected int seats() {
        return 1;
    }

    @Override
    protected int thirst() {
        return 2;
    }

    @Override
    protected Vec3 exhaust() {
        return new Vec3(-0.7, 2.9, -1.2);
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity entity, EntityDimensions dimensions, float partialTick) {
        return new Vec3(0.55, 1.15, 0.3).yRot(-getYRot() * Mth.DEG_TO_RAD);
    }

    /** The boom sticks out of its box. */
    @Override
    public AABB getBoundingBoxForCulling() {
        return getBoundingBox().inflate(AHEAD + LONG, 0, AHEAD + LONG).expandTowards(0, UP, 0);
    }

    @Override
    protected Item getDropItem() {
        return ModItems.WRECKING_CRANE.get();
    }
}
