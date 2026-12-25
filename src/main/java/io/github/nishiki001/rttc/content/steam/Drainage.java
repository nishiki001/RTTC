package io.github.nishiki001.rttc.content.steam;

import io.github.nishiki001.rttc.kinetic.Digging;
import io.github.nishiki001.rttc.kinetic.KineticNetworks;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jetbrains.annotations.Nullable;

/** Water that is closed in, and how it is taken away: from the top down, and without a word to the blocks around, or it would flow back in at once. */
final class Drainage {
    /** So many places where it may not take anything it tries in one go. */
    private static final int MOST_REFUSED = 16;
    private static final int QUIET = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

    enum Found { NOTHING, WATER, OPEN }

    private final int reach, most;
    /** The next one last. */
    private final LongArrayList wet = new LongArrayList();
    /** Where it has been, to see whether water came back. */
    private final LongArrayList dry = new LongArrayList();
    /** The last one of the list, from where it goes on after a reload. */
    @Nullable
    private BlockPos deepest;

    /** How far to the sides it may go on, and how many blocks it may be. */
    Drainage(int reach, int most) {
        this.reach = reach;
        this.most = most;
    }

    int left() {
        return this.wet.size();
    }

    @Nullable
    BlockPos deepest() {
        return this.deepest;
    }

    void restart(@Nullable BlockPos deepest) {
        this.wet.clear();
        this.dry.clear();
        this.deepest = deepest;
    }

    /** Looks for more if it is through with its list. The end of the hose may be null. */
    Found look(ServerLevel level, @Nullable BlockPos end) {
        if (!this.wet.isEmpty()) {
            return Found.WATER;
        }
        BlockPos start = isWet(level, end) ? end : isWet(level, this.deepest) ? this.deepest : cameBack(level);
        this.dry.clear();
        this.deepest = null;
        return start == null ? Found.NOTHING : list(level, start);
    }

    private static boolean isWet(ServerLevel level, @Nullable BlockPos pos) {
        LevelChunk chunk = pos == null ? null : KineticNetworks.loadedChunk(level, pos);
        return chunk != null && isRemovable(chunk.getBlockState(pos));
    }

    @Nullable
    private BlockPos cameBack(ServerLevel level) {
        for (int i = 0; i < this.dry.size(); i++) {
            BlockPos pos = BlockPos.of(this.dry.getLong(i));
            if (isWet(level, pos)) {
                return pos;
            }
        }
        return null;
    }

    private static boolean isWater(BlockState state) {
        return state.getFluidState().is(FluidTags.WATER);
    }

    /** Water, water plants, and what can stand in water. */
    private static boolean isRemovable(BlockState state) {
        return isWater(state) && (state.hasProperty(BlockStateProperties.WATERLOGGED) || state.getBlock() instanceof BucketPickup || state.getBlock() instanceof LiquidBlockContainer);
    }

    private Found list(ServerLevel level, BlockPos start) {
        LongSet seen = new LongOpenHashSet();
        LongArrayFIFOQueue queue = new LongArrayFIFOQueue();
        seen.add(start.asLong());
        queue.enqueue(start.asLong());
        while (!queue.isEmpty()) {
            BlockPos pos = BlockPos.of(queue.dequeueLong());
            LevelChunk chunk = KineticNetworks.loadedChunk(level, pos);
            BlockState state = chunk == null ? null : chunk.getBlockState(pos);
            if (state != null && !isWater(state)) {
                continue;
            }
            if (state == null || this.wet.size() >= this.most || Math.abs(pos.getX() - start.getX()) > this.reach || Math.abs(pos.getZ() - start.getZ()) > this.reach) {
                this.wet.clear();
                return Found.OPEN;
            }
            if (isRemovable(state)) {
                this.wet.add(pos.asLong());
            }
            for (Direction side : Direction.values()) {
                long next = pos.relative(side).asLong();
                if (seen.add(next)) {
                    queue.enqueue(next);
                }
            }
        }
        this.wet.sort((a, b) -> Integer.compare(BlockPos.getY(a), BlockPos.getY(b)));
        this.deepest = BlockPos.of(this.wet.getLong(0));
        return Found.WATER;
    }

    /** Takes so many blocks of water away. Returns how many it was, or -1 if it isn't allowed to. */
    int take(ServerLevel level, int blocks) {
        int taken = 0, refused = 0;
        while (!this.wet.isEmpty() && taken < blocks && refused < MOST_REFUSED) {
            BlockPos pos = BlockPos.of(this.wet.removeLong(this.wet.size() - 1));
            LevelChunk chunk = KineticNetworks.loadedChunk(level, pos);
            BlockState state = chunk == null ? null : chunk.getBlockState(pos);
            if (state == null || !isRemovable(state)) {
                continue;
            }
            if (!Digging.isAllowed(level, pos, state)) {
                refused++;
                continue;
            }
            remove(level, pos, state);
            this.dry.add(pos.asLong());
            taken++;
        }
        return taken == 0 && refused > 0 ? -1 : taken;
    }

    private static void remove(ServerLevel level, BlockPos pos, BlockState state) {
        if (state.hasProperty(BlockStateProperties.WATERLOGGED)) {
            level.setBlock(pos, state.setValue(BlockStateProperties.WATERLOGGED, false), QUIET);
        } else {
            if (!(state.getBlock() instanceof LiquidBlock)) {
                Block.dropResources(state, level, pos); // kelp and the like
            }
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), QUIET);
        }
        BlockPos above = pos.above();
        BlockState floating = level.getBlockState(above);
        if (!floating.isAir() && !floating.canSurvive(level, above)) { // a lily pad
            level.destroyBlock(above, true);
        }
    }
}
