package io.github.nishiki001.rttc.content.dam;

import io.github.nishiki001.rttc.kinetic.LargeRotorBlockEntity;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;

/** Makes the more the larger the lake is and the higher it stands. The water stays where it is. */
public class WaterTurbineBlockEntity extends LargeRotorBlockEntity {
    /** In Nm, with {@link WaterRights#MOST} blocks of water, all of them {@link WaterRights#HIGHEST} above its foot: as much as an alternator takes. */
    public static final int POWER = 16_000;
    private static final int SPEED = 2, LAKE_INTERVAL = 200, ROAR_INTERVAL = 30;

    /** Of water, and the height of all of them added up. */
    private int blocks, height;

    public WaterTurbineBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.WATER_TURBINE.get(), pos, state, SPEED, LAKE_INTERVAL, 1.5F);
    }

    @Override
    protected int look(ServerLevel level) {
        WaterRights.Lake lake = WaterRights.of(level).take(level, this.worldPosition, WaterTurbineBlock.bottom(this.worldPosition),
                WaterTurbineBlock.intakes(getBlockState(), this.worldPosition, size()));
        int power = power(lake.height());
        if (!lake.whole() && power <= supply()) {
            return -1; // what it knew before still holds
        }
        this.blocks = lake.blocks();
        this.height = lake.height();
        return power;
    }

    static int power(int height) {
        return (int) ((long) POWER * height / (WaterRights.MOST * WaterRights.HIGHEST));
    }

    @Override
    protected void shapeChanged(ServerLevel level) {
        if (!isWhole()) {
            WaterRights.of(level).release(this.worldPosition);
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (this.level instanceof ServerLevel level) {
            WaterRights.of(level).release(this.worldPosition);
        }
    }

    @Nullable
    @Override
    public Component problem() {
        return isWhole() && supply() == 0 ? Component.translatable("message.rttc.water_turbine.no_water") : null;
    }

    @Nullable
    @Override
    public Component details() {
        return supply() == 0 ? null : Component.translatable("message.rttc.water_turbine.running", supply(), this.blocks, WaterRights.MOST, average(), WaterRights.HIGHEST);
    }

    private String average() {
        return String.format(Locale.ROOT, "%.1f", this.blocks == 0 ? 0 : (double) this.height / this.blocks);
    }

    /** What the lake is worth, so that one sees what is missing. */
    @Override
    public void panel(Panel panel) {
        super.panel(panel);
        panel.fluid(() -> Fluids.WATER, () -> (double) this.blocks / WaterRights.MOST, () -> Component.translatable("gui.rttc.water_turbine.lake", this.blocks, WaterRights.MOST));
        panel.gauge(Panel.Look.ENERGY, () -> this.blocks == 0 ? 0 : (double) this.height / this.blocks / WaterRights.HIGHEST,
                () -> Component.translatable("gui.rttc.water_turbine.height", average(), WaterRights.HIGHEST));
    }

    /** Spray along the edge of the wheel, and mist where the water comes down. */
    @Override
    protected void turning() {
        RandomSource random = this.level.random;
        Direction away = WaterTurbineBlock.toDam(getBlockState(), size()).getOpposite(), across = away.getClockWise();
        double x = hub().getX() + 0.5, y = hub().getY() + 0.5, z = hub().getZ() + 0.5;
        for (int i = 0; i < 10; i++) {
            double out = 4 + 1.6 * random.nextDouble(), aside = 4 * (random.nextDouble() - 0.5);
            this.level.addAlwaysVisibleParticle(i < 4 ? ParticleTypes.CLOUD : ParticleTypes.SPLASH, x + away.getStepX() * out + across.getStepX() * aside, y - 5.3 + 0.6 * random.nextDouble(),
                    z + away.getStepZ() * out + across.getStepZ() * aside, away.getStepX() * 0.06, 0.03 + 0.05 * random.nextDouble(), away.getStepZ() * 0.06);
        }
        double angle = random.nextDouble() * Math.PI / 2, out = 4.5 * Math.sin(angle), aside = 2.8 * (random.nextDouble() - 0.5);
        this.level.addParticle(ParticleTypes.SPLASH, x + away.getStepX() * out + across.getStepX() * aside, y + 4.6 * Math.cos(angle), z + away.getStepZ() * out + across.getStepZ() * aside,
                away.getStepX() * 0.1, 0.1, away.getStepZ() * 0.1);
        if (Math.floorMod(this.level.getGameTime() + this.worldPosition.hashCode(), ROAR_INTERVAL) == 0) {
            this.level.playLocalSound(x + away.getStepX() * 4, y - 4, z + away.getStepZ() * 4, SoundEvents.WATER_AMBIENT, SoundSource.BLOCKS, 2, 0.6F + 0.15F * random.nextFloat(), false);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("blocks", this.blocks);
        tag.putInt("height", this.height);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.blocks = tag.getInt("blocks");
        this.height = tag.getInt("height");
    }
}
