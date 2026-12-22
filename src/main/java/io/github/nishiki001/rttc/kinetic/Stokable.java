package io.github.nishiki001.rttc.kinetic;

import net.minecraft.core.BlockPos;

/** The block entity of a fire that bellows can blow at, usually a multiblock's controller. */
public interface Stokable {
    /** Whether an air hatch here leads to the fire. May look at the shape, so bellows only ask now and then. */
    boolean takesAirAt(BlockPos hatch);

    /** Whether it burns right now. Bellows need no power otherwise. */
    boolean isBurning();

    /** How fast bellows must turn to reach it with enough air, in rad/s. */
    default int airSpeed() {
        return 1;
    }

    /** Every tick from each of the bellows. */
    void blow();

    /** Every tick from each steam blower, which is much stronger. */
    void blast();
}
