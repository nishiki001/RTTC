package io.github.nishiki001.rttc.content.weather;

import io.github.nishiki001.rttc.registry.ModEntities;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Flies up, bursts, and the weather changes. If it can't, it falls down as an item. */
public class WeatherRocket extends ThrowableItemProjectile {
    /** In ticks. */
    static final int FLIGHT = 50;
    private static final double START = 0.15, FASTER = 0.04;
    /** How long the new weather lasts; both within what vanilla itself rolls. */
    private static final int CLEAR = 24_000, STORM = 12_000;

    public WeatherRocket(EntityType<? extends WeatherRocket> type, Level level) {
        super(type, level);
    }

    WeatherRocket(Level level, Vec3 at, ItemStack item) {
        super(ModEntities.WEATHER_ROCKET.get(), at.x, at.y, at.z, level);
        setItem(item);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.SUNSHINE_ROCKET.get();
    }

    /** Where there is weather at all, and nobody has stopped it. */
    static boolean canChange(ServerLevel level) {
        return level.dimension() == Level.OVERWORLD && level.getGameRules().getBoolean(GameRules.RULE_WEATHER_CYCLE);
    }

    static void change(ServerLevel level, boolean storm) {
        if (storm) {
            level.setWeatherParameters(0, STORM, true, true);
        } else {
            level.setWeatherParameters(CLEAR, 0, false, false);
        }
    }

    @Override
    public void tick() {
        setDeltaMovement(0, START + FASTER * this.tickCount, 0);
        super.tick();
        if (level().isClientSide) {
            level().addParticle(ParticleTypes.FIREWORK, getX(), getY(), getZ(), this.random.nextGaussian() * 0.05, -0.3, this.random.nextGaussian() * 0.05);
            level().addParticle(ParticleTypes.LARGE_SMOKE, getX(), getY(), getZ(), 0, -0.1, 0);
        } else if (!isRemoved() && this.tickCount >= FLIGHT) {
            burst((ServerLevel) level());
        }
    }

    private void burst(ServerLevel level) {
        if (!canChange(level)) {
            fizzle();
            return;
        }
        boolean storm = getItem().getItem() instanceof WeatherRocketItem rocket && rocket.bringsStorm();
        change(level, storm);
        level.playSound(null, getX(), getY(), getZ(), storm ? SoundEvents.LIGHTNING_BOLT_THUNDER : SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, SoundSource.AMBIENT, 20, 0.8F);
        for (var player : level.players()) {
            level.sendParticles(player, storm ? ParticleTypes.LARGE_SMOKE : ParticleTypes.END_ROD, true, getX(), getY(), getZ(), 300, 1, 1, 1, 0.6);
        }
        discard();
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
