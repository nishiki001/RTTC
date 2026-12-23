package io.github.nishiki001.rttc.multiblock;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

/** For a controller with several sizes: which one stands there. It remembers the last one, so usually only that is looked at. */
public final class MultiblockSizes {
    private final List<MultiblockPattern> sizes;
    private int current;

    public MultiblockSizes(List<MultiblockPattern> sizes) {
        this.sizes = sizes;
    }

    /** Changes {@link #current} if another size is whole. An incomplete one stays what it was. */
    public MultiblockPattern.Status look(Level level, BlockPos pos, Direction facing) {
        MultiblockPattern.Status status = pattern().status(level, pos, facing);
        for (int i = 0; i < this.sizes.size() && status == MultiblockPattern.Status.INCOMPLETE; i++) {
            if (i != this.current && this.sizes.get(i).status(level, pos, facing) == MultiblockPattern.Status.FORMED) {
                this.current = i;
                return MultiblockPattern.Status.FORMED;
            }
        }
        return status;
    }

    public int current() {
        return this.current;
    }

    public void setCurrent(int current) {
        this.current = Mth.clamp(current, 0, this.sizes.size() - 1);
    }

    public MultiblockPattern pattern() {
        return this.sizes.get(this.current);
    }
}
