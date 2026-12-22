package io.github.nishiki001.rttc.content.steam;

import io.github.nishiki001.rttc.kinetic.FacingMachineBlock;
import io.github.nishiki001.rttc.multiblock.HatchedMultiblock;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.multiblock.MultiblockWatch;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;

/** As strong as eight steam engines, on the steam of a whole large boiler. With less to do it uses less. */
public class BeamEngineBlockEntity extends SteamEngineBlockEntity implements HatchedMultiblock {
    public static final int SIZE = 8;
    private final MultiblockWatch watch = new MultiblockWatch(BeamEngineBlock.PATTERN);

    public BeamEngineBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BEAM_ENGINE.get(), pos, state, SIZE, 9);
    }

    @Override
    protected boolean isWhole() {
        return this.watch.whileRunning(this.level, this.worldPosition, getBlockState().getValue(FacingMachineBlock.FACING)) == MultiblockPattern.Status.FORMED;
    }

    @Override
    protected BlockPos inlet() {
        return this.worldPosition.relative(getBlockState().getValue(FacingMachineBlock.FACING).getOpposite(), 2);
    }

    @Nullable
    @Override
    public IFluidHandler tankBehind(BlockPos hatch) {
        return hatch.equals(inlet()) ? steam() : null;
    }
}
