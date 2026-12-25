package io.github.nishiki001.rttc.content.voidwheel;

import io.github.nishiki001.rttc.kinetic.SpokedWheelBlock;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** A bearing at the edge of an island. The wheel behind it hangs over the void, with a chain of buckets that goes down on one side and comes up on the other. */
public class VoidWheelBlock extends SpokedWheelBlock {
    static final MultiblockPattern PATTERN = pattern(() -> Blocks.END_STONE_BRICKS, ModBlocks.ITEM_HATCH, true);

    public VoidWheelBlock(Properties properties) {
        super(properties, PATTERN);
    }

    static BlockPos hatch(BlockPos pos, BlockState state) {
        return pos.relative(state.getValue(FACING).getOpposite()).above();
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new VoidWheelBlockEntity(pos, state);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof VoidWheelBlockEntity wheel) {
            wheel.drop();
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
