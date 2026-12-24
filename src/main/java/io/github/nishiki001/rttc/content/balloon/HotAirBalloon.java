package io.github.nishiki001.rttc.content.balloon;

import io.github.nishiki001.rttc.machine.DrivenVehicle;
import io.github.nishiki001.rttc.mixin.LivingEntityAccessor;
import io.github.nishiki001.rttc.registry.ModEntities;
import io.github.nishiki001.rttc.registry.ModItems;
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
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Rises while its pilot holds jump and there is coal, and else sinks slowly. Like with a boat, the pilot's client moves it; the server burns the coal.
 * It floats without gravity, so that servers which forbid flying leave its pilot alone.
 */
public class HotAirBalloon extends DrivenVehicle {
    public static final float WIDTH = 2.4F, HEIGHT = 5.4F;
    /** How long a piece of coal burns, in ticks, and how many fit in. */
    public static final int COAL = 800, MOST = 8 * COAL;
    private static final int PLACES = 2;
    private static final double LIFT = 0.015, RISE = 0.25, SINK = 0.006, FALL = -0.12; // in blocks a tick
    private static final double STEER = 0.013, DRAG = 0.95, GROUND = 0.5;
    private static final double FLOOR = 0.1, SEAT = 0.35;
    /** So far above the highest blocks the air gets too thin. */
    private static final int CEILING = 64;
    private static final EntityDataAccessor<Boolean> FUELLED = SynchedEntityData.defineId(HotAirBalloon.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> BURNING = SynchedEntityData.defineId(HotAirBalloon.class, EntityDataSerializers.BOOLEAN);

    private int fuel; // only the server knows

    public HotAirBalloon(EntityType<? extends HotAirBalloon> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(FUELLED, false);
        builder.define(BURNING, false);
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
        super.tick();
        if (!this.level().isClientSide) {
            Player pilot = getControllingPassenger() instanceof Player player ? player : null;
            burn(pilot, pilot != null && ((LivingEntityAccessor) pilot).rttc$isJumping());
        }
        checkInsideBlocks();
    }

    @Override
    protected void drive(@Nullable Player pilot) {
        boolean lifts = pilot != null && ((LivingEntityAccessor) pilot).rttc$isJumping() && this.entityData.get(FUELLED) && getY() < this.level().getMaxBuildHeight() + CEILING;
        Vec3 motion = fly(getDeltaMovement(), lifts, isInWater(), pilot == null ? 0 : pilot.xxa, pilot == null ? 0 : pilot.zza, pilot == null ? 0 : pilot.getYRot());
        setDeltaMovement(onGround() ? motion.multiply(GROUND, 1, GROUND) : motion);
        move(MoverType.SELF, getDeltaMovement());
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

    /** Coal goes into the burner, dye on the cloth, and everybody else into the basket. */
    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.is(ItemTags.COALS)) {
            if (!this.level().isClientSide) {
                if (this.fuel + COAL <= MOST) {
                    setFuel(this.fuel + COAL);
                    stack.consume(1, player);
                    playSound(SoundEvents.FIRECHARGE_USE, 0.4F, 1.4F);
                }
                tellFuel(player);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        if (paint(player, stack)) {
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
        player.displayClientMessage(Component.translatable("message.rttc.balloon.fuel", this.fuel / 20 / 60, String.format("%02d", this.fuel / 20 % 60), Component.keybind("key.jump")), true);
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

    @Override
    public boolean shouldRiderSit() {
        return false;
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions dimensions, float scale) {
        double side = getPassengers().size() < 2 ? 0 : getPassengers().indexOf(passenger) == 0 ? -SEAT : SEAT;
        return new Vec3(side, FLOOR + passenger.getVehicleAttachmentPoint(this).y, 0);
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
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("fuel", this.fuel);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setFuel(Mth.clamp(tag.getInt("fuel"), 0, MOST));
    }

    /** Without its coal. */
    @Override
    protected ItemStack packed() {
        return getPickResult();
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
