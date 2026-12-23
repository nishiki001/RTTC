package io.github.nishiki001.rttc.content.balloon;

import io.github.nishiki001.rttc.mixin.LivingEntityAccessor;
import io.github.nishiki001.rttc.registry.ModEntities;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Rises while its pilot holds jump and there is coal, and else sinks slowly. Like with a boat, the pilot's client moves it; the server burns the coal.
 * It floats without gravity, so that servers which forbid flying leave its pilot alone.
 */
public class HotAirBalloon extends VehicleEntity {
    public static final float WIDTH = 2.4F, HEIGHT = 5.4F;
    /** How long a piece of coal burns, in ticks, and how many fit in. */
    public static final int COAL = 800, MOST = 8 * COAL;
    private static final int PLACES = 2;
    private static final double LIFT = 0.015, RISE = 0.25, SINK = 0.006, FALL = -0.12; // in blocks a tick
    private static final double STEER = 0.013, DRAG = 0.95, GROUND = 0.5;
    private static final double FLOOR = 0.1, SEAT = 0.35;
    /** So far above the highest blocks the air gets too thin. */
    private static final int CEILING = 64;
    private static final EntityDataAccessor<Integer> COLOUR = SynchedEntityData.defineId(HotAirBalloon.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> FUELLED = SynchedEntityData.defineId(HotAirBalloon.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> BURNING = SynchedEntityData.defineId(HotAirBalloon.class, EntityDataSerializers.BOOLEAN);

    private int fuel; // only the server knows
    private int lerpSteps;
    private double lerpX, lerpY, lerpZ;

    public HotAirBalloon(EntityType<? extends HotAirBalloon> type, Level level) {
        super(type, level);
        this.blocksBuilding = true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(COLOUR, DyeColor.RED.getId());
        builder.define(FUELLED, false);
        builder.define(BURNING, false);
    }

    public DyeColor colour() {
        return DyeColor.byId(this.entityData.get(COLOUR));
    }

    void setColour(DyeColor colour) {
        this.entityData.set(COLOUR, colour.getId());
    }

    public boolean isBurning() {
        return this.entityData.get(BURNING);
    }

    int fuel() {
        return this.fuel;
    }

    void setFuel(int fuel) {
        this.fuel = fuel;
        this.entityData.set(FUELLED, fuel > 0);
    }

    @Override
    public boolean isNoGravity() {
        return true;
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
        Player pilot = getControllingPassenger() instanceof Player player ? player : null;
        boolean wants = pilot != null && ((LivingEntityAccessor) pilot).rttc$isJumping();
        if (!this.level().isClientSide) {
            burn(pilot, wants);
        }
        if (isControlledByLocalInstance()) {
            this.lerpSteps = 0;
            syncPacketPositionCodec(getX(), getY(), getZ());
            boolean lifts = wants && this.entityData.get(FUELLED) && getY() < this.level().getMaxBuildHeight() + CEILING;
            Vec3 motion = fly(getDeltaMovement(), lifts, isInWater(), pilot == null ? 0 : pilot.xxa, pilot == null ? 0 : pilot.zza, pilot == null ? 0 : pilot.getYRot());
            setDeltaMovement(onGround() ? motion.multiply(GROUND, 1, GROUND) : motion);
            move(MoverType.SELF, getDeltaMovement());
        } else {
            setDeltaMovement(Vec3.ZERO);
            if (this.lerpSteps > 0) {
                lerpPositionAndRotationStep(this.lerpSteps--, this.lerpX, this.lerpY, this.lerpZ, getYRot(), getXRot());
            }
        }
        checkInsideBlocks();
    }

    /** How it moves in the next tick. */
    static Vec3 fly(Vec3 motion, boolean lifts, boolean afloat, float left, float forward, float yaw) {
        double y = lifts || afloat ? Math.min(RISE, motion.y + LIFT) : Math.max(FALL, motion.y - SINK);
        double sin = Mth.sin(yaw * Mth.DEG_TO_RAD), cos = Mth.cos(yaw * Mth.DEG_TO_RAD);
        return new Vec3((motion.x + (left * cos - forward * sin) * STEER) * DRAG, y, (motion.z + (forward * cos + left * sin) * STEER) * DRAG);
    }

    /** When the coal runs out, the next piece comes out of the pilot's pockets. */
    private void burn(@Nullable Player pilot, boolean wants) {
        if (wants && this.fuel == 0) {
            for (ItemStack stack : pilot.getInventory().items) {
                if (stack.is(ItemTags.COALS)) {
                    stack.consume(1, pilot);
                    setFuel(COAL);
                    break;
                }
            }
            if (this.fuel == 0 && this.tickCount % 20 == 0) {
                pilot.displayClientMessage(Component.translatable("message.rttc.balloon.no_coal"), true);
            }
        }
        boolean burns = wants && this.fuel > 0;
        if (burns) {
            setFuel(this.fuel - 1);
            if (this.tickCount % 8 == 0) {
                playSound(SoundEvents.BLAZE_BURN, 0.5F, 0.6F);
            }
        }
        this.entityData.set(BURNING, burns);
    }

    @Override
    public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps) {
        this.lerpX = x;
        this.lerpY = y;
        this.lerpZ = z;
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

    /** Coal goes into the burner, dye on the cloth, and everybody else into the basket. */
    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        DyeColor dye = DyeColor.getColor(stack);
        boolean coal = stack.is(ItemTags.COALS);
        if (coal || dye != null) {
            if (!this.level().isClientSide) {
                if (coal && this.fuel + COAL <= MOST) {
                    setFuel(this.fuel + COAL);
                    stack.consume(1, player);
                    playSound(SoundEvents.FIRECHARGE_USE, 0.4F, 1.4F);
                } else if (dye != null && dye != colour()) {
                    setColour(dye);
                    stack.consume(1, player);
                    playSound(SoundEvents.DYE_USE, 1, 1);
                }
                if (coal) {
                    tellFuel(player);
                }
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        if (player.isSecondaryUseActive() || !canAddPassenger(player)) {
            return InteractionResult.PASS;
        }
        if (!this.level().isClientSide && player.startRiding(this)) {
            tellFuel(player);
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide);
    }

    private void tellFuel(Player player) {
        player.displayClientMessage(Component.translatable("message.rttc.balloon.fuel", this.fuel / 20 / 60, String.format("%02d", this.fuel / 20 % 60)), true);
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return getPassengers().size() < PLACES;
    }

    /** It always comes down gently, but vanilla would count every block for those in it. */
    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Nullable
    @Override
    public LivingEntity getControllingPassenger() {
        return getFirstPassenger() instanceof Player player ? player : null;
    }

    @Override
    public boolean shouldRiderSit() {
        return false;
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions dimensions, float scale) {
        double side = getPassengers().size() < 2 ? 0 : getPassengers().indexOf(passenger) == 0 ? -SEAT : SEAT;
        return new Vec3(side, FLOOR + passenger.getVehicleAttachmentPoint(this).y, 0);
    }

    /** Beside the basket if there is a floor, or else out of it, wherever that is. */
    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        Vec3 out = position().add(getCollisionHorizontalEscapeVector(getBbWidth(), passenger.getBbWidth(), passenger.getYRot()));
        for (int down = 0; down <= 1; down++) {
            double floor = Mth.floor(getY()) - down + this.level().getBlockFloorHeight(BlockPos.containing(out.x, Mth.floor(getY()) - down, out.z));
            Vec3 at = new Vec3(out.x, floor, out.z);
            if (DismountHelper.isBlockFloorValid(floor - Mth.floor(getY()) + down) && DismountHelper.canDismountTo(this.level(), at, passenger, passenger.getPose())) {
                return at;
            }
        }
        return position().add(0, FLOOR, 0);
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
    protected Item getDropItem() {
        return ModItems.HOT_AIR_BALLOON.get();
    }

    /** With its colour. */
    @Override
    public ItemStack getPickResult() {
        ItemStack stack = ModItems.HOT_AIR_BALLOON.toStack();
        stack.set(DataComponents.BASE_COLOR, colour());
        return stack;
    }

    @Override
    protected void destroy(DamageSource source) {
        kill();
        if (this.level().getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
            ItemStack stack = getPickResult();
            stack.set(DataComponents.CUSTOM_NAME, getCustomName());
            spawnAtLocation(stack);
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("fuel", this.fuel);
        tag.putInt("colour", colour().getId());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        setFuel(Mth.clamp(tag.getInt("fuel"), 0, MOST));
        setColour(DyeColor.byId(tag.getInt("colour")));
    }

    static HotAirBalloon place(Level level, Vec3 at, ItemStack stack) {
        HotAirBalloon balloon = ModEntities.HOT_AIR_BALLOON.get().create(level);
        balloon.setPos(at);
        balloon.xo = at.x;
        balloon.yo = at.y;
        balloon.zo = at.z;
        balloon.setColour(stack.getOrDefault(DataComponents.BASE_COLOR, DyeColor.RED));
        balloon.setCustomName(stack.get(DataComponents.CUSTOM_NAME));
        return balloon;
    }

    /** The cloth is a bit bigger than what bumps into things. */
    @Override
    public AABB getBoundingBoxForCulling() {
        return getBoundingBox().inflate(0.8, 0.4, 0.8);
    }
}
