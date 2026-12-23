package io.github.nishiki001.rttc.content.electric;

import io.github.nishiki001.rttc.content.moon.Moon;
import io.github.nishiki001.rttc.electric.ElectricBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.electric.Outlets;
import io.github.nishiki001.rttc.electric.StorePort;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.machine.Described;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;

public class SolarPanelBlockEntity extends ElectricBlockEntity implements Described {
    /** At noon, and under a full moon; without clouds. */
    public static final int WATTS = 200, MOON_WATTS = 400;
    private static final int INTERVAL = 40;
    private static final double RAIN = 0.3, NEW_MOON = 0.4;

    public final StorePort port = new StorePort(this, ElectricPort.Role.SOURCE, Voltage.LOW, this.energy, true);
    private final Outlets outlets = new Outlets(this);
    private double watts;
    private long lookAt;

    public SolarPanelBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SOLAR_PANEL.get(), pos, state, new EnergyStore(MOON_WATTS, MOON_WATTS / 20.0));
    }

    @Override
    public void serverTick() {
        long now = this.level.getGameTime();
        if (now >= this.lookAt) {
            this.lookAt = now + INTERVAL;
            boolean moon = getBlockState().getBlock() instanceof SolarPanelBlock panel && panel.moon;
            this.watts = moon ? moonlight(this.level, this.worldPosition) * MOON_WATTS : light(this.level, this.worldPosition) * WATTS;
        }
        if (this.watts > 0 && this.energy.energy() < this.energy.capacity) {
            this.energy.add(this.watts / 20);
        }
        if (this.energy.energy() > 0) {
            this.outlets.run();
        }
    }

    /** From 0 at night to 1 at noon. It must see the sky. */
    public static double light(Level level, BlockPos pos) {
        return sky(level, pos, 1);
    }

    /** From 0 by day to 1 at midnight under a full moon; less with each night until the new moon. */
    public static double moonlight(Level level, BlockPos pos) {
        return sky(level, pos, -1) * Mth.lerp(level.getMoonBrightness(), NEW_MOON, 1);
    }

    /** up: 1 for the sun, -1 for the moon, which is on the other side. */
    private static double sky(Level level, BlockPos pos, int up) {
        if (!level.dimensionType().hasSkyLight() || level.getBrightness(LightLayer.SKY, pos) < level.getMaxLightLevel()) {
            return 0;
        }
        double height = Mth.clamp(2 * up * Mth.cos(level.getSunAngle(1)), 0, 1); // full power for most of the time
        return Moon.isMoon(level) ? height : height * Mth.lerp(level.getRainLevel(1), 1, RAIN); // no clouds up there
    }

    @Override
    public Component describe() {
        return Component.translatable(this.watts > 0 ? "message.rttc.solar_panel.running" : "message.rttc.solar_panel.dark", Math.round(this.watts));
    }
}
