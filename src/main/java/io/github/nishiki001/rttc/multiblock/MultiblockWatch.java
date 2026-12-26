package io.github.nishiki001.rttc.multiblock;

import java.util.List;
import it.unimi.dsi.fastutil.HashCommon;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

/**
 * Lets a running machine know whether its shape is still there. It looks again once a second, and machines are spread over
 * the ticks so they don't all look at once. Nothing is looked at until a machine asks. Each controller's block entity has its own.
 */
public final class MultiblockWatch {
    private static final int INTERVAL = 20;
    private final MultiblockSizes sizes;
    private final Runnable formed;
    private MultiblockPattern.Status last; // null until the first look, for example after loading

    public MultiblockWatch(MultiblockPattern pattern) {
        this(pattern, () -> {});
    }

    /** formed runs after each look that found all of it: for machines that count what is in their walls. */
    public MultiblockWatch(MultiblockPattern pattern, Runnable formed) {
        this(new MultiblockSizes(List.of(pattern)), formed);
    }

    /** For one with several sizes: afterwards they know which one stands there. */
    public MultiblockWatch(MultiblockSizes sizes, Runnable formed) {
        this.sizes = sizes;
        this.formed = formed;
    }

    /** Looks right now: before opening or starting a machine. */
    public MultiblockPattern.Status now(Level level, BlockPos pos, Direction facing) {
        this.last = this.sizes.look(level, pos, facing);
        if (this.last == MultiblockPattern.Status.FORMED) {
            this.formed.run();
        }
        return this.last;
    }

    /** Call every tick while the machine runs. Up to a second old. */
    public MultiblockPattern.Status whileRunning(Level level, BlockPos pos, Direction facing) {
        boolean due = Math.floorMod(level.getGameTime() + HashCommon.mix(pos.asLong()), INTERVAL) == 0;
        return this.last == null || due ? now(level, pos, facing) : this.last;
    }
}
