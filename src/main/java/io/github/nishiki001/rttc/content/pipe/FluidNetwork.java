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
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;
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
    private final FluidFlow flow = new FluidFlow();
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

    /** The weakest pipe decides. One that takes things out is as good as the line it is on. */
    @Override
    protected void found(BlockPos pos, BlockState part) {
        if (((FluidPipeBlock) part.getBlock()).material instanceof FluidPipeMaterial material) {
            this.flow.limit(material.flow);
        }
    }

    @Override
    protected void foundEnd(BlockPos pos, BlockState part, Direction side) {
        BlockPos end = pos.relative(side);
        Block there = loadedState(end).getBlock();
        if (part.getBlock() instanceof FluidExtractorPipeBlock && !(there instanceof SortingFluidPipeBlock || there instanceof FluidValveBlock)) {
            return; // it takes from there
        }
        this.ends.computeIfAbsent(end, p -> BlockCapabilityCache.create(Capabilities.FluidHandler.BLOCK, this.level, p, side.getOpposite(),
                this::isCurrent, () -> {}));
    }

    /** Shares it out evenly, among the machines first, then the tanks, then what is behind overflow valves, and returns how much was taken. Nothing goes back to {@code from}, and without storage nothing into tanks. */
    int fill(FluidStack fluid, FluidAction action, BlockPos from, boolean storage) {
        if (this.busy || fluid.isEmpty() || isTooLong() || !isValid()) { // busy: something at an end pushes it on into these pipes
            return 0;
        }
        this.busy = true;
        try {
            int most = Math.min(fluid.getAmount(), this.flow.left(this.level.getGameTime()));
            if (most <= 0) {
                return 0;
            }
            FluidShares shares = new FluidShares();
            this.ends.forEach((pos, cache) -> {
                BlockState state = pos.equals(from) ? null : loadedState(pos);
                IFluidHandler end = state == null ? null : cache.getCapability();
                if (end != null) {
                    shares.add(state, end);
                }
            });
            int taken = shares.fill(fluid.copyWithAmount(most), action, storage);
            if (taken > 0 && action.execute()) {
                this.flow.use(taken);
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

    @Override
    protected Component detail() {
        return FluidPipeBlock.carries(this.flow.perTick());
    }
}
