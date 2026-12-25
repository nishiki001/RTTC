package io.github.nishiki001.rttc.kinetic;

import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** A bearing of machine casings with a steel wheel behind it, 11 blocks across, that hangs over the edge of something. */
public abstract class SpokedWheelBlock extends LargeRotorBlock {
    /** Of the wheel, without its axle. */
    public static final int RADIUS = 5;
    private static final int THICK = 3, BEARING = 2;

    protected SpokedWheelBlock(Properties properties, MultiblockPattern pattern) {
        super(properties, List.of(pattern));
    }

    /** upper is in the middle of the bearing's upper edge. With chains, everything below the wheel must be clear; without, nobody asks what its lower part stands in. */
    protected static MultiblockPattern pattern(Supplier<? extends Block> bricks, Supplier<? extends Block> upper, boolean chains) {
        MultiblockPattern.Builder pattern = MultiblockPattern.builder();
        for (int up = -RADIUS; up <= RADIUS; up++) {
            StringBuilder wheel = new StringBuilder();
            for (int across = -RADIUS; across <= RADIUS; across++) {
                wheel.append(up < 0 && chains || (up >= -1 || chains) && isWheel(up, across) ? '.' : ' ');
            }
            String side = " ".repeat(RADIUS - 1), none = side + "   " + side, end = side + "EME" + side;
            pattern.layer(wheel.toString(), wheel.toString(), wheel.toString(), up == 0 ? side + "MMM" + side : up == 1 ? side + "EHE" + side : up == -1 ? end : none,
                    up == 0 ? side + "MCM" + side : Math.abs(up) == 1 ? end : none);
        }
        return pattern.controller('C').block('M', ModBlocks.MACHINE_CASING).block('E', bricks).block('H', upper).clear('.').build();
    }

    /** Whether the wheel passes there. */
    public static boolean isWheel(int up, int across) {
        return up * up + across * across <= RADIUS * (RADIUS + 1);
    }

    @Override
    public BlockPos hub(BlockPos pos, BlockState state, int size) {
        return pos.relative(state.getValue(FACING).getOpposite(), BEARING + THICK / 2);
    }
}
