package io.github.nishiki001.rttc.network;

import it.unimi.dsi.fastutil.longs.Long2IntMap;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jetbrains.annotations.Nullable;

/** Blocks that are connected with each other, see {@link BlockNetworks}. Remembers places, not what is there. */
public abstract class BlockNetwork {
    public static final int MAX_PARTS = 512;
    /** For {@link #links()}: more than any network has that isn't a solid block. */
    static final int MAX_LINKS = 4 * MAX_PARTS;
    private static final int EDGE_CHECK_INTERVAL = 40;

    private final BlockNetworks<?> owner;
    protected final ServerLevel level;
    protected final LongArrayList parts = new LongArrayList();
    /** Chunks it is in, and those at its edge that weren't loaded. */
    final LongSet chunks = new LongOpenHashSet();
    private final LongSet unloadedChunks = new LongOpenHashSet();
    private boolean tooLong;
    boolean valid = true;
    private long nextEdgeCheck;

    protected BlockNetwork(BlockNetworks<?> owner, ServerLevel level) {
        this.owner = owner;
        this.level = level;
    }

    /** Parts, or it is too long. */
    protected int most() {
        return MAX_PARTS;
    }

    protected abstract boolean connects(BlockState part, Direction side);

    /** Other parts that this one is connected with although they don't touch, such as at the other end of a wire. They may not be loaded. */
    protected List<BlockPos> farParts(BlockPos pos, BlockState part) {
        return List.of();
    }

    /** Called for every part when the network is found. */
    protected void found(BlockPos pos, BlockState part) {}

    /** Called for every side of a part that connects, but not to another part. */
    protected void foundEnd(BlockPos pos, BlockState part, Direction side) {}

    void find(BlockPos start) {
        LongSet seen = new LongOpenHashSet();
        seen.add(start.asLong());
        this.parts.add(start.asLong());
        for (int i = 0; i < this.parts.size(); i++) {
            BlockPos pos = BlockPos.of(this.parts.getLong(i));
            BlockState state = loadedState(pos);
            this.chunks.add(ChunkPos.asLong(pos));
            found(pos, state);
            for (Direction side : Direction.values()) {
                if (!connects(state, side)) {
                    continue;
                }
                BlockPos next = pos.relative(side);
                if (seen.contains(next.asLong())) {
                    continue;
                }
                BlockState nextState = loadedState(next);
                if (nextState == null) {
                    this.unloadedChunks.add(ChunkPos.asLong(next));
                } else if (!this.owner.isPart(nextState)) {
                    foundEnd(pos, state, side);
                } else if (connects(nextState, side.getOpposite())) {
                    add(next, seen);
                }
            }
            for (BlockPos next : farParts(pos, state)) {
                BlockState nextState = loadedState(next);
                if (nextState == null) {
                    this.unloadedChunks.add(ChunkPos.asLong(next));
                } else if (this.owner.isPart(nextState) && !seen.contains(next.asLong())) {
                    add(next, seen);
                }
            }
        }
        this.chunks.addAll(this.unloadedChunks);
    }

    private void add(BlockPos part, LongSet seen) {
        if (this.parts.size() == most()) {
            this.tooLong = true;
        } else {
            seen.add(part.asLong());
            this.parts.add(part.asLong());
        }
    }

    @Nullable
    protected final BlockState loadedState(BlockPos pos) {
        LevelChunk chunk = BlockNetworks.loadedChunk(this.level, pos);
        return chunk == null ? null : chunk.getBlockState(pos);
    }

    /** Whether it can still be used. Looks now and then if more of it has loaded, and is forgotten then. */
    protected final boolean isValid() {
        long now = this.level.getGameTime();
        if (this.valid && !this.unloadedChunks.isEmpty() && now >= this.nextEdgeCheck) {
            this.nextEdgeCheck = now + EDGE_CHECK_INTERVAL;
            if (this.unloadedChunks.longStream().anyMatch(c -> this.level.getChunkSource().getChunkNow(ChunkPos.getX(c), ChunkPos.getZ(c)) != null)) {
                drop();
            }
        }
        return this.valid;
    }

    protected final boolean isCurrent() {
        return this.valid;
    }

    protected final void drop() {
        this.owner.drop(this);
    }

    public final boolean isTooLong() {
        return this.tooLong;
    }

    /** Whether none of it may lie in chunks that aren't loaded. */
    public final boolean isComplete() {
        return this.unloadedChunks.isEmpty();
    }

    /** Where its parts are. */
    final List<BlockPos> places() {
        return this.parts.longStream().mapToObj(BlockPos::of).toList();
    }

    /** Which of {@link #places()} are connected: two numbers for each link, also over a wire. Looks at all of it. */
    final List<Integer> links() {
        Long2IntMap numbers = new Long2IntOpenHashMap();
        numbers.defaultReturnValue(-1);
        for (int i = 0; i < this.parts.size(); i++) {
            numbers.put(this.parts.getLong(i), i);
        }
        List<Integer> links = new ArrayList<>();
        for (int i = 0; i < this.parts.size(); i++) {
            BlockPos pos = BlockPos.of(this.parts.getLong(i));
            BlockState part = loadedState(pos);
            if (part == null) {
                continue;
            }
            for (Direction side : Direction.values()) {
                BlockPos next = pos.relative(side);
                int other = numbers.get(next.asLong());
                if (other > i && connects(part, side) && loadedState(next) instanceof BlockState there && connects(there, side.getOpposite())) {
                    link(links, i, other);
                }
            }
            for (BlockPos far : farParts(pos, part)) {
                if (numbers.get(far.asLong()) > i) {
                    link(links, i, numbers.get(far.asLong()));
                }
            }
        }
        return links;
    }

    private static void link(List<Integer> links, int from, int to) {
        if (links.size() < 2 * MAX_LINKS) {
            links.add(from);
            links.add(to);
        }
    }

    /** Where it connects to something with a block entity that isn't a part, at most as many as it may have parts. Looks at all of it. */
    final List<BlockPos> machines() {
        Set<BlockPos> found = new LinkedHashSet<>();
        for (BlockPos pos : places()) {
            BlockState part = loadedState(pos);
            for (Direction side : Direction.values()) {
                if (part != null && connects(part, side)) {
                    BlockPos next = pos.relative(side);
                    BlockState there = loadedState(next);
                    if (there != null && there.hasBlockEntity() && !this.owner.isPart(there) && found.size() < MAX_PARTS) {
                        found.add(next);
                    }
                }
            }
        }
        return List.copyOf(found);
    }

    /** More for the line tester, or null. */
    @Nullable
    protected Component detail() {
        return null;
    }

    public final int size() {
        return this.parts.size();
    }
}
