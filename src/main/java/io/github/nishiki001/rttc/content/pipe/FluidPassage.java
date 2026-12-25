package io.github.nishiki001.rttc.content.pipe;

import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/** Hands on at once what is pushed into it, and holds nothing. So nothing can be taken out of it either. */
public interface FluidPassage extends IFluidHandler {
    /** Without storage, tanks get nothing. */
    int fill(FluidStack resource, FluidAction action, boolean storage);

    @Override
    default int fill(FluidStack resource, FluidAction action) {
        return fill(resource, action, true);
    }

    @Override
    default FluidStack drain(FluidStack resource, FluidAction action) {
        return FluidStack.EMPTY;
    }

    @Override
    default FluidStack drain(int maxDrain, FluidAction action) {
        return FluidStack.EMPTY;
    }

    @Override
    default int getTanks() {
        return 1;
    }

    @Override
    default FluidStack getFluidInTank(int tank) {
        return FluidStack.EMPTY;
    }

    @Override
    default int getTankCapacity(int tank) {
        return Integer.MAX_VALUE;
    }

    @Override
    default boolean isFluidValid(int tank, FluidStack stack) {
        return true;
    }
}
