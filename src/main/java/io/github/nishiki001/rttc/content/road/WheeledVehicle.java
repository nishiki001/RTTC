package io.github.nishiki001.rttc.content.road;

import io.github.nishiki001.rttc.machine.DrivenVehicle;
import net.minecraft.world.level.block.state.BlockState;
import io.github.nishiki001.rttc.registry.ModBlocks;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** With wheels, or something like them. It goes where it points, up single blocks, and is only fast on a road. */
public abstract class WheeledVehicle extends DrivenVehicle {
    /** Blocks a tick: 18 and 7 a second. */
    static final double ROAD = 0.9, ROUGH = 0.35;
    private static final double BACKWARDS = 0.2, FASTER = 0.02, ROLL = 0.01, BRAKE = 0.05;
    static final double GRAVITY = 0.08, AIR = 0.98;
    /** Degrees a tick, from this speed on. */
    private static final float TURN = 3.5F;
    private static final double TURN_SPEED = 0.2;
    private static final double BESIDE = 0.6;

    /** On the client: radians, and degrees to the left. */
    private float wheels, oldWheels, steer, oldSteer;

    protected WheeledVehicle(EntityType<? extends WheeledVehicle> type, Level level) {
        super(type, level);
    }

    /** Whether its driver can make it go faster. */
    protected abstract boolean runs();

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            animate(position().subtract(this.xo, this.yo, this.zo).dot(heading()));
        } else {
            makeWay();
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
        Vec3 heading = heading(), motion = getDeltaMovement();
        double speed = motion.dot(heading);
        boolean runs = runs();
        if (ahead * speed < 0) {
            speed = Mth.approach((float) speed, 0, (float) BRAKE);
        } else if (ahead != 0 && runs) {
            double most = ahead > 0 ? top() : BACKWARDS;
            speed = Math.abs(speed) > most ? speed * 0.95 : Mth.clamp(speed + Math.signum(ahead) * FASTER, -most, most);
        } else {
            speed = Mth.approach((float) speed, 0, (float) (isInWater() ? BRAKE : ROLL));
        }
        if (onGround()) {
            this.turned = (float) (-left * TURN * Mth.clamp(speed / TURN_SPEED, -1, 1));
            setYRot(getYRot() + this.turned);
        }
        Vec3 along = heading().scale(speed);
        setDeltaMovement(along.x, (motion.y - GRAVITY) * AIR, along.z);
        move(MoverType.SELF, getDeltaMovement());
    }

    /** How fast it can go here. */
    protected double top() {
        return isOnRoad() ? ROAD : ROUGH;
    }

    private boolean isOnRoad() {
        BlockState below = level().getBlockState(getBlockPosBelowThatAffectsMyMovement());
        return below.getBlock().getSpeedFactor() > 1 || below.is(ModBlocks.MOON_DUST) || below.is(ModBlocks.MARS_DUST); // a moon buggy
    }

    /** Animals are pushed out of the way; nobody gets hurt. */
    private void makeWay() {
        if (isVehicle()) {
            for (Entity other : level().getEntities(this, getBoundingBox().inflate(0.2, 0, 0.2), EntitySelector.pushableBy(this))) {
                push(other);
            }
        }
    }

    /** On the client. moved: blocks ahead in this tick. */
    protected void animate(double moved) {
        this.oldWheels = this.wheels;
        this.oldSteer = this.steer;
        this.wheels += (float) (moved / radius());
        LivingEntity driver = getControllingPassenger();
        float wanted = isControlledByLocalInstance() && driver != null ? driver.xxa * 25 : Mth.clamp(Mth.wrapDegrees(this.yRotO - getYRot()) * 8, -25, 25);
        this.steer = Mth.approach(this.steer, wanted, 5);
    }

    /** Of its wheels, in blocks. */
    protected double radius() {
        return 0.3;
    }

    public float wheels(float partialTick) {
        return Mth.lerp(partialTick, this.oldWheels, this.wheels);
    }

    public float steer(float partialTick) {
        return Mth.lerp(partialTick, this.oldSteer, this.steer);
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return passenger instanceof Player && getPassengers().size() < seats();
    }

    protected int seats() {
        return 2;
    }

    /** On their own side if there is room, else on the other, else on top. */
    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        double beside = getBbWidth() / 2 + BESIDE, left = passenger.position().subtract(position()).yRot(getYRot() * Mth.DEG_TO_RAD).x < 0 ? -beside : beside;
        for (int side = 1; side >= -1; side -= 2) {
            Vec3 out = position().add(new Vec3(side * left, 0, 0).yRot(-getYRot() * Mth.DEG_TO_RAD));
            for (int up = 1; up >= -1; up--) {
                BlockPos pos = BlockPos.containing(out.x, getY() + up, out.z);
                double floor = level().getBlockFloorHeight(pos);
                Vec3 place = new Vec3(out.x, pos.getY() + floor, out.z);
                if (DismountHelper.isBlockFloorValid(floor) && DismountHelper.canDismountTo(level(), place, passenger, Pose.STANDING)) {
                    return place;
                }
            }
        }
        return super.getDismountLocationForPassenger(passenger);
    }

    @Override
    public float maxUpStep() {
        return 1;
    }

    /** Asphalt is already in {@link #drive}. */
    @Override
    protected float getBlockSpeedFactor() {
        return 1;
    }

    @Override
    public boolean canBeCollidedWith() {
        return true;
    }
}
