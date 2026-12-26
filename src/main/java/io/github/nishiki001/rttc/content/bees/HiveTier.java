package io.github.nishiki001.rttc.content.bees;

import java.util.Arrays;

/** Homes for bees: how many swarms and frames go in, how many stacks of combs, and how many flowers' visits a comb takes. */
public enum HiveTier {
    BEEHOUSE(1, 0, 48, 5, 2, 1, 2), APIARY(1, 1, 36, 5, 2, 2, 3), BEE_TOWER(2, 3, 36, 5, 2, 2, 3, 2), GRAND_APIARY(4, 6, 45, 8, 4, 3, 4, 3);

    public final int swarms, frames, outputs, effort;
    /** How far bees fly to flowers and to other hives. */
    public final int range, upAndDown;
    /** How many slots for combs are in each row on the screen, where they look like a comb themselves. */
    final int[] rows;

    HiveTier(int swarms, int frames, int effort, int range, int upAndDown, int... rows) {
        this.swarms = swarms;
        this.frames = frames;
        this.effort = effort;
        this.range = range;
        this.upAndDown = upAndDown;
        this.rows = rows;
        this.outputs = Arrays.stream(rows).sum();
    }

    /** Of what goes in; the combs come after that. */
    public int inputs() {
        return this.swarms + this.frames;
    }
}
