package io.github.nishiki001.rttc.content.farming;

import io.github.nishiki001.rttc.kinetic.GathererBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Fells the tree in front of its blade. Wood comes out at the back. */
public class TreeSawBlock extends GathererBlock {
    public TreeSawBlock(Properties properties) {
        super(properties);
    }

    @Override
    public boolean connects(BlockState state, Direction side) {
        return side.getAxis() != state.getValue(FACING).getAxis();
    }

    /** The blade points where the player looks: at the tree. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection());
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TreeSawBlockEntity(pos, state);
    }
}
