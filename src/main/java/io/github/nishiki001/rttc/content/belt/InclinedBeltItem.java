package io.github.nishiki001.rttc.content.belt;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Used on a slope it goes to the upper end of it, where there is often nothing to click. Sneak to place it against the side. Works like vanilla's scaffolding. */
public class InclinedBeltItem extends BlockItem {
    private static final int REACH = 7; // scaffolding's

    public InclinedBeltItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public BlockPlaceContext updatePlacementContext(BlockPlaceContext context) {
        if (context.isSecondaryUseActive() || context.replacingClickedOnBlock()) {
            return context;
        }
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos().relative(context.getClickedFace().getOpposite());
        BlockState state = level.getBlockState(pos);
        if (!state.is(getBlock())) {
            return context;
        }
        Direction facing = state.getValue(InclinedBeltBlock.FACING);
        for (int i = 0; i < REACH && state.is(getBlock()) && state.getValue(InclinedBeltBlock.FACING) == facing; i++) {
            pos = InclinedBeltBlock.above(pos, facing);
            state = level.getBlockState(pos);
        }
        return level.isInWorldBounds(pos) && state.canBeReplaced(context) ? BlockPlaceContext.at(context, pos, facing.getOpposite()) : context;
    }
}
