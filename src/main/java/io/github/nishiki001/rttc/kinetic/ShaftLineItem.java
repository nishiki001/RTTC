package io.github.nishiki001.rttc.kinetic;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * Shafts and clutches. Used on the long side of a shaft, clutch or wheel it continues the line, on the end nearer to the click; the
 * ends themselves are hard to hit. Sneak to place it against the side. Works like vanilla's scaffolding.
 */
public class ShaftLineItem extends BlockItem {
    private static final int REACH = 7; // scaffolding's

    public ShaftLineItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public BlockPlaceContext updatePlacementContext(BlockPlaceContext context) {
        if (context.isSecondaryUseActive() || context.replacingClickedOnBlock()) {
            return context;
        }
        Level level = context.getLevel();
        BlockPos clicked = context.getClickedPos().relative(context.getClickedFace().getOpposite());
        Direction.Axis axis = axis(level.getBlockState(clicked));
        if (axis == null || axis == context.getClickedFace().getAxis()) {
            return context;
        }
        boolean positive = context.getClickLocation().get(axis) - clicked.get(axis) >= 0.5;
        Direction near = Direction.fromAxisAndDirection(axis, positive ? Direction.AxisDirection.POSITIVE : Direction.AxisDirection.NEGATIVE);
        for (Direction end : new Direction[] {near, near.getOpposite()}) {
            BlockPos.MutableBlockPos pos = clicked.mutable();
            for (int i = 0; i < REACH; i++) {
                BlockState state = level.getBlockState(pos.move(end));
                if (axis(state) == axis) {
                    continue;
                }
                if (level.isInWorldBounds(pos) && state.canBeReplaced(context)) {
                    return BlockPlaceContext.at(context, pos.immutable(), end);
                }
                break;
            }
        }
        return context;
    }

    /** The axis of a part that has just one. */
    @Nullable
    private static Direction.Axis axis(BlockState state) {
        if (!(state.getBlock() instanceof KineticPart)) {
            return null;
        }
        return state.getOptionalValue(BlockStateProperties.AXIS).or(() -> state.getOptionalValue(BlockStateProperties.HORIZONTAL_AXIS)).orElse(null);
    }
}
