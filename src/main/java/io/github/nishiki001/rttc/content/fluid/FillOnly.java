package io.github.nishiki001.rttc.content.fluid;

import java.util.function.Supplier;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/** What pipes see of a machine's own tank: they can fill it, not empty it. The supplier is asked every time. */
public record FillOnly(Supplier<IFluidHandler> tank) implements IFluidHandler {
    public FillOnly(IFluidHandler tank) {
        this(() -> tank);
    }

    @Override
    public int getTanks() {
        return this.tank.get().getTanks();
    }

    @Override
    public FluidStack getFluidInTank(int slot) {
        return this.tank.get().getFluidInTank(slot);
    }

    @Override
    public int getTankCapacity(int slot) {
        return this.tank.get().getTankCapacity(slot);
    }

    @Override
    public boolean isFluidValid(int slot, FluidStack fluid) {
        return this.tank.get().isFluidValid(slot, fluid);
    }

    @Override
    public int fill(FluidStack fluid, FluidAction action) {
        return this.tank.get().fill(fluid, action);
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
