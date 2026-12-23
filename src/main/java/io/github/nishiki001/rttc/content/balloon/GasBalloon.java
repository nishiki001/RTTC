package io.github.nishiki001.rttc.content.balloon;

import io.github.nishiki001.rttc.registry.ModEntities;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Floats on a string. The string is vanilla's leash, so that fence knots, saving and drawing work as for any animal, only that here the balloon pulls its holder:
 * a few lift a pig, and one is enough for a soft landing.
 */
public class GasBalloon extends Entity implements Leashable {
    public static final float WIDTH = 0.6F, HEIGHT = 0.75F;
    private static final double STRING = 2.2, TOO_LONG = 16, PULL = 0.3;
    private static final double LIFT = 0.012, DRAG = 0.9, PUSH = 0.03, STILL = 1.0E-7;
    private static final int LIFT_INTERVAL = 10, PUSH_INTERVAL = 3;
    /** Balloons for a cubic block of animal. */
    private static final float PER_BLOCK = 4;
    /** A loose one bursts after so many ticks. */
    private static final int LOOSE = 1200;
    private static final EntityDataAccessor<Integer> COLOUR = SynchedEntityData.defineId(GasBalloon.class, EntityDataSerializers.INT);
    @Nullable
    private LeashData leash;
    private int loose;

    public GasBalloon(EntityType<? extends GasBalloon> type, Level level) {
        super(type, level);
        setNoGravity(true);
    }

    /** On a string to the holder. */
    static GasBalloon tie(Level level, Entity holder, ItemStack stack) {
        GasBalloon balloon = new GasBalloon(ModEntities.BALLOON.get(), level);
        balloon.setPos(holder.getRopeHoldPosition(1).add(level.random.nextGaussian() * 0.1, 0.3, level.random.nextGaussian() * 0.1));
        balloon.entityData.set(COLOUR, stack.getOrDefault(DataComponents.BASE_COLOR, DyeColor.byId(level.random.nextInt(DyeColor.values().length))).getId());
        level.addFreshEntity(balloon);
        balloon.setLeashedTo(holder, true);
        balloon.playSound(SoundEvents.LEASH_KNOT_PLACE, 1, 1.4F);
        return balloon;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(COLOUR, DyeColor.RED.getId());
    }

    public DyeColor colour() {
        return DyeColor.byId(this.entityData.get(COLOUR));
    }

    @Nullable
    @Override
    public LeashData getLeashData() {
        return this.leash;
    }

    @Override
    public void setLeashData(@Nullable LeashData leash) {
        this.leash = leash;
    }

    /** Leads can't be put on it. */
    @Override
    public boolean canBeLeashed() {
        return false;
    }

    /** The string has rules of its own. */
    @Override
    public boolean handleLeashAtDistance(Entity holder, float distance) {
        if (distance > TOO_LONG) {
            dropLeash(true, false);
        }
        return false;
    }

    /** Vanilla drops a lead when a leash ends, but this was only a string. */
    @Nullable
    @Override
    public ItemEntity spawnAtLocation(ItemLike item) {
        return null;
    }

    @Override
    protected Vec3 getLeashOffset() {
        return Vec3.ZERO;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            return;
        }
        Entity holder = getLeashHolder();
        this.loose = holder == null ? this.loose + 1 : 0;
        if (this.loose > LOOSE) {
            burst();
            return;
        }
        Vec3 motion = getDeltaMovement().scale(DRAG).add(0, LIFT, 0);
        if (holder != null) {
            Vec3 string = holder.getRopeHoldPosition(1).subtract(position());
            double tight = string.length() - STRING;
            if (tight > 0) {
                motion = motion.add(string.normalize().scale(tight * PULL));
            }
            if (holder instanceof LivingEntity living && (this.tickCount + getId()) % LIFT_INTERVAL == 0) {
                lift(living);
            }
        }
        if ((this.tickCount + getId()) % PUSH_INTERVAL == 0) {
            motion = motion.add(away());
        }
        setDeltaMovement(motion);
        if (motion.lengthSqr() > STILL) {
            move(MoverType.SELF, motion);
        }
    }

    /** From the others on the same bunch. */
    private Vec3 away() {
        Vec3 away = Vec3.ZERO;
        for (GasBalloon other : level().getEntitiesOfClass(GasBalloon.class, getBoundingBox(), balloon -> balloon != this)) {
            Vec3 apart = position().subtract(other.position()).multiply(1, 0.3, 1);
            away = away.add(apart.lengthSqr() < 1.0E-4 ? new Vec3(getId() < other.getId() ? PUSH : -PUSH, 0, 0) : apart.normalize().scale(PUSH));
        }
        return away;
    }

    static int needed(Entity entity) {
        return Mth.ceil(entity.getBbWidth() * entity.getBbWidth() * entity.getBbHeight() * PER_BLOCK);
    }

    /** One of them does it for all: with enough balloons up, with fewer only slowly down. */
    private void lift(LivingEntity holder) {
        List<GasBalloon> all = level().getEntitiesOfClass(GasBalloon.class, holder.getBoundingBox().inflate(TOO_LONG), balloon -> balloon.getLeashHolder() == holder);
        if (all.stream().anyMatch(balloon -> balloon.getId() < getId())) {
            return;
        }
        boolean up = all.size() >= needed(holder) && holder.getY() < level().getMaxBuildHeight();
        holder.addEffect(new MobEffectInstance(up ? MobEffects.LEVITATION : MobEffects.SLOW_FALLING, LIFT_INTERVAL + 2, 0, true, false));
    }

    /** Dye it, or take it back. */
    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        DyeColor dye = DyeColor.getColor(stack);
        if (!level().isClientSide && isAlive()) {
            if (dye == null) {
                discard();
                if (!player.getInventory().add(getPickResult())) {
                    player.drop(getPickResult(), false);
                }
            } else if (dye != colour()) {
                this.entityData.set(COLOUR, dye.getId());
                stack.consume(1, player);
                playSound(SoundEvents.DYE_USE, 1, 1);
            }
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    public ItemStack getPickResult() {
        ItemStack stack = ModItems.BALLOON.toStack();
        stack.set(DataComponents.BASE_COLOR, colour());
        return stack;
    }

    /** Anything bursts it. */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (isInvulnerableTo(source) || level().isClientSide || isRemoved()) {
            return false;
        }
        burst();
        return true;
    }

    private void burst() {
        playSound(SoundEvents.FIREWORK_ROCKET_BLAST, 1, 1.8F);
        ((ServerLevel) level()).sendParticles(ParticleTypes.POOF, getX(), getY(0.5), getZ(), 4, 0.1, 0.1, 0.1, 0.02);
        discard();
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    protected MovementEmission getMovementEmission() {
        return MovementEmission.NONE;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("colour", colour().getId());
        writeLeashData(tag, this.leash);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.entityData.set(COLOUR, DyeColor.byId(tag.getInt("colour")).getId());
        this.leash = readLeashData(tag);
    }
}
