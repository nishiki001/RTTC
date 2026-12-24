package io.github.nishiki001.rttc.content.fluid;

import java.util.function.Supplier;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/** What the outside may do with a machine's own tank. The supplier is asked every time. */
public record TankAccess(Supplier<IFluidHandler> tank, boolean canFill, boolean canDrain) implements IFluidHandler {
    public static TankAccess fillOnly(IFluidHandler tank) {
        return new TankAccess(() -> tank, true, false);
    }

    public static TankAccess drainOnly(IFluidHandler tank) {
        return new TankAccess(() -> tank, false, true);
    }

    /** What really gets filled: two hatches of a machine lead to the same tank. */
    public static IFluidHandler behind(IFluidHandler tank) {
        IFluidHandler behind = tank;
        while (behind instanceof TankAccess access && access.canFill) {
            behind = access.tank.get();
        }
        return behind;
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
        return this.canFill && this.tank.get().isFluidValid(slot, fluid);
    }

    @Override
    public int fill(FluidStack fluid, FluidAction action) {
        return this.canFill ? this.tank.get().fill(fluid, action) : 0;
    }

    @Override
    public FluidStack drain(FluidStack fluid, FluidAction action) {
        return this.canDrain ? this.tank.get().drain(fluid, action) : FluidStack.EMPTY;
    }

    @Override
    public FluidStack drain(int amount, FluidAction action) {
        return this.canDrain ? this.tank.get().drain(amount, action) : FluidStack.EMPTY;
    }
}
