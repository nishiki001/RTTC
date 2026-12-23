package io.github.nishiki001.rttc.content.road;

import net.minecraft.world.level.block.state.BlockState;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.kinetic.MachineFilling;
import io.github.nishiki001.rttc.registry.ModEntities;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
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
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.wrapper.EmptyItemHandler;

/** Two seats and a diesel engine. As with vanilla's boats the driver's own game moves it. It goes where it points, up single blocks, and is only fast on asphalt. */
public class RoadCar extends VehicleEntity {
    public static final float WIDTH = 1.4F, HEIGHT = 1.1F;
    public static final int BUCKETS = 4;
    private static final EntityDataAccessor<Boolean> FUELLED = SynchedEntityData.defineId(RoadCar.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> COLOUR = SynchedEntityData.defineId(RoadCar.class, EntityDataSerializers.INT);
    /** Blocks a tick: 18 and 7 a second. */
    static final double ROAD = 0.9, ROUGH = 0.35;
    private static final double BACKWARDS = 0.2, FASTER = 0.02, ROLL = 0.01, BRAKE = 0.05, GRAVITY = 0.08, AIR = 0.98;
    /** Degrees a tick, from this speed on. */
    private static final float TURN = 3.5F;
    private static final double TURN_SPEED = 0.2;
    /** Ticks for 1 mB, as in the locomotive. */
    private static final int DIESEL_TICKS = 4;
    private static final int KNOCK_INTERVAL = 4, REST_INTERVAL = 8;
    private static final double SEAT = 0.5, SIDE = 0.28, BACK = -0.25, RADIUS = 0.3;

    private final FluidTank tank = new FluidTank(BUCKETS * FluidType.BUCKET_VOLUME, fluid -> fluid.is(ModFluids.DIESEL.source));
    public final IFluidHandler diesel = TankAccess.fillOnly(this.tank);
    private int driven;
    private float turned;
    /** On the client: radians, and degrees to the left. */
    private float wheels, oldWheels, steer, oldSteer;
    private int lerpSteps;
    private double lerpX, lerpY, lerpZ, lerpYaw;

    public RoadCar(EntityType<? extends RoadCar> type, Level level) {
        super(type, level);
        this.blocksBuilding = true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(FUELLED, false);
        builder.define(COLOUR, DyeColor.RED.getId());
    }

    public DyeColor colour() {
        return DyeColor.byId(this.entityData.get(COLOUR));
    }

    @Override
    public void tick() {
        if (getHurtTime() > 0) {
            setHurtTime(getHurtTime() - 1);
        }
        if (getDamage() > 0) {
            setDamage(getDamage() - 1);
        }
        super.tick();
        this.turned = 0;
        if (isControlledByLocalInstance()) {
            this.lerpSteps = 0;
            syncPacketPositionCodec(getX(), getY(), getZ());
            LivingEntity driver = getControllingPassenger();
            if (driver != null || !onGround() || getDeltaMovement().horizontalDistanceSqr() > 1e-6 || (this.tickCount + getId()) % REST_INTERVAL == 0) {
                drive(driver == null ? 0 : driver.zza, driver == null ? 0 : driver.xxa);
            }
        } else {
            setDeltaMovement(Vec3.ZERO);
            if (this.lerpSteps > 0) {
                lerpPositionAndRotationStep(this.lerpSteps, this.lerpX, this.lerpY, this.lerpZ, this.lerpYaw, 0);
                this.lerpSteps--;
            }
        }
        if (level().isClientSide) {
            animate();
        } else {
            burn();
            makeWay();
        }
    }

    /** One tick. ahead and left are the keys, from -1 to 1. */
    void drive(float ahead, float left) {
        Vec3 heading = heading(), motion = getDeltaMovement();
        double speed = motion.dot(heading);
        boolean runs = this.entityData.get(FUELLED) && !isInWater();
        if (ahead * speed < 0) {
            speed = Mth.approach((float) speed, 0, (float) BRAKE);
        } else if (ahead != 0 && runs) {
            double most = ahead > 0 ? isOnRoad() ? ROAD : ROUGH : BACKWARDS;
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

    private boolean isOnRoad() {
        BlockState below = level().getBlockState(getBlockPosBelowThatAffectsMyMovement());
        return below.getBlock().getSpeedFactor() > 1 || below.is(ModBlocks.MOON_DUST); // a moon buggy
    }

    private Vec3 heading() {
        return Vec3.directionFromRotation(0, getYRot());
    }

    /** The server sees which keys the driver holds. */
    private void burn() {
        LivingEntity driver = getControllingPassenger();
        if (driver != null && Math.abs(driver.zza) > 0.01F && !this.tank.isEmpty() && ++this.driven >= DIESEL_TICKS) {
            this.driven = 0;
            this.tank.drain(1, IFluidHandler.FluidAction.EXECUTE);
        }
        this.entityData.set(FUELLED, !this.tank.isEmpty());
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
        if (driver == null || !this.entityData.get(FUELLED)) {
            return;
        }
        if (this.tickCount % KNOCK_INTERVAL == 0) {
            level().playLocalSound(this, SoundEvents.PISTON_CONTRACT, SoundSource.NEUTRAL, 0.05F, (float) (0.6 + Math.min(1, Math.abs(moved))));
        }
        if (this.random.nextInt(4) == 0) {
            Vec3 exhaust = position().add(heading().scale(-1.3)).add(0, 0.3, 0);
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
        if (stack.getItem() instanceof DyeItem dye) {
            if (dye.getDyeColor() == colour()) {
                return InteractionResult.PASS;
            }
            if (!level().isClientSide) {
                this.entityData.set(COLOUR, dye.getDyeColor().getId());
                stack.consume(1, player);
                level().playSound(null, this, SoundEvents.DYE_USE, SoundSource.PLAYERS, 1, 1);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (MachineFilling.use(stack, level(), player, hand, this.diesel, EmptyItemHandler.INSTANCE).consumesAction()) {
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (player.isSecondaryUseActive()) {
            if (!level().isClientSide && hand == InteractionHand.MAIN_HAND) {
                player.displayClientMessage(status(), true);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (level().isClientSide) {
            return InteractionResult.SUCCESS;
        }
        return player.startRiding(this) ? InteractionResult.CONSUME : InteractionResult.PASS;
    }

    Component status() {
        return Component.translatable("message.rttc.road_car." + (this.tank.isEmpty() ? "empty" : "fuel"), String.format(Locale.ROOT, "%.1f", this.tank.getFluidAmount() / (float) FluidType.BUCKET_VOLUME), BUCKETS);
    }

    @Nullable
    @Override
    public LivingEntity getControllingPassenger() {
        return getFirstPassenger() instanceof Player player ? player : null;
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return passenger instanceof Player && getPassengers().size() < 2;
    }

    /** The driver sits on the left. */
    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity entity, EntityDimensions dimensions, float partialTick) {
        return new Vec3(getPassengers().indexOf(entity) == 1 ? -SIDE : SIDE, SEAT, BACK).yRot(-getYRot() * Mth.DEG_TO_RAD);
    }

    /** Whoever sits in it turns with it. */
    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction move) {
        super.positionRider(passenger, move);
        passenger.setYRot(passenger.getYRot() + this.turned);
        passenger.setYHeadRot(passenger.getYHeadRot() + this.turned);
    }

    /** Beside it if there is room, else on top. */
    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        Vec3 beside = position().add(new Vec3(getPassengers().indexOf(passenger) == 1 || passenger.getVehicle() != this && passenger.getX() < getX() ? -1.3 : 1.3, 0, 0).yRot(-getYRot() * Mth.DEG_TO_RAD));
        for (int up = 1; up >= -1; up--) {
            BlockPos pos = BlockPos.containing(beside.x, getY() + up, beside.z);
            double floor = level().getBlockFloorHeight(pos);
            Vec3 place = new Vec3(beside.x, pos.getY() + floor, beside.z);
            if (DismountHelper.isBlockFloorValid(floor) && DismountHelper.canDismountTo(level(), place, passenger, Pose.STANDING)) {
                return place;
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
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    protected Entity.MovementEmission getMovementEmission() {
        return Entity.MovementEmission.EVENTS;
    }

    @Override
    public void lerpTo(double x, double y, double z, float yaw, float pitch, int steps) {
        this.lerpX = x;
        this.lerpY = y;
        this.lerpZ = z;
        this.lerpYaw = yaw;
        this.lerpSteps = steps;
    }

    @Override
    public double lerpTargetX() {
        return this.lerpSteps > 0 ? this.lerpX : getX();
    }

    @Override
    public double lerpTargetY() {
        return this.lerpSteps > 0 ? this.lerpY : getY();
    }

    @Override
    public double lerpTargetZ() {
        return this.lerpSteps > 0 ? this.lerpZ : getZ();
    }

    @Override
    public float lerpTargetYRot() {
        return this.lerpSteps > 0 ? (float) this.lerpYaw : getYRot();
    }

    @Override
    protected Item getDropItem() {
        return ModItems.ROAD_CAR.get();
    }

    @Override
    public ItemStack getPickResult() {
        return new ItemStack(getDropItem());
    }

    /** The item keeps the colour and the diesel. */
    @Override
    public void destroy(Item item) {
        kill();
        if (level().getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
            ItemStack stack = new ItemStack(item);
            stack.set(DataComponents.CUSTOM_NAME, getCustomName());
            CompoundTag tag = new CompoundTag();
            tag.putString("id", ModEntities.ROAD_CAR.getId().toString());
            addAdditionalSaveData(tag);
            stack.set(DataComponents.ENTITY_DATA, CustomData.of(tag));
            spawnAtLocation(stack);
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("colour", this.entityData.get(COLOUR));
        tag.put("diesel", this.tank.writeToNBT(registryAccess(), new CompoundTag()));
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.contains("colour")) {
            this.entityData.set(COLOUR, DyeColor.byId(tag.getInt("colour")).getId());
        }
        this.tank.readFromNBT(registryAccess(), tag.getCompound("diesel"));
    }
}
