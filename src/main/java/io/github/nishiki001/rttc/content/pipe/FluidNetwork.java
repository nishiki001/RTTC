package io.github.nishiki001.rttc.content.pipe;

import io.github.nishiki001.rttc.network.BlockNetwork;
import io.github.nishiki001.rttc.network.BlockNetworks;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.PriorityQueue;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * Connected fluid pipes. They hold nothing: what is pushed in at one end goes to the tanks and machines at the others. When something begins to flow it has to get there first, see {@link FluidFront}, and
 * until then nothing is taken.
 */
final class FluidNetwork extends BlockNetwork {
    /** The pipes that touch it, and the way in. By place, so that a tank that touches several pipes counts once. */
    private record End(BlockCapabilityCache<IFluidHandler, Direction> tank, LongList pipes) {}

    private final Map<BlockPos, End> ends = new LinkedHashMap<>();
    private final LongSet pipes = new LongOpenHashSet();
    private final FluidFlow flow = new FluidFlow();
    private final FluidFront front = new FluidFront();
    private boolean busy;
    /** What the pipes show. When several liquids take turns, each is seen for a while. */
    private FluidStack shown = FluidStack.EMPTY;
    private long nextLook;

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
        this.pipes.add(pos.asLong());
        if (((FluidPipeBlock) part.getBlock()).material instanceof FluidPipeMaterial material) {
            this.flow.limit(material.flow);
        }
    }

    @Override
    protected void foundEnd(BlockPos pos, BlockState part, Direction side) {
        BlockPos end = pos.relative(side);
        Block there = loadedState(end).getBlock();
        if (part.getBlock() instanceof FluidExtractorPipeBlock && !(there instanceof SortingFluidPipeBlock || there instanceof FluidValveBlock)
                && (side == part.getValue(FluidExtractorPipeBlock.SOURCE) || leadsToPipe(pos, part))) {
            return; // it takes from there, or has a pipe to lead on
        }
        this.ends.computeIfAbsent(end, p -> new End(BlockCapabilityCache.create(Capabilities.FluidHandler.BLOCK, this.level, p, side.getOpposite(), this::isCurrent, () -> {}), new LongArrayList()))
                .pipes.add(pos.asLong());
    }

    private boolean leadsToPipe(BlockPos pos, BlockState part) {
        for (Direction side : Direction.values()) {
            BlockState next = connects(part, side) ? loadedState(pos.relative(side)) : null;
            if (next != null && next.getBlock() instanceof PipeShapeBlock) {
                return true;
            }
        }
        return false;
    }

    /**
     * Shares it out evenly, among the machines first, then the tanks, then what is behind overflow valves, and returns how much was taken. It comes in at the pipe {@code entry}. Nothing goes back to
     * {@code from}, and without storage nothing into tanks. Whoever only asks makes the line run full as well: nobody pushes before there is room.
     */
    int fill(FluidStack fluid, FluidAction action, BlockPos entry, BlockPos from, boolean storage) {
        if (this.busy || fluid.isEmpty() || isTooLong() || !isValid()) { // busy: something at an end pushes it on into these pipes
            return 0;
        }
        this.busy = true;
        try {
            long now = this.level.getGameTime();
            push(fluid, entry, now);
            int most = Math.min(fluid.getAmount(), this.flow.left(now));
            if (most <= 0) {
                return 0;
            }
            FluidShares shares = new FluidShares();
            this.ends.forEach((pos, end) -> {
                BlockState state = pos.equals(from) || !isAt(end, now) ? null : loadedState(pos);
                IFluidHandler tank = state == null ? null : end.tank.getCapability();
                if (tank != null) {
                    shares.add(state, tank);
                }
            });
            int taken = shares.fill(fluid.copyWithAmount(most), action, storage);
            if (taken > 0 && action.execute()) {
                this.flow.use(taken);
                show(fluid, now);
            }
            return taken;
        } finally {
            this.busy = false;
        }
    }

    private boolean isAt(End end, long now) {
        for (int i = 0; i < end.pipes.size(); i++) {
            if (this.front.isAt(end.pipes.getLong(i), now)) {
                return true;
            }
        }
        return false;
    }

    /** Whether something is on its way that isn't everywhere yet. */
    boolean isFilling() {
        long now = this.level.getGameTime();
        return this.front.isPushed(now) && this.ends.values().stream().anyMatch(end -> !isAt(end, now));
    }

    private void push(FluidStack fluid, BlockPos entry, long now) {
        if (!this.front.isPushed(now)) {
            this.shown = fluid.copyWithAmount(1);
            this.nextLook = now + FluidFront.DRY;
        }
        this.front.push(now);
        if (this.front.isAt(entry.asLong(), now)) {
            return;
        }
        // from here to everywhere, once
        PriorityQueue<BlockPos> next = new PriorityQueue<>(Comparator.comparingLong(pos -> this.front.time(pos.asLong())));
        this.front.arrives(entry.asLong(), now);
        next.add(entry);
        while (!next.isEmpty()) {
            BlockPos pos = next.poll();
            BlockState state = loadedState(pos);
            if (state == null) {
                continue;
            }
            long time = this.front.time(pos.asLong());
            this.level.scheduleTick(pos, state.getBlock(), (int) (time - now));
            for (Direction side : Direction.values()) {
                BlockPos beside = pos.relative(side);
                if (connects(state, side) && this.pipes.contains(beside.asLong()) && this.front.arrives(beside.asLong(), time + ticks(beside))) {
                    next.add(beside);
                }
            }
        }
    }

    /** None if it is still wet, because the line was only changed somewhere. */
    private int ticks(BlockPos pos) {
        LevelChunk chunk = BlockNetworks.loadedChunk(this.level, pos);
        return chunk == null || chunk.getBlockEntity(pos) instanceof FluidPipeBlockEntity pipe && !pipe.shown().isEmpty() ? 0
                : chunk.getBlockState(pos).getBlock() instanceof FluidPipeBlock block && block.material != null ? block.material.ticks : FluidPipeMaterial.GOLD.ticks;
    }

    private void show(FluidStack fluid, long now) {
        if (now < this.nextLook || FluidStack.isSameFluidSameComponents(this.shown, fluid)) {
            return;
        }
        this.nextLook = now + FluidFront.DRY;
        this.shown = fluid.copyWithAmount(1);
        for (int i = 0; i < this.parts.size(); i++) {
            look(BlockPos.of(this.parts.getLong(i)));
        }
    }

    /** What a pipe shows now, and when it has to look again. */
    void look(BlockPos pos) {
        LevelChunk chunk = BlockNetworks.loadedChunk(this.level, pos);
        if (chunk == null || !(chunk.getBlockEntity(pos, LevelChunk.EntityCreationType.IMMEDIATE) instanceof FluidPipeBlockEntity pipe)) {
            return;
        }
        long now = this.level.getGameTime(), time = this.front.isPushed(now) ? this.front.time(pos.asLong()) : Long.MAX_VALUE;
        pipe.show(this.level, time <= now ? this.shown : FluidStack.EMPTY);
        if (time != Long.MAX_VALUE) {
            this.level.scheduleTick(pos, pipe.getBlockState().getBlock(), time > now ? (int) (time - now) : FluidFront.DRY);
        }
    }

    @Override
    protected Component detail() {
        return FluidPipeBlock.carries(this.flow.perTick());
    }
}
