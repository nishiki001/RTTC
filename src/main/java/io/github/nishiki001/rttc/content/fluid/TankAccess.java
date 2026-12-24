package io.github.nishiki001.rttc.content.fluid;

import java.util.function.Supplier;
import javax.annotation.Nullable;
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

    /** Up to that much, and returns how much. What doesn't fit goes back, also if another mod's tank has promised too much. */
    public static int move(@Nullable IFluidHandler from, @Nullable IFluidHandler to, int most, boolean simulate) {
        if (from == null || to == null) {
            return 0;
        }
        FluidStack offered = from.drain(most, FluidAction.SIMULATE);
        int fits = offered.isEmpty() ? 0 : to.fill(offered.copy(), FluidAction.SIMULATE);
        if (fits <= 0 || simulate) {
            return fits;
        }
        FluidStack taken = from.drain(offered.copyWithAmount(fits), FluidAction.EXECUTE);
        int left = taken.getAmount() - to.fill(taken.copy(), FluidAction.EXECUTE);
        if (left > 0) { // somebody promised too much
            from.fill(taken.copyWithAmount(left), FluidAction.EXECUTE);
        }
        return taken.getAmount() - left;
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
