package io.github.nishiki001.rttc.content.fluid;

import io.github.nishiki001.rttc.kinetic.Neighbours;
import java.util.function.Predicate;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** The tank of a machine. Whoever fills or empties it, the machine's chunk is saved again. */
public final class SavedTank extends FluidTank {
    private final BlockEntity owner;

    public SavedTank(BlockEntity owner, int capacity, Predicate<FluidStack> fluid) {
        super(capacity, fluid);
        this.owner = owner;
    }

    /** Gives as much as goes in to the tank or pipe on that side. */
    public void push(ServerLevel level, Neighbours<IFluidHandler> tanks, Direction side) {
        IFluidHandler next = isEmpty() ? null : tanks.at(level, side);
        if (next != null) {
            drain(next.fill(getFluid().copy(), FluidAction.EXECUTE), FluidAction.EXECUTE);
        }
    }

    /** Gives as much as goes in to the tanks and pipes on every side. */
    public void push(ServerLevel level, Neighbours<IFluidHandler> tanks) {
        for (Direction side : Direction.values()) {
            push(level, tanks, side);
        }
    }

    @Override
    protected void onContentsChanged() {
        if (this.owner.getLevel() != null) {
            this.owner.getLevel().blockEntityChanged(this.owner.getBlockPos());
        }
    }
}
