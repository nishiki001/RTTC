package io.github.nishiki001.rttc.content.pipe;

import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.content.fluid.TankBlock;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;

/** Whoever could get some of a fluid. It is shared out evenly, among the machines first, then the tanks, then what is behind overflow valves. */
final class FluidShares {
    private final List<IFluidHandler> machines = new ArrayList<>(), tanks = new ArrayList<>(), last = new ArrayList<>();

    /** state is the block that the handler belongs to. */
    void add(BlockState state, IFluidHandler end) {
        IFluidHandler tank = TankAccess.behind(end);
        List<IFluidHandler> kind = state.getBlock() instanceof TankBlock ? this.tanks : FluidValveBlock.isOverflow(state) ? this.last : this.machines;
        if (!kind.contains(tank)) { // two hatches of a machine, or two ender tanks of a colour: its room counts once
            kind.add(tank);
        }
    }

    /** Returns how much was taken. Without storage nothing goes into tanks. */
    int fill(FluidStack fluid, FluidAction action, boolean storage) {
        int taken = 0;
        for (List<IFluidHandler> kind : storage ? List.of(this.machines, this.tanks, this.last) : List.of(this.machines, this.last)) {
            FluidStack rest = fluid.copyWithAmount(fluid.getAmount() - taken);
            taken += rest.isEmpty() || kind.isEmpty() ? 0 : action.simulate() ? room(kind, rest, storage) : share(kind, rest, storage);
        }
        return taken;
    }

    private static int room(List<IFluidHandler> tanks, FluidStack fluid, boolean storage) {
        int room = 0;
        for (IFluidHandler tank : tanks) {
            room += fill(tank, fluid.copy(), FluidAction.SIMULATE, storage);
            if (room >= fluid.getAmount()) {
                return fluid.getAmount();
            }
        }
        return room;
    }

    /** A valve leads on to others, and there it matters as well. */
    private static int fill(IFluidHandler tank, FluidStack fluid, FluidAction action, boolean storage) {
        return tank instanceof FluidPassage passage ? passage.fill(fluid, action, storage) : tank.fill(fluid, action);
    }

    private static int share(List<IFluidHandler> tanks, FluidStack fluid, boolean storage) {
        int left = fluid.getAmount();
        for (int i = 0; i < tanks.size() && left > 0; i++) {
            int waiting = tanks.size() - i;
            left -= fill(tanks.get(i), fluid.copyWithAmount((left + waiting - 1) / waiting), FluidAction.EXECUTE, storage);
        }
        for (int i = 0; i < tanks.size() && left > 0; i++) { // what the last ones had no room for
            left -= fill(tanks.get(i), fluid.copyWithAmount(left), FluidAction.EXECUTE, storage);
        }
        return fluid.getAmount() - left;
    }
}
