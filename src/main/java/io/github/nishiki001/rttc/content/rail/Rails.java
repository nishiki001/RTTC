package io.github.nishiki001.rttc.content.rail;

import java.util.EnumSet;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;

/** How rails hang together. Whoever asks makes sure that they are loaded. */
final class Rails {
    private Rails() {}

    static RailShape shape(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return ((BaseRailBlock) state.getBlock()).getRailDirection(state, level, pos, null);
    }

    /** Whether one of the two ends of a rail is on that side. */
    static boolean leads(ServerLevel level, BlockPos pos, Direction side) {
        return leads(shape(level, pos), side);
    }

    private static boolean leads(RailShape shape, Direction side) {
        return switch (shape) {
            case NORTH_SOUTH, ASCENDING_NORTH, ASCENDING_SOUTH -> side.getAxis() == Direction.Axis.Z;
            case EAST_WEST, ASCENDING_EAST, ASCENDING_WEST -> side.getAxis() == Direction.Axis.X;
            case SOUTH_EAST -> side == Direction.SOUTH || side == Direction.EAST;
            case SOUTH_WEST -> side == Direction.SOUTH || side == Direction.WEST;
            case NORTH_WEST -> side == Direction.NORTH || side == Direction.WEST;
            case NORTH_EAST -> side == Direction.NORTH || side == Direction.EAST;
        };
    }

    /** Where a cart goes on behind that side: up if the rail climbs there, else level or down. Only a rail that leads back here counts. */
    @Nullable
    private static BlockPos beside(ServerLevel level, BlockPos pos, Direction side) {
        RailShape shape = shape(level, pos);
        boolean climbs = switch (side) {
            case NORTH -> shape == RailShape.ASCENDING_NORTH;
            case SOUTH -> shape == RailShape.ASCENDING_SOUTH;
            case EAST -> shape == RailShape.ASCENDING_EAST;
            default -> shape == RailShape.ASCENDING_WEST;
        };
        BlockPos next = pos.relative(side);
        for (BlockPos place : climbs ? new BlockPos[] {next.above(), next} : new BlockPos[] {next, next.below()}) {
            if (BaseRailBlock.isRail(level, place)) {
                return place;
            }
        }
        return null;
    }

    /** The sides on which other rails lead to a plain, level rail, if there are more than two: then it can be set like points. Otherwise empty. */
    static Set<Direction> junction(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        Set<Direction> sides = EnumSet.noneOf(Direction.class);
        if (!(state.getBlock() instanceof BaseRailBlock rail) || !rail.isFlexibleRail(state, level, pos) || shape(level, pos).isAscending()) {
            return sides;
        }
        for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockPos next = beside(level, pos, side);
            if (next != null && leads(level, next, side.getOpposite())) {
                sides.add(side);
            }
        }
        return sides.size() > 2 ? sides : EnumSet.noneOf(Direction.class);
    }

    /** The next rail on that side, if a cart gets from here to there. */
    @Nullable
    static BlockPos next(ServerLevel level, BlockPos pos, Direction side) {
        BlockPos next = beside(level, pos, side);
        return next != null && (leads(level, next, side.getOpposite()) || junction(level, next).contains(side.getOpposite())) ? next : null;
    }

    /** The other end of a rail; null if it has none on that side. */
    @Nullable
    static Direction through(ServerLevel level, BlockPos pos, Direction from) {
        RailShape shape = shape(level, pos);
        if (leads(shape, from)) {
            for (Direction side : Direction.Plane.HORIZONTAL) {
                if (side != from && leads(shape, side)) {
                    return side;
                }
            }
        }
        return null;
    }

    /** Sets a junction, without telling its neighbours: that would let redstone and vanilla set it back. */
    static void set(ServerLevel level, BlockPos pos, Direction one, Direction other) {
        RailShape shape = one.getAxis() == other.getAxis() ? one.getAxis() == Direction.Axis.X ? RailShape.EAST_WEST : RailShape.NORTH_SOUTH
                : one == Direction.SOUTH || other == Direction.SOUTH ? one == Direction.EAST || other == Direction.EAST ? RailShape.SOUTH_EAST : RailShape.SOUTH_WEST
                : one == Direction.EAST || other == Direction.EAST ? RailShape.NORTH_EAST : RailShape.NORTH_WEST;
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof BaseRailBlock rail && state.getValue(rail.getShapeProperty()) != shape && rail.getShapeProperty().getPossibleValues().contains(shape)) {
            level.setBlock(pos, state.setValue(rail.getShapeProperty(), shape), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
    }
}
