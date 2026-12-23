package io.github.nishiki001.rttc.content.bees;

/** Homes for bees: how many swarms and frames go in, how many stacks of combs, and how many flowers' visits a comb takes. */
public enum HiveTier {
    BEEHOUSE(1, 0, 3, 24), APIARY(1, 1, 6, 18), BEE_TOWER(2, 3, 9, 18);

    public final int swarms, frames, outputs, effort;

    HiveTier(int swarms, int frames, int outputs, int effort) {
        this.swarms = swarms;
        this.frames = frames;
        this.outputs = outputs;
        this.effort = effort;
    }

    /** Of what goes in; the combs come after that. */
    public int inputs() {
        return this.swarms + this.frames;
    }
}
