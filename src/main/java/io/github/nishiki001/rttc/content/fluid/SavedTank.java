package io.github.nishiki001.rttc.content.fluid;

import java.util.function.Predicate;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** The tank of a machine. Whoever fills or empties it, the machine's chunk is saved again. */
public final class SavedTank extends FluidTank {
    private final BlockEntity owner;

    public SavedTank(BlockEntity owner, int capacity, Predicate<FluidStack> fluid) {
        super(capacity, fluid);
        this.owner = owner;
    }

    @Override
    protected void onContentsChanged() {
        if (this.owner.getLevel() != null) {
            this.owner.getLevel().blockEntityChanged(this.owner.getBlockPos());
        }
    }
}
