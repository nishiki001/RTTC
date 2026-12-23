package io.github.nishiki001.rttc.multiblock;

import net.minecraft.core.BlockPos;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

/** For the controller's block entity of a multiblock with {@link FluidHatchBlock fluid} or {@link ItemHatchBlock item hatches}. */
public interface HatchedMultiblock {
    /** What fluids go into or come out of through the hatch at this place, or null if that isn't one of its hatches. */
    @Nullable
    IFluidHandler tankBehind(BlockPos hatch);

    /** The same for items. */
    @Nullable
    default IItemHandler itemsBehind(BlockPos hatch) {
        return null;
    }
}
