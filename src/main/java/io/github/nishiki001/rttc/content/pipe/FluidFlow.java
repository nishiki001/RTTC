package io.github.nishiki001.rttc.content.pipe;

/** How much may still go through. Pumps and boilers push now and then and not every tick, so what isn't used is kept for a second. */
final class FluidFlow {
    private static final int KEPT = 20;
    private int perTick = Integer.MAX_VALUE, left;
    private long last = Long.MIN_VALUE;

    /** The smallest one counts. */
    void limit(int perTick) {
        this.perTick = Math.min(this.perTick, perTick);
    }

    /** In mB a tick, or {@link Integer#MAX_VALUE} without a limit. */
    int perTick() {
        return this.perTick;
    }

    int left(long now) {
        if (this.perTick == Integer.MAX_VALUE) {
            return this.perTick;
        }
        if (this.last != now) {
            long ticks = this.last == Long.MIN_VALUE || now < this.last ? KEPT : Math.min(KEPT, now - this.last);
            this.left = (int) Math.min((long) KEPT * this.perTick, this.left + ticks * this.perTick);
            this.last = now;
        }
        return this.left;
    }

    void use(int amount) {
        this.left -= amount;
    }
}
