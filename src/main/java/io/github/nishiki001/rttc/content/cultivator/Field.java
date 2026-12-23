package io.github.nishiki001.rttc.content.cultivator;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

/**
 * The square around the tower, which is {@code size} blocks from its middle to its walls. The larger the tower, the larger the field. Its quarters are as large as each other: each one begins at one side of the tower and turns with it.
 * As seen from the controller's front they are: at the back on the left and on the right, then in front on the left and on the right.
 */
public record Field(BlockPos middle, Direction back, int size) {
    public static final int QUARTERS = 4;
    private static final int TREES = 4; // a tree every so many places
    private static final int[] TURNS = {1, 0, 2, 3};

    public static Field of(BlockPos controller, Direction facing, int size) {
        return new Field(controller.relative(facing.getOpposite(), size), facing.getOpposite(), size);
    }

    public static int radius(int size) {
        return 4 + 3 * size;
    }

    public int radius() {
        return radius(this.size);
    }

    /** In a quarter. */
    public int places() {
        return radius() * (radius() + 1);
    }

    /** From the tower outwards, and along its side. */
    private int out(int place) {
        return place % radius() + 1;
    }

    private int along(int place) {
        return place / radius();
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

    /** There is nothing to do there. */
    boolean isInTower(int place) {
        return isNear(place, this.size);
    }

    private boolean isNear(int place, int distance) {
        return out(place) <= distance && along(place) <= distance;
    }

    /** Whether a tree has room here; right at the wall it wouldn't grow. */
    boolean isForTree(int place) {
        return out(place) % TREES == 3 && along(place) % TREES == 2 && !isNear(place, this.size + 1);
    }

    boolean isFreeRow(int place) {
        return out(place) % 2 == 1;
    }
}
