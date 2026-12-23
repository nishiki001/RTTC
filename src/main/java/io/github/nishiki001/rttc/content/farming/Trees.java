package io.github.nishiki001.rttc.content.farming;

import io.github.nishiki001.rttc.kinetic.KineticNetworks;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;

/** Finds out what belongs to a tree, for the Cultivator and the chainsaw. */
public final class Trees {
    private static final int MAX_LOGS = 256, REACH = 8;
    /** A tree may have so many logs, besides the trunk, that are further from its leaves than this. More of them are a building. */
    private static final int BARE_LOGS = 4, NEAR_LEAVES = 3;

    private Trees() {}

    public static boolean isGrown(BlockState state) {
        return state.is(BlockTags.LEAVES) && state.hasProperty(LeavesBlock.PERSISTENT) && !state.getValue(LeavesBlock.PERSISTENT);
    }

    /**
     * All logs that touch each other from here up, then the leaves whose way to a log, which vanilla counts, ends at one of them.
     * Empty if that is no tree but a building.
     */
    public static LongArrayList find(ServerLevel level, BlockPos trunk) {
        LongArrayList tree = new LongArrayList();
        LongSet seen = new LongOpenHashSet();
        seen.add(trunk.asLong());
        tree.add(trunk.asLong());
        for (int i = 0; i < tree.size() && tree.size() < MAX_LOGS; i++) {
            BlockPos log = BlockPos.of(tree.getLong(i));
            for (BlockPos near : BlockPos.betweenClosed(log.offset(-1, 0, -1), log.offset(1, 1, 1))) {
                if (Math.abs(near.getX() - trunk.getX()) <= REACH && Math.abs(near.getZ() - trunk.getZ()) <= REACH && seen.add(near.asLong())) {
                    LevelChunk chunk = KineticNetworks.loadedChunk(level, near);
                    if (chunk != null && chunk.getBlockState(near).is(BlockTags.LOGS)) {
                        tree.add(near.asLong());
                    }
                }
            }
        }
        tree.sort((a, b) -> Integer.compare(BlockPos.getY(a), BlockPos.getY(b)));
        int logs = tree.size();
        LongSet leaves = new LongOpenHashSet();
        for (int from = 0, distance = 1; distance < LeavesBlock.DECAY_DISTANCE; distance++) {
            int to = tree.size();
            for (int i = from; i < to; i++) {
                BlockPos part = BlockPos.of(tree.getLong(i));
                for (Direction side : Direction.values()) {
                    BlockPos near = part.relative(side);
                    LevelChunk chunk = KineticNetworks.loadedChunk(level, near);
                    if (chunk != null) {
                        BlockState state = chunk.getBlockState(near);
                        if (isGrown(state) && state.hasProperty(LeavesBlock.DISTANCE) && state.getValue(LeavesBlock.DISTANCE) == distance && leaves.add(near.asLong())) {
                            tree.add(near.asLong());
                        }
                    }
                }
            }
            from = to;
        }
        if (tree.size() == logs || isBuilding(tree, trunk, logs, leaves)) {
            tree.clear();
        }
        return tree;
    }

    /** Whether some of the logs can't have grown there: a wall next to the trunk, or a house that touches the tree further up. */
    private static boolean isBuilding(LongArrayList tree, BlockPos trunk, int logs, LongSet leaves) {
        int minX = trunk.getX(), maxX = minX, minZ = trunk.getZ(), maxZ = minZ;
        for (int i = 0; i < logs && BlockPos.getY(tree.getLong(i)) == trunk.getY(); i++) { // the lowest come first
            BlockPos log = BlockPos.of(tree.getLong(i));
            minX = Math.min(minX, log.getX());
            maxX = Math.max(maxX, log.getX());
            minZ = Math.min(minZ, log.getZ());
            maxZ = Math.max(maxZ, log.getZ());
        }
        if (maxX - minX > 1 || maxZ - minZ > 1) {
            return true;
        }
        int bare = 0;
        for (int i = 0; i < logs && bare <= BARE_LOGS; i++) {
            BlockPos log = BlockPos.of(tree.getLong(i));
            boolean inTrunk = log.getX() >= minX && log.getX() <= maxX && log.getZ() >= minZ && log.getZ() <= maxZ;
            if (!inTrunk && BlockPos.findClosestMatch(log, NEAR_LEAVES, NEAR_LEAVES, p -> leaves.contains(p.asLong())).isEmpty()) {
                bare++;
            }
        }
        return bare > BARE_LOGS;
    }
}
