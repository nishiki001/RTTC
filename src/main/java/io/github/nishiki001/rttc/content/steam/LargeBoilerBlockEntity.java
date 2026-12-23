package io.github.nishiki001.rttc.content.steam;

import io.github.nishiki001.rttc.multiblock.HatchedMultiblock;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.multiblock.MultiblockWatch;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;

/** As much steam as several small boilers for less coal, but it has to heat up first. When a wall is missing it stands still, but keeps what it has. */
public class LargeBoilerBlockEntity extends BoilerBlockEntity implements HatchedMultiblock {
    private final MultiblockWatch watch;

    public LargeBoilerBlockEntity(BlockPos pos, BlockState state) {
        this(pos, state, ((LargeBoilerBlock) state.getBlock()).tier);
    }

    private LargeBoilerBlockEntity(BlockPos pos, BlockState state, BoilerTier tier) {
        super(ModBlockEntities.LARGE_BOILER.get(), pos, state, tier.size, tier.coal, tier.warmUp);
        this.watch = new MultiblockWatch(tier.pattern);
    }

    @Override
    protected boolean isWhole() {
        return this.watch.whileRunning(this.level, this.worldPosition, getBlockState().getValue(LargeBoilerBlock.FACING)) == MultiblockPattern.Status.FORMED;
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
