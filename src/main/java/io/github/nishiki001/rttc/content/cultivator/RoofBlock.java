package io.github.nishiki001.rttc.content.cultivator;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Does nothing by itself: the {@link Roof} of a Cultivator finds it. */
public class RoofBlock extends Block {
    private static final VoxelShape SHAPE = box(3, 0, 3, 13, 14, 13);

    public RoofBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}
