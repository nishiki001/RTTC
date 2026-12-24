package io.github.nishiki001.rttc.content.games;

import io.github.nishiki001.rttc.content.moon.Planet;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import io.github.nishiki001.rttc.registry.ModEntities;
import io.github.nishiki001.rttc.registry.ModItems;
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
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Only the server flies it. It lies where it came down until somebody picks it up. */
public class BalsaGlider extends PlayersBall {
    public static final float WIDTH = 0.5F, HEIGHT = 0.2F;
    private static final EntityDataAccessor<ItemStack> ITEM = SynchedEntityData.defineId(BalsaGlider.class, EntityDataSerializers.ITEM_STACK);
    /** So many ticks from one look at the ground below it to the next. */
    private static final int LOOK_INTERVAL = 10;
    /** What falls after it has hit something keeps this much of its speed. */
    private static final double AIR = 0.98;

    private Gliding flight = new Gliding(0, 0);
    private Vec3 start = Vec3.ZERO;
    /** In degrees a tick: none is quite straight. */
    private float turns;
    /** It has hit something and only falls; and it has come down. */
    private boolean broken, landed;

    public BalsaGlider(EntityType<?> type, Level level) {
        super(type, level);
    }

    BalsaGlider(Level level, Player player, ItemStack stack, double speed, float turns) {
        this(ModEntities.BALSA_GLIDER.get(), level);
        belongTo(player);
        this.entityData.set(ITEM, stack.copyWithCount(1));
        this.flight = new Gliding(speed, -player.getXRot() * Mth.DEG_TO_RAD);
        this.turns = turns;
        this.start = player.getEyePosition().subtract(0, HEIGHT, 0);
        setPos(this.start);
        setYRot(player.getYRot());
        setXRot(player.getXRot());
        setOldPosAndRot();
    }

    public ItemStack item() {
        return this.entityData.get(ITEM);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide || this.landed && (this.tickCount + getId()) % LOOK_INTERVAL != 0) {
            return;
        }
        if (this.landed || this.broken) {
            setDeltaMovement(0, (getDeltaMovement().y - Gliding.GRAVITY) * AIR, 0);
        } else {
            Planet planet = Planet.of(level());
            this.flight.step(planet == null ? 1 : 1 + planet.gravity, planet == null);
            setYRot(getYRot() + this.turns);
            setXRot(Mth.wrapDegrees((float) -Math.toDegrees(this.flight.climb)));
            setDeltaMovement(Vec3.directionFromRotation(0, getYRot()).scale(this.flight.forward()).add(0, this.flight.up(), 0));
        }
        move(MoverType.SELF, getDeltaMovement());
        if (this.horizontalCollision && !this.broken && !this.landed) {
            this.broken = true;
            setDeltaMovement(Vec3.ZERO);
            level().playSound(null, this, SoundEvents.WOOD_HIT, SoundSource.PLAYERS, 0.4F, 1.8F);
        }
        if (onGround() || isInWater()) {
            setDeltaMovement(Vec3.ZERO);
            if (!this.landed) {
                land();
            }
        } else if (getY() < level().getMinBuildHeight() - 64) {
            discard();
        }
    }

    private void land() {
        this.landed = true;
        setXRot(0);
        level().playSound(null, this, SoundEvents.GRASS_STEP, SoundSource.PLAYERS, 0.5F, 1.4F);
        int blocks = (int) this.start.subtract(position()).horizontalDistance(), best = item().getOrDefault(ModDataComponents.BEST_FLIGHT, 0);
        if (blocks > best) {
            ItemStack stack = item().copy();
            stack.set(ModDataComponents.BEST_FLIGHT, blocks);
            this.entityData.set(ITEM, stack);
        }
        if (player() != null) {
            player().displayClientMessage(blocks > best ? Component.translatable("message.rttc.balsa_glider.best", blocks) : Component.translatable("message.rttc.balsa_glider.landed", blocks, best), true);
        }
    }

    boolean isLanded() {
        return this.landed;
    }

    /** Whoever walks over it takes it along. */
    @Override
    public void playerTouch(Player player) {
        if (!level().isClientSide && this.landed && !isRemoved() && (isFree() || player.getInventory().add(item().copy()))) {
            player.take(this, 1);
            discard();
        }
    }

    /** From a tree, for example. */
    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        playerTouch(player);
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    public boolean isAttackable() {
        return false;
    }

    @Override
    public ItemStack getPickResult() {
        return ModItems.BALSA_GLIDER.toStack();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(ITEM, ItemStack.EMPTY);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        ItemStack item = ItemStack.parseOptional(registryAccess(), tag.getCompound("item"));
        this.entityData.set(ITEM, item.isEmpty() ? ModItems.BALSA_GLIDER.toStack() : item);
        this.flight = new Gliding(tag.getDouble("speed"), tag.getDouble("climb"));
        this.turns = tag.getFloat("turns");
        this.start = tag.contains("start_x") ? new Vec3(tag.getDouble("start_x"), getY(), tag.getDouble("start_z")) : position();
        this.broken = tag.getBoolean("broken");
        this.landed = tag.getBoolean("landed");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.put("item", item().saveOptional(registryAccess()));
        tag.putDouble("speed", this.flight.speed);
        tag.putDouble("climb", this.flight.climb);
        tag.putFloat("turns", this.turns);
        tag.putDouble("start_x", this.start.x);
        tag.putDouble("start_z", this.start.z);
        tag.putBoolean("broken", this.broken);
        tag.putBoolean("landed", this.landed);
    }
}
