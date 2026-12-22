package io.github.nishiki001.rttc.content.steam;

import io.github.nishiki001.rttc.multiblock.HatchedMultiblock;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.multiblock.MultiblockWatch;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;

/** Steam for eight users, with the coal of three small boilers instead of four. When a wall is missing it stands still, but keeps what it has. */
public class LargeBoilerBlockEntity extends BoilerBlockEntity implements HatchedMultiblock {
    public static final int SIZE = 4;
    private static final int COAL = 3;
    private final MultiblockWatch watch = new MultiblockWatch(LargeBoilerBlock.PATTERN);

    public LargeBoilerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.LARGE_BOILER.get(), pos, state, SIZE, COAL);
    }

    @Override
    protected boolean isWhole() {
        return this.watch.whileRunning(this.level, this.worldPosition, getBlockState().getValue(LargeBoilerBlock.FACING)) == MultiblockPattern.Status.FORMED;
    }

    boolean isFormed() {
        return this.watch.now(this.level, this.worldPosition, getBlockState().getValue(LargeBoilerBlock.FACING)) == MultiblockPattern.Status.FORMED;
    }

    @Override
    protected BlockPos outlet() {
        return LargeBoilerBlock.steamHatch(getBlockState(), this.worldPosition).above();
    }

    @Nullable
    @Override
    public IFluidHandler tankBehind(BlockPos hatch) {
        return hatch.equals(LargeBoilerBlock.waterHatch(getBlockState(), this.worldPosition)) ? this.water : null;
    }
}
