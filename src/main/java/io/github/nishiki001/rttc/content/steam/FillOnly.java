package io.github.nishiki001.rttc.content.steam;

import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/** What pipes see of a machine's own tank: they can fill it, not empty it. */
record FillOnly(IFluidHandler tank) implements IFluidHandler {
    @Override
    public int getTanks() {
        return this.tank.getTanks();
    }

    @Override
    public FluidStack getFluidInTank(int slot) {
        return this.tank.getFluidInTank(slot);
    }

    @Override
    public int getTankCapacity(int slot) {
        return this.tank.getTankCapacity(slot);
    }

    @Override
    public boolean isFluidValid(int slot, FluidStack fluid) {
        return this.tank.isFluidValid(slot, fluid);
    }

    @Override
    public int fill(FluidStack fluid, FluidAction action) {
        return this.tank.fill(fluid, action);
    }

    @Override
    public FluidStack drain(FluidStack fluid, FluidAction action) {
        return FluidStack.EMPTY;
    }

    @Override
    public FluidStack drain(int amount, FluidAction action) {
        return FluidStack.EMPTY;
    }
}
