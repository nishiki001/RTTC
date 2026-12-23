package io.github.nishiki001.rttc.content.electric;

import io.github.nishiki001.rttc.network.BlockNetworks;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.jetbrains.annotations.Nullable;

/** Three landmarks in an L, of which the middle one is beside a machine, mark the ground that is between them. A fourth one above the middle one says how high. */
public final class Landmarks {
    /** From one landmark to the next. */
    static final int MAX_DISTANCE = 34;

    private Landmarks() {}

    /** What they mark, or null if there are none. It is as high as the fourth one says, or else 1. */
    @Nullable
    static BoundingBox find(ServerLevel level, BlockPos machine, Direction... sides) {
        for (Direction side : sides) {
            BoundingBox found = from(level, machine.relative(side));
            if (found != null) {
                return found;
            }
        }
        return null;
    }

    /** The same if one knows where the middle one is. */
    @Nullable
    public static BoundingBox from(ServerLevel level, BlockPos corner) {
        if (!isLandmark(level, corner)) {
            return null;
        }
        BlockPos x = next(level, corner, Direction.EAST, true), z = next(level, corner, Direction.SOUTH, true), top = next(level, corner, Direction.UP, false);
        return x == null || z == null ? null : new BoundingBox(Math.min(corner.getX(), x.getX()) + 1, corner.getY(), Math.min(corner.getZ(), z.getZ()) + 1,
                Math.max(corner.getX(), x.getX()) - 1, top == null ? corner.getY() : top.getY() - 1, Math.max(corner.getZ(), z.getZ()) - 1);
    }

    private static boolean isLandmark(ServerLevel level, BlockPos pos) {
        LevelChunk chunk = BlockNetworks.loadedChunk(level, pos);
        return chunk != null && chunk.getBlockState(pos).is(ModBlocks.LANDMARK);
    }

    /** This way or the opposite one. Not right beside it, or there would be nothing in between. */
    @Nullable
    private static BlockPos next(ServerLevel level, BlockPos from, Direction side, boolean bothWays) {
        for (int distance = 2; distance <= MAX_DISTANCE; distance++) {
            if (isLandmark(level, from.relative(side, distance))) {
                return from.relative(side, distance);
            }
            if (bothWays && isLandmark(level, from.relative(side, -distance))) {
                return from.relative(side, -distance);
            }
        }
        return null;
    }
}
