package io.github.nishiki001.rttc.content.electric;

import io.github.nishiki001.rttc.electric.ElectricBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.electric.Outlets;
import io.github.nishiki001.rttc.electric.StorePort;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.multiblock.MultiblockWatch;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class PowerTerminalBlockEntity extends ElectricBlockEntity {
    /** What it can give: as much as a steam turbine makes. */
    public static final int WATTS = 96_000;

    public final StorePort port = new StorePort(this, ElectricPort.Role.SOURCE, Voltage.HIGH, this.energy, true);
    private final Outlets outlets = new Outlets(this);

    public PowerTerminalBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.POWER_TERMINAL.get(), pos, state, new EnergyStore(WATTS * 2, WATTS / 20.0));
    }

    /** The one at this place, which belongs to the multiblock that is watched; null while that isn't whole. */
    @Nullable
    public static PowerTerminalBlockEntity of(Level level, MultiblockWatch watch, BlockPos controller, Direction facing, BlockPos pos) {
        return watch.whileRunning(level, controller, facing) == MultiblockPattern.Status.FORMED && level.isLoaded(pos)
                && level.getBlockEntity(pos) instanceof PowerTerminalBlockEntity terminal ? terminal : null;
    }

    @Override
    public void serverTick() {
        this.outlets.run();
    }
}
