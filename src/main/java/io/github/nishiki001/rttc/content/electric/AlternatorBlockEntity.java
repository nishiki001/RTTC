package io.github.nishiki001.rttc.content.electric;

import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.kinetic.FacingMachineBlock;
import io.github.nishiki001.rttc.multiblock.MultiblockWatch;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** Fills the store of its terminal. */
public class AlternatorBlockEntity extends GeneratorBlockEntity {
    /** In Nm, and what that makes in W for each rad/s. */
    public static final int POWER = 16_000, WATTS = 12_000;

    private final MultiblockWatch watch = new MultiblockWatch(AlternatorBlock.PATTERN);

    public AlternatorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ALTERNATOR.get(), pos, state, POWER, WATTS);
    }

    @Nullable
    @Override
    EnergyStore store() {
        PowerTerminalBlockEntity terminal = PowerTerminalBlockEntity.of(this.level, this.watch, this.worldPosition, getBlockState().getValue(FacingMachineBlock.FACING), storePos());
        return terminal == null ? null : terminal.energy;
    }

    @Override
    BlockPos storePos() {
        return this.worldPosition.relative(getBlockState().getValue(FacingMachineBlock.FACING).getOpposite(), AlternatorBlock.TERMINAL);
    }
}
