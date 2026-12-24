package io.github.nishiki001.rttc.content.road;

import io.github.nishiki001.rttc.content.oil.DieselTank;
import io.github.nishiki001.rttc.machine.DrivenVehicle;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.state.BlockState;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.kinetic.MachineFilling;
import io.github.nishiki001.rttc.registry.ModItems;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.wrapper.EmptyItemHandler;

/** Two seats and a diesel engine. As with vanilla's boats the driver's own game moves it. It goes where it points, up single blocks, and is only fast on asphalt. */
public class RoadCar extends DrivenVehicle implements Hitch.Owner {
    public static final float WIDTH = 1.4F, HEIGHT = 1.1F;
    public static final int BUCKETS = 4;
    private static final EntityDataAccessor<Boolean> FUELLED = SynchedEntityData.defineId(RoadCar.class, EntityDataSerializers.BOOLEAN);
    /** Blocks a tick: 18 and 7 a second. */
    static final double ROAD = 0.9, ROUGH = 0.35;
    private static final double BACKWARDS = 0.2, FASTER = 0.02, ROLL = 0.01, BRAKE = 0.05;
    static final double GRAVITY = 0.08, AIR = 0.98;
    /** Degrees a tick, from this speed on. */
    private static final float TURN = 3.5F;
    private static final double TURN_SPEED = 0.2;
    private static final int KNOCK_INTERVAL = 4;
    private static final double SEAT = 0.5, SIDE = 0.28, BACK = -0.25, RADIUS = 0.3, BESIDE = 0.6;

    private static final double HOOK = 1.4;
    private final Hitch hitch = new Hitch(this, HOOK);
    private final DieselTank tank = new DieselTank(BUCKETS);
    public final IFluidHandler diesel = this.tank.inlet;
    /** On the client: radians, and degrees to the left. */
    private float wheels, oldWheels, steer, oldSteer;

    public RoadCar(EntityType<? extends RoadCar> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(FUELLED, false);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            animate();
        } else {
            burn();
            makeWay();
        }
        this.hitch.moved();
    }

    @Override
    public Hitch hitch() {
        return this.hitch;
    }

    @Override
    protected void drive(@Nullable Player driver) {
        if (driver != null || !isAtRest()) {
            drive(driver == null ? 0 : driver.zza, driver == null ? 0 : driver.xxa);
        }
    }

    @Override
    public SoundEvent horn() {
        return SoundEvents.NOTE_BLOCK_BIT.value();
    }

    /** One tick. ahead and left are the keys, from -1 to 1. */
    void drive(float ahead, float left) {
        Vec3 heading = heading(), motion = getDeltaMovement();
        double speed = motion.dot(heading);
        boolean runs = isFuelled() && !isInWater();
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

    protected final boolean isFuelled() {
        return this.entityData.get(FUELLED);
    }

    private boolean isOnRoad() {
        BlockState below = level().getBlockState(getBlockPosBelowThatAffectsMyMovement());
        return below.getBlock().getSpeedFactor() > 1 || below.is(ModBlocks.MOON_DUST) || below.is(ModBlocks.MARS_DUST); // a moon buggy
    }

    /** The server sees which keys the driver holds. */
    private void burn() {
        LivingEntity driver = getControllingPassenger();
        if (driver != null && (runsUnderWater() || !isInWater()) && (Math.abs(driver.zza) > 0.01F || Math.abs(driver.xxa) > 0.01F && runsUnderWater())) {
            for (int i = 0; i < thirst(); i++) {
                this.tank.burn();
            }
        }
        this.entityData.set(FUELLED, !this.tank.isEmpty());
    }

    /** Whether the engine doesn't mind water. Such a one also drives to the side. */
    protected boolean runsUnderWater() {
        return false;
    }

    /** Where its smoke comes out: to the left, up and ahead of its middle. */
    protected Vec3 exhaust() {
        return new Vec3(0, 0.3, -1.3);
    }

    /** How many cars would burn as much. */
    protected int thirst() {
        return 1;
    }

    /** Animals are pushed out of the way; nobody gets hurt. */
    private void makeWay() {
        if (isVehicle()) {
            for (Entity other : level().getEntities(this, getBoundingBox().inflate(0.2, 0, 0.2), EntitySelector.pushableBy(this))) {
                push(other);
            }
        }
    }

    private void animate() {
        this.oldWheels = this.wheels;
        this.oldSteer = this.steer;
        double moved = position().subtract(this.xo, this.yo, this.zo).dot(heading());
        this.wheels += (float) (moved / RADIUS);
        LivingEntity driver = getControllingPassenger();
        float wanted = isControlledByLocalInstance() && driver != null ? driver.xxa * 25 : Mth.clamp(Mth.wrapDegrees(this.yRotO - getYRot()) * 8, -25, 25);
        this.steer = Mth.approach(this.steer, wanted, 5);
        if (driver == null || !isFuelled()) {
            return;
        }
        if (this.tickCount % KNOCK_INTERVAL == 0) {
            level().playLocalSound(this, SoundEvents.PISTON_CONTRACT, SoundSource.NEUTRAL, 0.05F, (float) (0.6 + Math.min(1, Math.abs(moved))));
        }
        if (this.random.nextInt(4) == 0) {
            Vec3 exhaust = position().add(exhaust().yRot(-getYRot() * Mth.DEG_TO_RAD));
            level().addParticle(ParticleTypes.SMOKE, exhaust.x, exhaust.y, exhaust.z, 0, 0.02, 0);
        }
    }

    public float wheels(float partialTick) {
        return Mth.lerp(partialTick, this.oldWheels, this.wheels);
    }

    public float steer(float partialTick) {
        return Mth.lerp(partialTick, this.oldSteer, this.steer);
    }

    /** Colour, fuel, or a seat. */
    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (paint(player, stack)) {
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (MachineFilling.use(stack, level(), player, hand, this.diesel, EmptyItemHandler.INSTANCE).consumesAction()) {
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (player.isSecondaryUseActive()) {
            if (!level().isClientSide && hand == InteractionHand.MAIN_HAND) {
                look(player);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (level().isClientSide) {
            return InteractionResult.SUCCESS;
        }
        return player.startRiding(this) ? InteractionResult.CONSUME : InteractionResult.PASS;
    }

    /** Somebody sneaks and clicks. */
    protected void look(Player player) {
        player.displayClientMessage(status(), true);
    }

    Component status() {
        return Component.translatable("message.rttc.road_car." + (this.tank.isEmpty() ? "empty" : "fuel"), this.tank.buckets(), BUCKETS);
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return passenger instanceof Player && getPassengers().size() < seats();
    }

    protected int seats() {
        return 2;
    }

    /** The driver sits on the left. */
    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity entity, EntityDimensions dimensions, float partialTick) {
        return new Vec3(getPassengers().indexOf(entity) == 1 ? -SIDE : SIDE, SEAT, BACK).yRot(-getYRot() * Mth.DEG_TO_RAD);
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

    @Override
    protected Item getDropItem() {
        return ModItems.ROAD_CAR.get();
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        this.tank.save(tag, registryAccess());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.tank.load(tag, registryAccess());
    }
}
