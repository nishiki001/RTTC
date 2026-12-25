package io.github.nishiki001.rttc.content.voidwheel;

import io.github.nishiki001.rttc.kinetic.LargeRotorBlock;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** A bearing at the edge of an island. The wheel behind it hangs over the void, with a chain of buckets that goes down on one side and comes up on the other. */
public class VoidWheelBlock extends LargeRotorBlock {
    /** Of the wheel, without its axle. */
    static final int RADIUS = 5;
    private static final int THICK = 3, BEARING = 2;
    static final MultiblockPattern PATTERN = pattern();

    public VoidWheelBlock(Properties properties) {
        super(properties, List.of(PATTERN));
    }

    private static MultiblockPattern pattern() {
        MultiblockPattern.Builder pattern = MultiblockPattern.builder();
        for (int up = -RADIUS; up <= RADIUS; up++) {
            StringBuilder wheel = new StringBuilder();
            for (int across = -RADIUS; across <= RADIUS; across++) {
                wheel.append(up < 0 || up * up + across * across <= RADIUS * (RADIUS + 1) ? '.' : ' '); // the chains are below
            }
            String side = " ".repeat(RADIUS - 1), none = side + "   " + side, end = side + "EME" + side;
            pattern.layer(wheel.toString(), wheel.toString(), wheel.toString(), up == 0 ? side + "MMM" + side : up == 1 ? side + "EHE" + side : up == -1 ? end : none,
                    up == 0 ? side + "MCM" + side : Math.abs(up) == 1 ? end : none);
        }
        return pattern.controller('C').block('M', ModBlocks.MACHINE_CASING).block('E', () -> Blocks.END_STONE_BRICKS).block('H', ModBlocks.ITEM_HATCH).clear('.').build();
    }

    @Override
    public BlockPos hub(BlockPos pos, BlockState state, int size) {
        return pos.relative(state.getValue(FACING).getOpposite(), BEARING + THICK / 2);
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
