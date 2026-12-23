package io.github.nishiki001.rttc.content.rail;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

/**
 * A way to a station: what to do at each junction. length is in rails.
 *
 * @param back whether the train must first turn round
 */
record Route(List<Turn> turns, BlockPos goal, int length, boolean back) {
    /** Comes from one side of a junction and leaves on another. */
    record Turn(BlockPos junction, Direction from, Direction to) {}
}
