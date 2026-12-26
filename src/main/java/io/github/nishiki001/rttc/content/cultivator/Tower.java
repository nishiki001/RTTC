package io.github.nishiki001.rttc.content.cultivator;

import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** What is in the walls of a complete tower. {@code size} is from 1 to 3. */
record Tower(int size, int motors, boolean hygrometer, boolean aciditySensor, List<BlockPos> hatches) {
    /** Visits of the field in this many ticks: a larger one is faster by itself, because it has more to do, and motors help. */
    static final int INTERVAL = 8;
    private static final int[] SPEEDS = {2, 4, 12};

    int speed() {
        return SPEEDS[this.size - 1] + this.motors;
    }

    /** More do nothing. */
    static int mostMotors(int size) {
        return size == 1 ? 1 : 2;
    }

    /** Only for a complete one, all of which is loaded. */
    static Tower read(Level level, BlockPos controller, Direction facing, int size) {
        int[] found = new int[3];
        List<BlockPos> hatches = new ArrayList<>();
        CultivatorBlock.SIZES.get(size - 1).forEach(controller, facing, (pos, part) -> {
            if (part.optional()) {
                BlockState state = level.getBlockState(pos);
                if (state.is(ModBlocks.CULTIVATOR_MOTOR)) {
                    found[0]++;
                } else if (state.is(ModBlocks.HYGROMETER)) {
                    found[1]++;
                } else if (state.is(ModBlocks.ACIDITY_SENSOR)) {
                    found[2]++;
                } else if (state.hasBlockEntity()) {
                    hatches.add(pos);
                }
            }
        });
        return new Tower(size, Math.min(mostMotors(size), found[0]), found[1] > 0, found[2] > 0, List.copyOf(hatches));
    }
}
