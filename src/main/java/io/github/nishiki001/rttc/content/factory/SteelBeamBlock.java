package io.github.nishiki001.rttc.content.factory;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** An I-beam. One that lies has its web upright. */
public class SteelBeamBlock extends RotatedPillarBlock {
    private static final VoxelShape STANDING = Shapes.or(Block.box(0, 0, 0, 16, 16, 3), Block.box(0, 0, 13, 16, 16, 16), Block.box(6, 0, 3, 10, 16, 13));
    private static final VoxelShape LYING = Shapes.or(Block.box(0, 0, 0, 16, 3, 16), Block.box(0, 13, 0, 16, 16, 16));
    private static final VoxelShape ALONG_X = Shapes.or(LYING, Block.box(0, 3, 6, 16, 13, 10)), ALONG_Z = Shapes.or(LYING, Block.box(6, 3, 0, 10, 13, 16));

    public SteelBeamBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Direction.Axis axis = state.getValue(AXIS);
        return axis == Direction.Axis.Y ? STANDING : axis == Direction.Axis.X ? ALONG_X : ALONG_Z;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
