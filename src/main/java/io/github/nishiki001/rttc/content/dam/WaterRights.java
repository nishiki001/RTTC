package io.github.nishiki001.rttc.content.dam;

import io.github.nishiki001.rttc.network.BlockNetworks;
import io.github.nishiki001.rttc.registry.ModAttachments;
import it.unimi.dsi.fastutil.longs.Long2LongMap;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongHeapPriorityQueue;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.material.Fluids;

/**
 * Which block of water works for which turbine in a level. Each one counts for one turbine only, so several at a lake need a larger lake. Not saved: a
 * turbine takes its water when it is loaded and starts to work.
 */
public final class WaterRights {
    /** How many blocks work for one turbine, and up to which height above it a block counts more. */
    static final int MOST = 1024, HIGHEST = 20;
    /** Also those that work for others. */
    private static final int MOST_SEEN = 8192;

    /** @param height of all blocks added up; whole: false if some of the lake wasn't loaded */
    record Lake(int blocks, int height, boolean whole) {}

    /** From the water to its turbine. */
    private final Long2LongMap owners = new Long2LongOpenHashMap();

    static WaterRights of(ServerLevel level) {
        return level.getData(ModAttachments.WATER_RIGHTS);
    }

    void release(BlockPos turbine) {
        long owner = turbine.asLong();
        this.owners.values().removeIf(other -> other == owner);
    }

    /** Takes the water that is connected with one of these places, the highest first, and only as deep as the turbine is. */
    Lake take(ServerLevel level, BlockPos turbine, int bottom, List<BlockPos> intakes) {
        release(turbine);
        LongSet seen = new LongOpenHashSet();
        LongHeapPriorityQueue queue = new LongHeapPriorityQueue((a, b) -> Integer.compare(BlockPos.getY(b), BlockPos.getY(a)));
        for (BlockPos intake : intakes) {
            seen.add(intake.asLong());
            queue.enqueue(intake.asLong());
        }
        int blocks = 0, height = 0;
        boolean whole = true;
        while (!queue.isEmpty() && blocks < MOST) {
            BlockPos pos = BlockPos.of(queue.dequeueLong());
            LevelChunk chunk = BlockNetworks.loadedChunk(level, pos);
            if (chunk == null) {
                whole = false;
                continue;
            }
            if (!chunk.getFluidState(pos).isSourceOfType(Fluids.WATER)) {
                continue;
            }
            if (!this.owners.containsKey(pos.asLong())) {
                this.owners.put(pos.asLong(), turbine.asLong());
                blocks++;
                height += Math.min(HIGHEST, pos.getY() - bottom + 1);
            }
            for (Direction side : Direction.values()) {
                BlockPos next = pos.relative(side);
                if (seen.size() < MOST_SEEN && next.getY() >= bottom && !level.isOutsideBuildHeight(next) && seen.add(next.asLong())) {
                    queue.enqueue(next.asLong());
                }
            }
        }
        return new Lake(blocks, height, whole);
    }
}
