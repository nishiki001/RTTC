package io.github.nishiki001.rttc.content.saucer;

import io.github.nishiki001.rttc.registry.ModEntities;
import io.github.nishiki001.rttc.registry.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Visitors. They hang above one place, and their beam lifts what lies there: a {@link TradingRecipe} says what they give for it. They also take
 * cows. The entity stays where it is; how it comes and goes is only drawn, from the times that the clients know.
 */
public class Saucer extends Entity {
    public static final float WIDTH = 7, HEIGHT = 2.5F;
    /** Of the beam, and from its foot up to the saucer. */
    public static final float RADIUS = 2, HOVER = 9;
    /** In ticks. */
    public static final int ARRIVES = 100, STAYS = 2400, LEAVES = 60;
    /** So many things they take. */
    static final int TRADES = 16;
    private static final int EFFECT_EVERY = 5, HUM = 40;
    private static final double LIFT = 0.2, INWARDS = 0.1, DOOR = 0.8;
    private static final EntityDataAccessor<Long> CAME = SynchedEntityData.defineId(Saucer.class, EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Long> LEFT = SynchedEntityData.defineId(Saucer.class, EntityDataSerializers.LONG);

    private int trades = TRADES;

    public Saucer(EntityType<? extends Saucer> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.noCulling = true;
        setNoGravity(true);
    }

    /** They come to this place: the lowest block of air there. */
    static Saucer visit(ServerLevel level, BlockPos ground) {
        Saucer saucer = new Saucer(ModEntities.SAUCER.get(), level);
        saucer.setPos(ground.getX() + 0.5, ground.getY() + HOVER, ground.getZ() + 0.5);
        level.addFreshEntity(saucer);
        level.playSound(null, ground, SoundEvents.PORTAL_TRIGGER, SoundSource.NEUTRAL, 2, 1.6F);
        return saucer;
    }

    static boolean isAt(ServerLevel level, BlockPos landing) {
        return !level.getEntitiesOfClass(Saucer.class, new AABB(landing).inflate(1, level.getHeight(), 1)).isEmpty();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(CAME, level().getGameTime()).define(LEFT, level().getGameTime() + ARRIVES + STAYS);
    }

    /** Ticks since it came, and until it goes, or less than 0 while it does. */
    public float age(float partialTick) {
        return level().getGameTime() - this.entityData.get(CAME) + partialTick;
    }

    public float remaining(float partialTick) {
        return this.entityData.get(LEFT) - level().getGameTime() - partialTick;
    }

    public boolean hasBeam() {
        return age(0) >= ARRIVES && remaining(0) > 0;
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel level)) {
            if (hasBeam() && this.random.nextInt(2) == 0) {
                double turn = this.random.nextDouble() * Mth.TWO_PI, away = this.random.nextDouble() * RADIUS;
                level().addParticle(ParticleTypes.END_ROD, getX() + Math.cos(turn) * away, getY() - HOVER + 0.2, getZ() + Math.sin(turn) * away, 0, 0.12, 0);
            }
            return;
        }
        if (remaining(0) <= -LEAVES) {
            discard();
        } else if (hasBeam()) {
            if (this.tickCount % HUM == 0) {
                playSound(SoundEvents.BEACON_AMBIENT, 2, 1.8F);
            }
            lift(level);
        }
    }

    private void lift(ServerLevel level) {
        AABB beam = new AABB(getX() - RADIUS, getY() - HOVER - 0.5, getZ() - RADIUS, getX() + RADIUS, getY(), getZ() + RADIUS);
        for (Entity entity : level.getEntities(this, beam, e -> e.isAlive() && !e.isSpectator() && !e.isPassenger() && e.position().subtract(position()).horizontalDistance() <= RADIUS)) {
            if (entity instanceof ItemEntity item) {
                ItemStack price = price(level, item.getItem());
                if (!price.isEmpty() && raise(item)) {
                    trade(level, item, price);
                }
            } else if (entity instanceof Cow cow && !cow.isBaby() && !cow.hasCustomName() && !cow.isLeashed() && !cow.isVehicle()) {
                effect(cow, MobEffects.SLOW_FALLING, 0); // should they leave before it is up there
                if (raise(cow)) {
                    cow.discard();
                    pay(level, new ItemStack(Items.NETHERITE_SCRAP), 1);
                }
            } else if (entity instanceof Player player && !player.isSecondaryUseActive() && !player.getAbilities().flying && this.tickCount % EFFECT_EVERY == 0) {
                effect(player, MobEffects.SLOW_FALLING, 0);
                if (player.getEyeY() < getY() - 1) { // so that they float below it
                    effect(player, MobEffects.LEVITATION, 3);
                }
            }
            if (this.trades <= 0) {
                this.entityData.set(LEFT, level.getGameTime());
                return;
            }
        }
    }

    private static void effect(LivingEntity entity, Holder<MobEffect> effect, int strength) {
        int ticks = effect == MobEffects.LEVITATION ? 2 * EFFECT_EVERY : 20 * EFFECT_EVERY;
        entity.addEffect(new MobEffectInstance(effect, ticks, strength, true, false));
    }

    /** Returns whether it is up there. */
    private boolean raise(Entity entity) {
        Vec3 inwards = position().subtract(entity.position()).scale(INWARDS);
        entity.setDeltaMovement(inwards.x, LIFT, inwards.z);
        entity.hasImpulse = true;
        entity.resetFallDistance();
        return entity.getY() + entity.getBbHeight() > getY() - DOOR;
    }

    /** What they give for one of these, if anything. */
    static ItemStack price(ServerLevel level, ItemStack offer) {
        SingleRecipeInput input = new SingleRecipeInput(offer);
        return level.getRecipeManager().getRecipeFor(ModRecipes.TRADING.get(), input, level).map(r -> r.value().assemble(input, level.registryAccess())).orElse(ItemStack.EMPTY);
    }

    private void trade(ServerLevel level, ItemEntity item, ItemStack price) {
        int count = Math.min(this.trades, item.getItem().getCount());
        ItemStack rest = item.getItem().copy();
        rest.shrink(count);
        if (rest.isEmpty()) {
            item.discard();
        } else {
            item.setItem(rest);
        }
        pay(level, price, count);
    }

    /** It falls down through the beam. */
    private void pay(ServerLevel level, ItemStack price, int times) {
        this.trades -= times;
        for (int left = times * price.getCount(); left > 0; left -= price.getMaxStackSize()) {
            ItemEntity paid = new ItemEntity(level, getX(), getY() - DOOR, getZ(), price.copyWithCount(Math.min(left, price.getMaxStackSize())), 0, 0, 0);
            paid.setDefaultPickUpDelay();
            level.addFreshEntity(paid);
        }
        playSound(SoundEvents.NOTE_BLOCK_CHIME.value(), 2, 0.8F + 0.2F * this.random.nextInt(6));
    }

    int trades() {
        return this.trades;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return true;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.contains("left")) { // not if somebody summons one
            this.trades = tag.getInt("trades");
            this.entityData.set(CAME, tag.getLong("came"));
            this.entityData.set(LEFT, tag.getLong("left"));
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("trades", this.trades);
        tag.putLong("came", this.entityData.get(CAME));
        tag.putLong("left", this.entityData.get(LEFT));
    }
}
