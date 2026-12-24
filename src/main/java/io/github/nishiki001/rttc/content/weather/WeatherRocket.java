package io.github.nishiki001.rttc.content.weather;

import io.github.nishiki001.rttc.registry.ModEntities;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Bursts, and the weather changes. */
public class WeatherRocket extends SkyRocket {
    /** How long the new weather lasts; both within what vanilla itself rolls. */
    private static final int CLEAR = 24_000, STORM = 12_000;

    public WeatherRocket(EntityType<? extends WeatherRocket> type, Level level) {
        super(type, level);
    }

    WeatherRocket(Level level, Vec3 at, ItemStack item) {
        super(ModEntities.WEATHER_ROCKET.get(), level, at, item);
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
    protected boolean arrive(ServerLevel level) {
        if (!canChange(level)) {
            return false;
        }
        boolean storm = getItem().getItem() instanceof WeatherRocketItem rocket && rocket.bringsStorm();
        change(level, storm);
        level.playSound(null, getX(), getY(), getZ(), storm ? SoundEvents.LIGHTNING_BOLT_THUNDER : SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, SoundSource.AMBIENT, 20, 0.8F);
        for (var player : level.players()) {
            level.sendParticles(player, storm ? ParticleTypes.LARGE_SMOKE : ParticleTypes.END_ROD, true, getX(), getY(), getZ(), 300, 1, 1, 1, 0.6);
        }
        return true;
    }
}
