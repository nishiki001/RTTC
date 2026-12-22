package io.github.nishiki001.rttc.multiblock;

import net.minecraft.core.BlockPos;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;

/** For the controller's block entity of a multiblock with {@link FluidHatchBlock fluid hatches}. */
public interface HatchedMultiblock {
    /** Where fluids go that come in through the hatch at this place, or null if that isn't one of its hatches. */
    @Nullable
    IFluidHandler tankBehind(BlockPos hatch);
}
