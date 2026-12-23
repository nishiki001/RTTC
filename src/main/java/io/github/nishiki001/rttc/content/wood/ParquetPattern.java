package io.github.nishiki001.rttc.content.wood;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** How the two kinds of planks share a face. The models are made of this. */
public enum ParquetPattern {
    CHECKERED(false, (x, y) -> (x / 8 + y / 8) % 2 == 0),
    TILED(false, (x, y) -> (x / 4 + y / 4) % 2 == 0),
    STRIPED(false, (x, y) -> y / 4 % 2 == 0),
    WOVEN(true, (x, y) -> (x / 8 + y / 8) % 2 == 0),
    HERRINGBONE(true, (x, y) -> Math.floorMod(x / 4 - y / 4, 4) < 2),
    ZIGZAG(false, (x, y) -> (x + y / 4 % 2 * 4) / 8 % 2 == 0),
    FRAMED(false, (x, y) -> Math.min(Math.min(x, 15 - x), Math.min(y, 15 - y)) >= 2),
    LATTICE(false, (x, y) -> x % 8 >= 2 && y % 8 >= 2),
    DIAMOND(false, (x, y) -> Math.abs(x / 2 * 2 - 7) + Math.abs(y / 2 * 2 - 7) > 8),
    CROSS(true, (x, y) -> Math.abs(2 * x - 15) > 3 && Math.abs(2 * y - 15) > 3),
    INLAID(false, (x, y) -> !(Math.abs(2 * x - 15) <= 3 && Math.abs(2 * y - 15) <= 3 || Math.abs(2 * x - 15) >= 13 && Math.abs(2 * y - 15) >= 13)),
    PINWHEEL(true, (x, y) -> x < 10 && y < 6 || x >= 6 && y >= 10 || x >= 6 && x < 10 && y >= 6);

    public static final int SIZE = 16;

    /** A part of a face, in pixels of its texture. */
    public record Rectangle(int x1, int y1, int x2, int y2) {}

    private interface Mask {
        boolean isFirst(int x, int y);
    }

    /** Whether the second kind lies across the first one. */
    public final boolean across;
    private final Mask mask;

    ParquetPattern(boolean across, Mask mask) {
        this.across = across;
        this.mask = mask;
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT) + "_parquet";
    }

    /** Where the first or second kind is, in as few pieces as a simple search finds. */
    public List<Rectangle> parts(boolean first) {
        boolean[][] done = new boolean[SIZE][SIZE];
        List<Rectangle> found = new ArrayList<>();
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                if (!isFree(done, x, y, first)) {
                    continue;
                }
                int right = x, bottom = y + 1;
                while (right < SIZE && isFree(done, right, y, first)) {
                    right++;
                }
                while (bottom < SIZE && isRowFree(done, x, right, bottom, first)) {
                    bottom++;
                }
                for (int row = y; row < bottom; row++) {
                    for (int column = x; column < right; column++) {
                        done[row][column] = true;
                    }
                }
                found.add(new Rectangle(x, y, right, bottom));
            }
        }
        return found;
    }

    private boolean isFree(boolean[][] done, int x, int y, boolean first) {
        return !done[y][x] && this.mask.isFirst(x, y) == first;
    }

    private boolean isRowFree(boolean[][] done, int from, int to, int y, boolean first) {
        for (int x = from; x < to; x++) {
            if (!isFree(done, x, y, first)) {
                return false;
            }
        }
        return true;
    }
}
