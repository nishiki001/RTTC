package io.github.nishiki001.rttc.content.weather;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Flies straight up and does something there. If it can't, it falls down as an item. */
public abstract class SkyRocket extends ThrowableItemProjectile {
    /** In ticks. */
    public static final int FLIGHT = 50;
    private static final double START = 0.15, FASTER = 0.04;

    protected SkyRocket(EntityType<? extends SkyRocket> type, Level level) {
        super(type, level);
    }

    protected SkyRocket(EntityType<? extends SkyRocket> type, Level level, Vec3 at, ItemStack item) {
        super(type, at.x, at.y, at.z, level);
        setItem(item);
    }

    /** Returns false if that is impossible here. */
    protected abstract boolean arrive(ServerLevel level);

    public interface Kind {
        SkyRocket create(ServerLevel level, Vec3 at, ItemStack item);
    }

    /** Sets one up on the block that was clicked. */
    public static InteractionResult launch(UseOnContext context, int cooldown, Kind kind) {
        if (context.getLevel() instanceof ServerLevel level) {
            Player player = context.getPlayer();
            ItemStack stack = context.getItemInHand();
            Vec3 at = context.getClickLocation().add(Vec3.atLowerCornerOf(context.getClickedFace().getNormal()).scale(0.3));
            SkyRocket rocket = kind.create(level, at, stack);
            rocket.setOwner(player);
            level.addFreshEntity(rocket);
            level.playSound(null, at.x, at.y, at.z, SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.AMBIENT, 3, 0.7F);
            if (player != null) {
                player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
                player.getCooldowns().addCooldown(stack.getItem(), cooldown);
            }
            stack.consume(1, player);
        }
        return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
    }

    @Override
    public void tick() {
        setDeltaMovement(0, START + FASTER * this.tickCount, 0);
        super.tick();
        if (level().isClientSide) {
            level().addParticle(ParticleTypes.FIREWORK, getX(), getY(), getZ(), this.random.nextGaussian() * 0.05, -0.3, this.random.nextGaussian() * 0.05);
            level().addParticle(ParticleTypes.LARGE_SMOKE, getX(), getY(), getZ(), 0, -0.1, 0);
        } else if (!isRemoved() && this.tickCount >= FLIGHT) {
            if (arrive((ServerLevel) level())) {
                discard();
            } else {
                fizzle();
            }
        }
    }

    private void fizzle() {
        level().playSound(null, getX(), getY(), getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.AMBIENT, 1, 1);
        spawnAtLocation(getItem());
        discard();
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        return false;
    }

    @Override
    protected void onHitBlock(BlockHitResult hit) {
        super.onHitBlock(hit);
        if (!level().isClientSide) {
            fizzle();
        }
    }

    @Override
    protected double getDefaultGravity() {
        return 0;
    }
}
