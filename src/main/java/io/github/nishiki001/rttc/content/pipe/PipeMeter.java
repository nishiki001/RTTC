package io.github.nishiki001.rttc.content.pipe;

/** How many items went through in about the last minute. A pipe only has one when somebody has looked at it. */
final class PipeMeter {
    /** A minute in slices of 10 seconds, so that nothing has to tick. */
    private static final int SLICES = 6, SLICE = 200;

    private final int[] counts = new int[SLICES];
    private long slice;

    private void turn(long time) {
        long now = time / SLICE;
        for (long i = Math.max(this.slice + 1, now - SLICES + 1); i <= now; i++) {
            this.counts[(int) (i % SLICES)] = 0;
        }
        this.slice = now;
    }

    void add(long time, int items) {
        turn(time);
        this.counts[(int) (this.slice % SLICES)] += items;
    }

    int minute(long time) {
        turn(time);
        int sum = 0;
        for (int count : this.counts) {
            sum += count;
        }
        return sum;
    }
}
