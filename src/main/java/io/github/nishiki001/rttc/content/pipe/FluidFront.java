package io.github.nishiki001.rttc.content.pipe;

import it.unimi.dsi.fastutil.longs.Long2LongMap;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;

/**
 * How far a liquid has run along a line since somebody began to push. Pipes hold nothing, so nothing can get lost in them; it only takes a while until the first of it is at the other end. Whoever pushes
 * tries again and again, and that is what keeps the line full. When nobody has for a while, it is empty.
 */
final class FluidFront {
    /** Runs empty after so many ticks. */
    static final int DRY = 100;
    /** When it is at each pipe. */
    private final Long2LongMap times = new Long2LongOpenHashMap();
    private long lastPush = Long.MIN_VALUE;

    FluidFront() {
        this.times.defaultReturnValue(Long.MAX_VALUE);
    }

    /** Somebody pushes, or tries to. */
    void push(long now) {
        if (!isPushed(now)) {
            this.times.clear();
        }
        this.lastPush = now;
    }

    boolean isPushed(long now) {
        return this.lastPush != Long.MIN_VALUE && now >= this.lastPush && now - this.lastPush <= DRY;
    }

    boolean isAt(long pipe, long now) {
        return this.times.get(pipe) <= now;
    }

    /** Returns whether that is sooner than before. */
    boolean arrives(long pipe, long time) {
        boolean sooner = time < this.times.get(pipe);
        if (sooner) {
            this.times.put(pipe, time);
        }
        return sooner;
    }

    long time(long pipe) {
        return this.times.get(pipe);
    }
}
