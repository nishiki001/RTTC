package io.github.nishiki001.rttc.machine;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Something with a colour that the first player in it steers. As with vanilla's boats the driver's own game moves it, and everybody else sees it glide after. */
public abstract class DrivenVehicle extends VehicleEntity {
    private static final EntityDataAccessor<Integer> COLOUR = SynchedEntityData.defineId(DrivenVehicle.class, EntityDataSerializers.INT);
    private static final int REST_INTERVAL = 8;
    /** Degrees in this tick; whoever sits in it turns with it. */
    protected float turned;
    private int lerpSteps;
    private double lerpX, lerpY, lerpZ, lerpYaw;

    protected DrivenVehicle(EntityType<?> type, Level level) {
        super(type, level);
        this.blocksBuilding = true;
    }

    /** Moves it for one tick, only where that is decided. */
    protected abstract void drive(@Nullable Player driver);

    /** Without a driver it only looks now and then whether the ground is still there. */
    protected final boolean isAtRest() {
        return onGround() && getDeltaMovement().horizontalDistanceSqr() <= 1e-6 && (this.tickCount + getId()) % REST_INTERVAL != 0;
    }

    /** What G sounds like, or null. */
    @Nullable
    public SoundEvent horn() {
        return null;
    }

    /** On the server, when G was pressed, for one that does more than sound. */
    public void onHorn() {}

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(COLOUR, DyeColor.RED.getId());
    }

    public DyeColor colour() {
        return DyeColor.byId(this.entityData.get(COLOUR));
    }

    public void setColour(DyeColor colour) {
        this.entityData.set(COLOUR, colour.getId());
    }

    protected Vec3 heading() {
        return Vec3.directionFromRotation(0, getYRot());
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
            drive(getControllingPassenger() instanceof Player player ? player : null);
        } else {
            setDeltaMovement(Vec3.ZERO);
            if (this.lerpSteps > 0) {
                lerpPositionAndRotationStep(this.lerpSteps--, this.lerpX, this.lerpY, this.lerpZ, this.lerpYaw, 0);
            }
        }
    }

    /** Returns whether the stack is a dye, and then it may have painted it. */
    protected boolean paint(Player player, ItemStack stack) {
        DyeColor dye = DyeColor.getColor(stack);
        if (dye != null && dye != colour() && !level().isClientSide) {
            setColour(dye);
            stack.consume(1, player);
            playSound(SoundEvents.DYE_USE, 1, 1);
        }
        return dye != null;
    }

    @Nullable
    @Override
    public LivingEntity getControllingPassenger() {
        return getFirstPassenger() instanceof Player player ? player : null;
    }

    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction move) {
        super.positionRider(passenger, move);
        passenger.setYRot(passenger.getYRot() + this.turned);
        passenger.setYHeadRot(passenger.getYHeadRot() + this.turned);
    }

    /** Beside it if there is a floor, or else out of it, wherever that is. */
    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        Vec3 out = position().add(getCollisionHorizontalEscapeVector(getBbWidth(), passenger.getBbWidth(), passenger.getYRot()));
        for (int down = 0; down <= 1; down++) {
            double floor = Mth.floor(getY()) - down + level().getBlockFloorHeight(BlockPos.containing(out.x, Mth.floor(getY()) - down, out.z));
            Vec3 at = new Vec3(out.x, floor, out.z);
            if (DismountHelper.isBlockFloorValid(floor - Mth.floor(getY()) + down) && DismountHelper.canDismountTo(level(), at, passenger, passenger.getPose())) {
                return at;
            }
        }
        return position().add(0, 0.1, 0);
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
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    protected MovementEmission getMovementEmission() {
        return MovementEmission.EVENTS;
    }

    @Override
    public ItemStack getPickResult() {
        return new ItemStack(getDropItem());
    }

    /** What is left of it when it is broken: with all that it knew. */
    protected ItemStack packed() {
        ItemStack stack = getPickResult();
        CompoundTag tag = new CompoundTag();
        tag.putString("id", EntityType.getKey(getType()).toString());
        addAdditionalSaveData(tag);
        stack.set(DataComponents.ENTITY_DATA, CustomData.of(tag));
        return stack;
    }

    @Override
    public void destroy(Item item) {
        kill();
        if (level().getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
            ItemStack stack = packed();
            stack.set(DataComponents.CUSTOM_NAME, getCustomName());
            spawnAtLocation(stack);
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("colour", colour().getId());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.contains("colour")) {
            setColour(DyeColor.byId(tag.getInt("colour")));
        }
    }
}
