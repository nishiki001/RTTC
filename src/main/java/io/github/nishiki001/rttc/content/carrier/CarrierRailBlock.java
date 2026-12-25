package io.github.nishiki001.rttc.content.carrier;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The bar that a {@link CarrierMotorBlock} slides along. It stays where it is. */
public class CarrierRailBlock extends RotatedPillarBlock {
    private static final VoxelShape ALONG_X = Block.box(0, 2, 2, 16, 14, 14), ALONG_Y = Block.box(2, 0, 2, 14, 16, 14), ALONG_Z = Block.box(2, 2, 0, 14, 14, 16);

    public CarrierRailBlock(Properties properties) {
        super(properties);
    }

    static boolean isAlong(BlockState state, Direction way) {
        return state.getBlock() instanceof CarrierRailBlock && state.getValue(AXIS) == way.getAxis();
    }

    /** At the end of another one it goes on with that. Elsewhere it lies where the player looks, along what it is placed on. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction.Axis side = context.getClickedFace().getAxis();
        if (isAlong(context.getLevel().getBlockState(context.getClickedPos().relative(context.getClickedFace().getOpposite())), context.getClickedFace())) {
            return defaultBlockState().setValue(AXIS, side);
        }
        for (Direction way : context.getNearestLookingDirections()) {
            if (way.getAxis() != side) {
                return defaultBlockState().setValue(AXIS, way.getAxis());
            }
        }
        return defaultBlockState();
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(AXIS)) {
            case X -> ALONG_X;
            case Y -> ALONG_Y;
            case Z -> ALONG_Z;
        };
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
