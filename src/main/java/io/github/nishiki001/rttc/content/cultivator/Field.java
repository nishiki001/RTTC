package io.github.nishiki001.rttc.content.cultivator;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

/**
 * The square around the tower. Its quarters are as large as each other: each one begins at one side of the tower and turns with it.
 * As seen from the controller's front they are: at the back on the left and on the right, then in front on the left and on the right.
 */
public record Field(BlockPos middle, Direction back, int radius) {
    public static final int QUARTERS = 4;
    private static final int TREES = 4; // a tree every so many places
    private static final int[] TURNS = {1, 0, 2, 3};

    public static Field of(BlockPos controller, Direction facing, int radius) {
        return new Field(controller.relative(facing.getOpposite(), 2), facing.getOpposite(), radius);
    }

    /** In a quarter. */
    public int places() {
        return this.radius * (this.radius + 1);
    }

    /** From the tower outwards, and along its side. */
    private int out(int place) {
        return place % this.radius + 1;
    }

    private int along(int place) {
        return place / this.radius;
    }

    /** At the height of the controller. */
    public BlockPos place(int quarter, int place) {
        int right = out(place), behind = along(place);
        for (int i = 0; i < TURNS[quarter]; i++) {
            int before = right;
            right = -behind;
            behind = before;
        }
        return this.middle.relative(this.back, behind).relative(this.back.getClockWise(), right);
    }

    /** Whether a tree has room here. */
    boolean isForTree(int place) {
        return out(place) % TREES == 3 && along(place) % TREES == 2;
    }

    boolean isFreeRow(int place) {
        return out(place) % 2 == 1;
    }
}
