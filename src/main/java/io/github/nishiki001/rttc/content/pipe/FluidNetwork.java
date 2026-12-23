package io.github.nishiki001.rttc.content.pipe;

import io.github.nishiki001.rttc.content.fluid.TankBlock;
import io.github.nishiki001.rttc.network.BlockNetwork;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/** Connected fluid pipes. They hold nothing: what is pushed in at one end goes straight to the tanks and machines at the others. */
final class FluidNetwork extends BlockNetwork {
    /** By place, so that a tank that touches several pipes counts once. */
    private final Map<BlockPos, BlockCapabilityCache<IFluidHandler, Direction>> ends = new LinkedHashMap<>();
    /** Those that only store: they get what the machines leave. */
    private final Set<BlockPos> storage = new HashSet<>();
    private boolean busy;

    FluidNetwork(FluidNetworks owner, ServerLevel level) {
        super(owner, level);
    }

    @Override
    protected boolean connects(BlockState part, Direction side) {
        return PipeShapeBlock.isConnected(part, side);
    }

    @Override
    protected void foundEnd(BlockPos pos, BlockState part, Direction side) {
        if (part.getBlock() instanceof FluidExtractorPipeBlock) {
            return; // it takes from there
        }
        BlockPos end = pos.relative(side);
        this.ends.computeIfAbsent(end, p -> BlockCapabilityCache.create(Capabilities.FluidHandler.BLOCK, this.level, p, side.getOpposite(),
                this::isCurrent, () -> {}));
        if (loadedState(end).getBlock() instanceof TankBlock) {
            this.storage.add(end);
        }
    }

    /** Shares it out evenly, among the machines first, and returns how much was taken. Nothing goes back to {@code from}, and without storage nothing into tanks. */
    int fill(FluidStack fluid, FluidAction action, BlockPos from, boolean storage) {
        if (this.busy || fluid.isEmpty() || isTooLong() || !isValid()) { // busy: something at an end pushes it on into these pipes
            return 0;
        }
        this.busy = true;
        try {
            List<IFluidHandler> machines = new ArrayList<>(), tanks = new ArrayList<>();
            this.ends.forEach((pos, end) -> {
                IFluidHandler tank = pos.equals(from) || loadedState(pos) == null ? null : end.getCapability();
                List<IFluidHandler> kind = this.storage.contains(pos) ? tanks : machines;
                if (tank != null && !kind.contains(tank)) { // two ender tanks of a colour are the same one, and its room counts once
                    kind.add(tank);
                }
            });
            int taken = action.simulate() ? room(machines, fluid) : share(machines, fluid);
            FluidStack rest = fluid.copyWithAmount(fluid.getAmount() - taken);
            return taken + (rest.isEmpty() || !storage ? 0 : action.simulate() ? room(tanks, rest) : share(tanks, rest));
        } finally {
            this.busy = false;
        }
    }

    private static int room(List<IFluidHandler> tanks, FluidStack fluid) {
        int room = 0;
        for (IFluidHandler tank : tanks) {
            room += tank.fill(fluid.copy(), FluidAction.SIMULATE);
            if (room >= fluid.getAmount()) {
                return fluid.getAmount();
            }
        }
        return room;
    }

    private static int share(List<IFluidHandler> tanks, FluidStack fluid) {
        int left = fluid.getAmount();
        for (int i = 0; i < tanks.size() && left > 0; i++) {
            int waiting = tanks.size() - i;
            left -= tanks.get(i).fill(fluid.copyWithAmount((left + waiting - 1) / waiting), FluidAction.EXECUTE);
        }
        for (int i = 0; i < tanks.size() && left > 0; i++) { // what the last ones had no room for
            left -= tanks.get(i).fill(fluid.copyWithAmount(left), FluidAction.EXECUTE);
        }
        return fluid.getAmount() - left;
    }
}
