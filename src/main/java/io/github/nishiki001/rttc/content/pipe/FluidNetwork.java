package io.github.nishiki001.rttc.content.pipe;

import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.network.BlockNetworks;
import net.minecraft.world.level.chunk.LevelChunk;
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
    /** For so many ticks after something flowed the pipes show it. They show one fluid after the other when several take turns. */
    static final int SHOWN = 100;
    private FluidStack shown = FluidStack.EMPTY;
    private long lastFlow = this.level.getGameTime(), nextLook;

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

    /** Shares it out evenly, among the machines first, then the tanks, then what is behind overflow valves, and returns how much was taken. Nothing goes back to {@code from}, and without storage nothing into tanks. */
    int fill(FluidStack fluid, FluidAction action, BlockPos from, boolean storage) {
        if (this.busy || fluid.isEmpty() || isTooLong() || !isValid()) { // busy: something at an end pushes it on into these pipes
            return 0;
        }
        this.busy = true;
        try {
            List<IFluidHandler> machines = new ArrayList<>(), tanks = new ArrayList<>(), last = new ArrayList<>();
            this.ends.forEach((pos, cache) -> {
                BlockState state = pos.equals(from) ? null : loadedState(pos);
                IFluidHandler end = state == null ? null : cache.getCapability(), tank = end == null ? null : TankAccess.behind(end);
                List<IFluidHandler> kind = this.storage.contains(pos) ? tanks : state != null && FluidValveBlock.isOverflow(state) ? last : machines;
                if (tank != null && !kind.contains(tank)) { // two hatches of a machine, or two ender tanks of a colour: its room counts once
                    kind.add(tank);
                }
            });
            int taken = 0;
            for (List<IFluidHandler> kind : storage ? List.of(machines, tanks, last) : List.of(machines, last)) {
                FluidStack rest = fluid.copyWithAmount(fluid.getAmount() - taken);
                taken += rest.isEmpty() || kind.isEmpty() ? 0 : action.simulate() ? room(kind, rest, storage) : share(kind, rest, storage);
            }
            if (taken > 0 && action.execute()) {
                flowed(fluid);
            }
            return taken;
        } finally {
            this.busy = false;
        }
    }

    private void flowed(FluidStack fluid) {
        this.lastFlow = this.level.getGameTime();
        if (this.lastFlow < this.nextLook || FluidStack.isSameFluidSameComponents(this.shown, fluid)) {
            return;
        }
        this.nextLook = this.lastFlow + SHOWN;
        this.shown = fluid.copyWithAmount(1);
        for (int i = 0; i < this.parts.size(); i++) {
            BlockPos pos = BlockPos.of(this.parts.getLong(i));
            LevelChunk chunk = BlockNetworks.loadedChunk(this.level, pos);
            if (chunk != null && chunk.getBlockEntity(pos, LevelChunk.EntityCreationType.IMMEDIATE) instanceof FluidPipeBlockEntity pipe) { // pipes from before had none
                pipe.show(this.level, this.shown);
                this.level.scheduleTick(pos, pipe.getBlockState().getBlock(), SHOWN); // to look whether it still flows
            }
        }
    }

    /** Whether something flowed a moment ago; a new network can't know, and says yes. If not, the next fluid is shown again. */
    boolean isFlowing() {
        if (this.level.getGameTime() - this.lastFlow <= SHOWN) {
            return true;
        }
        this.shown = FluidStack.EMPTY;
        this.nextLook = 0;
        return false;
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
