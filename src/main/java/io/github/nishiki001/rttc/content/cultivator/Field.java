package io.github.nishiki001.rttc.content.cultivator;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

/**
 * The square around the tower. The larger the tower, the larger the field. Its quarters are as large as each other: each one begins at one side of the
 * tower and turns with it. As seen from the controller's front they are: at the back on the left and on the right, then in front on the left and on the right.
 *
 * <p>If the field is an even number of blocks wide, its middle is between four blocks; {@code middle} is then the one at the back on the right.
 */
public record Field(BlockPos middle, Direction back, int size) {
    public static final int QUARTERS = 4;
    private static final int TREES = 4; // a tree every so many places
    /** By size: where the first one stands, out and along. As many as possible, none of them too close to one of the next quarter or to the tower. */
    private static final int[][] FIRST_TREE = {{3, 2}, {2, 2}, {2, 2}};
    private static final int[] WIDTHS = {15, 22, 45};
    private static final int[] TURNS = {1, 0, 2, 3};

    public static Field of(BlockPos controller, Direction facing, int size) {
        Direction back = facing.getOpposite();
        BlockPos middle = controller.relative(back, towerWidth(size) / 2);
        return new Field(size == 2 ? middle.relative(back.getClockWise()) : middle, back, size);
    }

    static int towerWidth(int size) {
        return size + 2;
    }

    /** In blocks, from one side to the other. */
    public static int width(int size) {
        return WIDTHS[size - 1];
    }

    private boolean isEven() {
        return width(this.size) % 2 == 0;
    }

    /** How far a quarter goes out from the tower's middle. */
    private int length() {
        return width(this.size) / 2;
    }

    /** In a quarter. */
    public int places() {
        return length() * (isEven() ? length() : length() + 1);
    }

    /** From the tower's middle outwards, beginning with 1, and along its side, beginning with 0. */
    private int out(int place) {
        return place % length() + 1;
    }

    private int along(int place) {
        return place / length();
    }

    /** At the height of the controller. */
    public BlockPos place(int quarter, int place) {
        int even = isEven() ? 1 : 0, right = 2 * out(place) - even, behind = 2 * along(place) + even; // in half blocks, from the very middle
        for (int i = 0; i < TURNS[quarter]; i++) {
            int before = right;
            right = -behind;
            behind = before;
        }
        return this.middle.relative(this.back, (behind - even) / 2).relative(this.back.getClockWise(), (right - even) / 2);
    }

    public boolean contains(BlockPos pos) {
        int behind = distance(pos, this.back), right = distance(pos, this.back.getClockWise()), least = -length(), most = isEven() ? length() - 1 : length();
        return behind >= least && behind <= most && right >= least && right <= most;
    }

    private int distance(BlockPos pos, Direction way) {
        return (pos.getX() - this.middle.getX()) * way.getStepX() + (pos.getZ() - this.middle.getZ()) * way.getStepZ();
    }

    /** There is nothing to do there. */
    boolean isInTower(int place) {
        return isNear(place, 0);
    }

    private boolean isNear(int place, int gap) {
        int wall = towerWidth(this.size) / 2 + gap;
        return out(place) <= wall && along(place) <= (isEven() ? wall - 1 : wall);
    }

    /** Whether a tree has room here; right at the wall it wouldn't grow. */
    boolean isForTree(int place) {
        int[] first = FIRST_TREE[this.size - 1];
        return out(place) % TREES == first[0] && along(place) % TREES == first[1] && !isNear(place, 1);
    }

    boolean isFreeRow(int place) {
        return out(place) % 2 == 1;
    }
}
