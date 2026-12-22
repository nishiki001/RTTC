package io.github.nishiki001.rttc.multiblock;

/** For the controller's block class. JEI finds multiblocks through this, so a new one gets its page by itself. */
public interface MultiblockController {
    /** The JEI page has room for this many kinds of block besides the controller. */
    int MAX_MATERIALS = 9;

    MultiblockPattern multiblock();
}
