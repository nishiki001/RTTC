package io.github.nishiki001.rttc.content.laser;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Hangs in a core laser and points down. */
public class LaserLensBlock extends Block {
    private static final VoxelShape SHAPE = Shapes.or(box(1, 10, 1, 15, 16, 15), box(4, 3, 4, 12, 10, 12));

    public LaserLensBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}
