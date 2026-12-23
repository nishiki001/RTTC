package io.github.nishiki001.rttc.machine;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/** For machines of two halves, like a door. Only the lower one drops the item. */
public final class TwoHigh {
    public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;

    private TwoHigh() {}

    public static boolean isUpper(BlockState state) {
        return state.getValue(HALF) == DoubleBlockHalf.UPPER;
    }

    /** For getStateForPlacement. */
    public static boolean fits(BlockPlaceContext context) {
        BlockPos above = context.getClickedPos().above();
        return !context.getLevel().isOutsideBuildHeight(above) && context.getLevel().getBlockState(above).canBeReplaced(context);
    }

    /** For setPlacedBy. */
    public static void placeUpper(Level level, BlockPos pos, BlockState state) {
        level.setBlockAndUpdate(pos.above(), state.setValue(HALF, DoubleBlockHalf.UPPER));
    }

    /** For updateShape: one half doesn't stay without the other. */
    public static BlockState together(BlockState state, Direction side, BlockState neighbour) {
        boolean toOther = side == (isUpper(state) ? Direction.DOWN : Direction.UP);
        return toOther && !(neighbour.is(state.getBlock()) && isUpper(neighbour) != isUpper(state)) ? Blocks.AIR.defaultBlockState() : state;
    }

    /** For playerWillDestroy: in creative mode nothing should drop. */
    public static void breakLower(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide && player.isCreative() && isUpper(state) && level.getBlockState(pos.below()).is(state.getBlock())) {
            level.setBlock(pos.below(), Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
        }
    }
}
