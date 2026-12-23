package io.github.nishiki001.rttc.content.moon;

import io.github.nishiki001.rttc.network.BlockNetworks;
import io.github.nishiki001.rttc.registry.ModTags;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Finds a closed room of air by flood fill, without loading chunks. */
public final class AirRoom {
    private static final Direction[] DIRECTIONS = Direction.values();
    private static final Result UNKNOWN = new Result(null, null, true);
    private static final Result TOO_BIG = new Result(null, null, false);

    /**
     * Closed if {@code blocks} is non-null. Otherwise, {@code unknown} means an unloaded chunk was met, and {@code leak}
     * is the first reached position open to the sky (or null if the size limit was passed first).
     */
    public record Result(@Nullable LongSet blocks, @Nullable BlockPos leak, boolean unknown) {
        public boolean closed() {
            return this.blocks != null;
        }
    }

    private AirRoom() {}

    /** Floods from {@code start}, stopping once more than {@code max} positions are reached. */
    public static Result find(ServerLevel level, BlockPos start, int max) {
        if (level.isOutsideBuildHeight(start.getY())) {
            return new Result(null, start.immutable(), false);
        }
        LevelChunk chunk = BlockNetworks.loadedChunk(level, start);
        if (chunk == null) {
            return UNKNOWN;
        }
        BlockState first = chunk.getBlockState(start);
        boolean firstAirtight = first.is(ModTags.AIRTIGHT);
        if (!firstAirtight && seesSky(chunk, start)) {
            return new Result(null, start.immutable(), false);
        }
        if (max < 1) {
            return TOO_BIG;
        }
        LongSet seen = new LongOpenHashSet();
        long startLong = start.asLong();
        seen.add(startLong);
        if (firstAirtight) {
            return new Result(seen, null, false);
        }
        LongArrayFIFOQueue queue = new LongArrayFIFOQueue();
        queue.enqueue(startLong);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(), next = new BlockPos.MutableBlockPos();
        int chunkX = start.getX() >> 4, chunkZ = start.getZ() >> 4;
        while (!queue.isEmpty()) {
            long current = queue.dequeueLong();
            int ax = BlockPos.getX(current), ay = BlockPos.getY(current), az = BlockPos.getZ(current);
            int acx = ax >> 4, acz = az >> 4;
            if (acx != chunkX || acz != chunkZ) {
                chunk = level.getChunkSource().getChunkNow(acx, acz);
                if (chunk == null) {
                    return UNKNOWN;
                }
                chunkX = acx;
                chunkZ = acz;
            }
            pos.set(ax, ay, az);
            VoxelShape shapeA = chunk.getBlockState(pos).getCollisionShape(level, pos);
            for (Direction d : DIRECTIONS) {
                int bx = ax + d.getStepX(), by = ay + d.getStepY(), bz = az + d.getStepZ();
                long nextLong = BlockPos.asLong(bx, by, bz);
                if (seen.contains(nextLong)) {
                    continue;
                }
                if (level.isOutsideBuildHeight(by)) {
                    if (!Shapes.mergedFaceOccludes(shapeA, Shapes.empty(), d)) {
                        return new Result(null, new BlockPos(bx, by, bz), false);
                    }
                    continue;
                }
                int bcx = bx >> 4, bcz = bz >> 4;
                LevelChunk chunkB = bcx == chunkX && bcz == chunkZ ? chunk : level.getChunkSource().getChunkNow(bcx, bcz);
                if (chunkB == null) {
                    if (!Shapes.mergedFaceOccludes(shapeA, Shapes.empty(), d)) {
                        return UNKNOWN;
                    }
                    continue;
                }
                next.set(bx, by, bz);
                BlockState stateB = chunkB.getBlockState(next);
                VoxelShape shapeB = stateB.getCollisionShape(level, next);
                if (Shapes.mergedFaceOccludes(shapeA, shapeB, d)) {
                    continue;
                }
                boolean airtight = stateB.is(ModTags.AIRTIGHT);
                if (!airtight && seesSky(chunkB, next)) {
                    return new Result(null, next.immutable(), false);
                }
                seen.add(nextLong);
                if (seen.size() > max) {
                    return TOO_BIG;
                }
                if (!airtight) {
                    queue.enqueue(nextLong);
                }
            }
        }
        return new Result(seen, null, false);
    }

    private static boolean seesSky(LevelChunk chunk, BlockPos pos) {
        return pos.getY() > chunk.getHeight(Heightmap.Types.MOTION_BLOCKING, pos.getX() & 15, pos.getZ() & 15);
    }
}
