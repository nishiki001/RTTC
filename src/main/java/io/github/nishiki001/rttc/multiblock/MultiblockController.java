package io.github.nishiki001.rttc.multiblock;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

/** For the controller's block class. JEI finds multiblocks through this, so a new one gets its page by itself. */
public interface MultiblockController {
    /** The JEI page has room for this many kinds of block besides the controller. */
    int MAX_MATERIALS = 9;

    /** The smallest one, if there are several sizes. */
    MultiblockPattern multiblock();

    /** All of the sizes, the smallest first. */
    default List<MultiblockPattern> sizes() {
        return List.of(multiblock());
    }

    /** Those that get a page in JEI and a blueprint: all of them, unless there are so many that a few examples say more. */
    default List<MultiblockPattern> shown() {
        return sizes();
    }

    /** Whether any of the sizes is there. */
    default MultiblockPattern.Status status(Level level, BlockPos pos, Direction facing) {
        MultiblockPattern.Status best = MultiblockPattern.Status.INCOMPLETE;
        for (MultiblockPattern size : sizes()) {
            MultiblockPattern.Status status = size.status(level, pos, facing);
            if (status == MultiblockPattern.Status.FORMED) {
                return status;
            }
            best = status == MultiblockPattern.Status.UNLOADED ? status : best;
        }
        return best;
    }

    /** The size that somebody seems to be building. */
    default MultiblockPattern closest(Level level, BlockPos pos, Direction facing) {
        return closest(sizes(), level, pos, facing);
    }

    default MultiblockPattern closest(List<MultiblockPattern> sizes, Level level, BlockPos pos, Direction facing) {
        MultiblockPattern closest = sizes.getFirst();
        double most = sizes.size() == 1 ? 1 : closest.progress(level, pos, facing);
        for (MultiblockPattern size : sizes.subList(1, sizes.size())) {
            double progress = size.progress(level, pos, facing);
            if (progress > most) {
                most = progress;
                closest = size;
            }
        }
        return closest;
    }
}
