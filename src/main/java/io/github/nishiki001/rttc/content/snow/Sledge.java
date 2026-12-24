package io.github.nishiki001.rttc.content.snow;

import io.github.nishiki001.rttc.registry.ModTags;
import io.github.nishiki001.rttc.machine.DrivenVehicle;
import io.github.nishiki001.rttc.registry.ModItems;
import javax.annotation.Nullable;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Two seats and no engine. Every block downhill makes it faster, every block uphill slower; feet only push it as fast as one walks. */
public class Sledge extends DrivenVehicle {
    public static final float WIDTH = 1.1F, HEIGHT = 0.6F;
    /** Blocks a tick: 24 and 3 a second. */
    static final double FASTEST = 1.2, PUSH = 0.15;
    /** What a block of height gives to the square of the speed: 25 blocks make it 20 blocks a second fast. */
    private static final double HILL = 0.04;
    private static final double SLIDE = 0.995, SCRAPE = 0.85, FASTER = 0.02, BRAKE = 0.04, STILL = 0.003, GRAVITY = 0.08, AIR = 0.98;
    /** Degrees a tick, from this speed on. */
    private static final float TURN = 3;
    private static final double TURN_SPEED = 0.1;
    private static final double SEAT = 0.3, FRONT = 0.25, BACK = -0.45, SPRAY = 0.3;
    private static final int HISS_INTERVAL = 5;

    /** Where it last stood on the ground, or NaN. */
    private double height = Double.NaN;
    private float tilt, oldTilt;

    public Sledge(EntityType<? extends Sledge> type, Level level) {
        super(type, level);
    }

    @Override
    public void tick() {
        super.tick();
        if (!isControlledByLocalInstance()) {
            this.height = Double.NaN;
        }
        if (level().isClientSide) {
            animate();
        }
    }

    @Override
    protected void drive(@Nullable Player driver) {
        if (driver != null || !isAtRest()) {
            drive(driver == null ? 0 : driver.zza, driver == null ? 0 : driver.xxa);
        }
    }

    /** One tick. ahead and left are the keys, from -1 to 1. */
    void drive(float ahead, float left) {
        Vec3 motion = getDeltaMovement();
        double speed = motion.dot(heading());
        if (onGround()) {
            boolean slides = slides();
            double down = Double.isNaN(this.height) ? 0 : this.height - getY();
            this.height = getY();
            if (slides) {
                speed = Math.signum(speed) * Math.sqrt(Math.max(0, speed * speed + down * HILL)) + (speed == 0 && down > 0 ? Math.sqrt(down * HILL) : 0);
            }
            speed *= slides ? SLIDE : SCRAPE;
            if (ahead * speed < 0) {
                speed = Mth.approach((float) speed, 0, (float) BRAKE);
            } else if (ahead != 0 && Math.abs(speed) < PUSH) {
                speed = Mth.clamp(speed + Math.signum(ahead) * FASTER, -PUSH, PUSH);
            } else if (Math.abs(speed) < STILL) {
                speed = 0;
            }
            speed = Mth.clamp(speed, -FASTEST, FASTEST);
            this.turned = (float) (-left * TURN * Mth.clamp(speed / TURN_SPEED, -1, 1));
            setYRot(getYRot() + this.turned);
        }
        Vec3 along = heading().scale(speed);
        setDeltaMovement(along.x, (motion.y - GRAVITY) * AIR, along.z);
        move(MoverType.SELF, getDeltaMovement());
    }

    /** A thin layer of snow is in the same block as the sledge. */
    private boolean slides() {
        return getInBlockState().is(ModTags.SLEDGE_RUNS) || level().getBlockState(getBlockPosBelowThatAffectsMyMovement()).is(ModTags.SLEDGE_RUNS);
    }

    private void animate() {
        Vec3 moved = position().subtract(this.xo, this.yo, this.zo);
        double along = moved.horizontalDistance();
        this.oldTilt = this.tilt;
        this.tilt = Mth.lerp(0.2F, this.tilt, along < 0.02 ? 0 : (float) Mth.clamp(Math.atan2(moved.y, along) * Mth.RAD_TO_DEG, -35, 35));
        if (along < SPRAY || !onGround() && Math.abs(moved.y) > 0.5 || !slides()) {
            return;
        }
        level().addParticle(ParticleTypes.SNOWFLAKE, getRandomX(0.6), getY() + 0.1, getRandomZ(0.6), 0, 0.05, 0);
        if (this.tickCount % HISS_INTERVAL == 0) {
            level().playLocalSound(this, SoundEvents.SNOW_STEP, SoundSource.NEUTRAL, 0.3F, (float) (0.8 + along * 0.5));
        }
    }

    /** Degrees upwards, on the client. */
    public float tilt(float partialTick) {
        return Mth.lerp(partialTick, this.oldTilt, this.tilt);
    }

    /** Colour or a seat. */
    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (paint(player, player.getItemInHand(hand)) || level().isClientSide) {
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        return !player.isSecondaryUseActive() && player.startRiding(this) ? InteractionResult.CONSUME : InteractionResult.PASS;
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return passenger instanceof Player && getPassengers().size() < 2;
    }

    /** Whoever steers sits in front. */
    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity entity, EntityDimensions dimensions, float partialTick) {
        return new Vec3(0, SEAT, getPassengers().indexOf(entity) == 1 ? BACK : FRONT).yRot(-getYRot() * Mth.DEG_TO_RAD);
    }

    @Override
    public float maxUpStep() {
        return 1;
    }

    @Override
    protected float getBlockSpeedFactor() {
        return 1;
    }

    @Override
    protected Item getDropItem() {
        return ModItems.SLEDGE.get();
    }
}
