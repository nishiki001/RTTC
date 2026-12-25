package io.github.nishiki001.rttc.content.weather;

import io.github.nishiki001.rttc.content.moon.Planet;
import io.github.nishiki001.rttc.content.gauge.Reading;
import io.github.nishiki001.rttc.content.moon.DustStorm;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.machine.Panelled;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ServerLevelData;

/** Vanilla knows in advance when the weather will change. So does this, and it knows the dust storms of Mars. */
public class WeatherStationBlockEntity extends BlockEntity implements Panelled, Described, Reading.Source {
    private static final int INTERVAL = 40, MINUTE = 1200;

    enum Weather {
        CLEAR(0, "SUN"), RAIN(7, "RAIN"), THUNDER(15, "STORM"),
        /** On Mars: when it will begin, and while it blows. */
        DUST_SOON(7, "DUST IN"), DUST(15, "DUST");

        final int signal;
        final String sign;

        Weather(int signal, String sign) {
            this.signal = signal;
            this.sign = sign;
        }
    }

    public WeatherStationBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.WEATHER_STATION.get(), pos, state);
    }

    void serverTick() {
        if (Math.floorMod(this.level.getGameTime() + this.worldPosition.hashCode(), INTERVAL) == 0) {
            look();
        }
    }

    void look() {
        int signal = weather().signal;
        if (getBlockState().getValue(WeatherStationBlock.POWER) != signal) {
            this.level.setBlockAndUpdate(this.worldPosition, getBlockState().setValue(WeatherStationBlock.POWER, signal));
        }
    }

    /** The levels of a world share one weather, but it only comes down in some. */
    private boolean hasWeather() {
        return this.level.dimensionType().hasSkyLight() && !this.level.dimensionType().hasCeiling() && Planet.of(this.level) == null;
    }

    private Weather weather() {
        if (Planet.of(this.level) == Planet.MARS) {
            return DustStorm.now(this.level) > 0 ? Weather.DUST : DustStorm.untilChange(this.level) <= DustStorm.WARNING ? Weather.DUST_SOON : Weather.CLEAR;
        }
        if (!hasWeather() || !this.level.getLevelData().isRaining()) {
            return Weather.CLEAR;
        }
        return this.level.getLevelData().isThundering() ? Weather.THUNDER : Weather.RAIN;
    }

    /** Minutes until it changes, or -1 if it never does. For clear weather it may take longer. */
    private int minutes(Weather weather) {
        if (Planet.of(this.level) == Planet.MARS) {
            return Mth.positiveCeilDiv((int) DustStorm.untilChange(this.level), MINUTE);
        }
        if (!hasWeather() || !(this.level.getLevelData() instanceof ServerLevelData data) || !this.level.getGameRules().getBoolean(GameRules.RULE_WEATHER_CYCLE)) {
            return -1;
        }
        int ticks = weather != Weather.CLEAR ? Math.min(data.getRainTime(), data.getThunderTime()) : data.getClearWeatherTime() > 0 ? data.getClearWeatherTime() : data.getRainTime();
        return Mth.positiveCeilDiv(ticks, MINUTE);
    }

    @Override
    public Component describe() {
        Weather weather = weather();
        int minutes = minutes(weather);
        return Component.translatable("message.rttc.weather_station." + weather.name().toLowerCase(Locale.ROOT) + (minutes < 0 ? ".forever" : ""), minutes);
    }

    @Override
    public Reading reading() {
        Weather weather = weather();
        int minutes = minutes(weather);
        return new Reading(weather.signal / 15.0, weather.sign + (minutes < 0 ? "" : " " + minutes + "m"), describe());
    }

    @Override
    public void panel(Panel panel) {
        panel.gauge(Panel.Look.ENERGY, () -> reading().part(), this::describe);
    }
}
