package io.github.nishiki001.rttc.content.road;

import io.github.nishiki001.rttc.machine.Flyer;
import io.github.nishiki001.rttc.mixin.LivingEntityAccessor;
import io.github.nishiki001.rttc.registry.ModItems;
import javax.annotation.Nullable;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Needs a run to take off, and speed to stay up. Without the engine it glides. Climbing costs speed and diving gives it back. */
public class Biplane extends RoadCar implements Flyer {
    public static final float WIDTH = 1.9F, HEIGHT = 1.5F;
    /** Blocks a tick: 25 a second, and the most in a dive. */
    static final double FAST = 1.25;
    private static final double MOST = 1.7;
    /** From the one speed on the wings carry all of it, below the other nothing. */
    static final double FLIES = 0.55, STALLS = 0.35;
    /** Which part of what it lacks to its full speed it gains in a tick, on the ground and in the air. */
    private static final double RUN = 0.012, THRUST = 0.02;
    private static final double ROLLS = 0.008, WHEEL_BRAKE = 0.03, TAXI_BACK = 0.1, DRAG = 0.004, AIR_BRAKE = 0.02, WEIGHT = 0.02;
    /** In degrees; without the engine it keeps its nose down by itself. */
    private static final double CLIMB = 30, DIVE = -35, GLIDE = -8, LIFT_OFF = 6, NOSE = 1.5;
    private static final float TURN = 2.5F, TURN_FASTER = 0.25F;
    private static final double TURN_SPEED = 0.2;
    /** So far above the highest blocks the air gets too thin. */
    private static final int CEILING = 64;
    private static final double SEAT = 0.62, FRONT = 0.62, BEHIND = -0.2;
    private static final float SPIN_IDLE = 0.6F, SPIN = 0.8F, BANK = 12, MOST_BANK = 40;
    private static final float SMOKE = 4;
    private static final int PUFFS = 7;
    private static final EntityDataAccessor<Boolean> SMOKES = SynchedEntityData.defineId(Biplane.class, EntityDataSerializers.BOOLEAN);

    private boolean sinking;
    private float turning;
    /** On the client: radians, and degrees that the nose is up and that it leans to the right. */
    private float propeller, oldPropeller, nose, oldNose, bank, oldBank;

    public Biplane(EntityType<? extends Biplane> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SMOKES, false);
    }

    /** So that servers which forbid flying leave its pilot alone. */
    @Override
    public boolean isNoGravity() {
        return true;
    }

    @Override
    public void setSinking(boolean sinking) {
        this.sinking = sinking;
    }

    @Override
    public SoundEvent horn() {
        return SoundEvents.FIRE_EXTINGUISH;
    }

    /** Smoke in its own colour, on or off. */
    @Override
    public void onHorn() {
        this.entityData.set(SMOKES, !this.entityData.get(SMOKES));
    }

    @Override
    protected void drive(@Nullable Player pilot) {
        if (pilot == null) {
            super.drive(null);
            return;
        }
        boolean up = ((LivingEntityAccessor) pilot).rttc$isJumping() && getY() < level().getMaxBuildHeight() + CEILING;
        fly(pilot.zza, pilot.xxa, up ? 1 : this.sinking ? -1 : 0);
    }

    @Override
    void drive(float ahead, float left) {
        fly(ahead, left, 0);
    }

    /** One tick. All are keys, from -1 to 1. */
    void fly(float ahead, float left, int climb) {
        Vec3 motion = getDeltaMovement();
        double speed = motion.dot(heading());
        float most = onGround() ? TURN * (float) Mth.clamp(speed / TURN_SPEED, -1, 1) : speed > STALLS / 2 ? TURN : 0;
        this.turning = Mth.approach(this.turning, -left * most, TURN_FASTER);
        this.turned = this.turning;
        setYRot(getYRot() + this.turned);
        setDeltaMovement(isInWater() ? new Vec3(motion.x * 0.8, 0.05, motion.z * 0.8) : next(motion, speed, heading(), onGround(), isFuelled() ? ahead : Math.min(0, ahead), climb));
        resetFallDistance();
        move(MoverType.SELF, getDeltaMovement());
    }

    /** How it moves in the next tick. speed is the part of its motion that goes ahead. */
    static Vec3 next(Vec3 motion, double speed, Vec3 heading, boolean ground, float ahead, int climb) {
        if (ground) {
            if (ahead > 0 && speed >= 0) {
                speed += (FAST - speed) * RUN * ahead;
            } else {
                speed = Mth.approach((float) speed, ahead < 0 && speed < WHEEL_BRAKE ? (float) -TAXI_BACK : 0, (float) (ahead == 0 ? ROLLS : WHEEL_BRAKE));
            }
            boolean off = climb > 0 && speed >= FLIES;
            return heading.scale(speed).add(0, off ? speed * Math.sin(Math.toRadians(LIFT_OFF)) : -GRAVITY, 0);
        }
        double along = Math.hypot(speed, motion.y), angle = Math.atan2(motion.y, Math.max(speed, 0.01));
        along += (ahead > 0 ? (FAST - along) * THRUST * ahead : -along * (ahead < 0 ? AIR_BRAKE : DRAG)) - Math.sin(angle) * WEIGHT;
        along = Mth.clamp(along, 0, MOST);
        double wanted = Math.toRadians(climb > 0 ? CLIMB : climb < 0 ? DIVE : ahead > 0 ? 0 : GLIDE), nose = Math.toRadians(NOSE);
        angle += Mth.clamp(wanted - angle, -nose, nose);
        double lift = Mth.clamp((along - STALLS) / (FLIES - STALLS), 0, 1);
        return heading.scale(along * Math.cos(angle)).add(0, Mth.lerp(lift, (motion.y - GRAVITY) * AIR, along * Math.sin(angle)), 0);
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide) {
            return;
        }
        this.oldPropeller = this.propeller;
        this.oldNose = this.nose;
        this.oldBank = this.bank;
        Vec3 moved = position().subtract(this.xo, this.yo, this.zo);
        double ahead = moved.horizontalDistance();
        boolean flies = !onGround() && ahead > 0.1;
        this.nose += ((flies ? (float) Math.toDegrees(Math.atan2(moved.y, ahead)) : 0) - this.nose) * 0.2F;
        this.bank += ((flies ? Mth.clamp(Mth.wrapDegrees(getYRot() - this.yRotO) * BANK, -MOST_BANK, MOST_BANK) : 0) - this.bank) * 0.15F;
        if (getControllingPassenger() == null || !isFuelled() || isInWater()) {
            return;
        }
        this.propeller += SPIN_IDLE + (float) ahead * SPIN;
        if (this.entityData.get(SMOKES)) {
            DustParticleOptions smoke = new DustParticleOptions(Vec3.fromRGB24(colour().getTextureDiffuseColor()).toVector3f(), SMOKE);
            Vec3 tail = position().add(heading().scale(-2)).add(0, 0.8, 0);
            for (int i = 0; i < PUFFS; i++) {
                Vec3 at = tail.subtract(moved.scale(i / (double) PUFFS));
                level().addParticle(smoke, true, at.x, at.y, at.z, 0, 0, 0);
            }
        }
    }

    public float propeller(float partialTick) {
        return Mth.lerp(partialTick, this.oldPropeller, this.propeller);
    }

    public float nose(float partialTick) {
        return Mth.lerp(partialTick, this.oldNose, this.nose);
    }

    public float bank(float partialTick) {
        return Mth.lerp(partialTick, this.oldBank, this.bank);
    }

    /** One behind the other; the pilot in front. */
    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity entity, EntityDimensions dimensions, float partialTick) {
        return new Vec3(0, SEAT, getPassengers().indexOf(entity) == 1 ? BEHIND : FRONT).yRot(-getYRot() * Mth.DEG_TO_RAD);
    }

    /** A hard landing hurts nobody. */
    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected Item getDropItem() {
        return ModItems.BIPLANE.get();
    }

    /** The wings are wider than what bumps into things. */
    @Override
    public AABB getBoundingBoxForCulling() {
        return getBoundingBox().inflate(3, 1.5, 3);
    }
}
