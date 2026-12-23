package io.github.nishiki001.rttc.content.fluid;

import java.util.List;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/** A machine's tanks as one, for pipes. What may be done with each of them is up to its {@link TankAccess}. */
public record SeveralTanks(List<IFluidHandler> tanks) implements IFluidHandler {
    public static SeveralTanks of(IFluidHandler... tanks) {
        return new SeveralTanks(List.of(tanks));
    }

    @Override
    public int getTanks() {
        return this.tanks.size();
    }

    @Override
    public FluidStack getFluidInTank(int slot) {
        return this.tanks.get(slot).getFluidInTank(0);
    }

    @Override
    public int getTankCapacity(int slot) {
        return this.tanks.get(slot).getTankCapacity(0);
    }

    @Override
    public boolean isFluidValid(int slot, FluidStack fluid) {
        return this.tanks.get(slot).isFluidValid(0, fluid);
    }

    /** Into the first one that takes any. */
    @Override
    public int fill(FluidStack fluid, FluidAction action) {
        for (IFluidHandler tank : this.tanks) {
            int filled = tank.fill(fluid, action);
            if (filled > 0) {
                return filled;
            }
        }
        return 0;
    }

    @Override
    public FluidStack drain(FluidStack fluid, FluidAction action) {
        for (IFluidHandler tank : this.tanks) {
            FluidStack drained = tank.drain(fluid, action);
            if (!drained.isEmpty()) {
                return drained;
            }
        }
        return FluidStack.EMPTY;
    }

    @Override
    public FluidStack drain(int amount, FluidAction action) {
        for (IFluidHandler tank : this.tanks) {
            FluidStack drained = tank.drain(amount, action);
            if (!drained.isEmpty()) {
                return drained;
            }
        }
        return FluidStack.EMPTY;
    }
}
