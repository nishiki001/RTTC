package io.github.nishiki001.rttc.content.cultivator;

import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** What is in the walls of a complete tower. {@code size} is how far its walls are from its middle; motors beyond that number do nothing. */
record Tower(int size, int motors, boolean hygrometer, boolean aciditySensor, List<BlockPos> hatches) {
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
        return new Tower(size, Math.min(size, found[0]), found[1] > 0, found[2] > 0, List.copyOf(hatches));
    }
}
