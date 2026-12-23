package io.github.nishiki001.rttc.content.factory;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;

/** Whoever stands on a catwalk builds on ahead, like with scaffolding, though the railing is in the way. */
public class CatwalkItem extends BlockItem {
    public CatwalkItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Nullable
    @Override
    public BlockPlaceContext updatePlacementContext(BlockPlaceContext context) {
        Player player = context.getPlayer();
        BlockPos clicked = context.getClickedPos().relative(context.getClickedFace().getOpposite());
        if (player == null || player.isSecondaryUseActive() || context.replacingClickedOnBlock() || !context.getLevel().getBlockState(player.getOnPos()).is(getBlock()) || !context.getLevel().getBlockState(clicked).is(getBlock())) {
            return context;
        }
        Direction ahead = context.getHorizontalDirection();
        BlockPos next = clicked.relative(ahead);
        return context.getLevel().getBlockState(next).canBeReplaced(context) ? BlockPlaceContext.at(context, next, ahead) : null;
    }
}
