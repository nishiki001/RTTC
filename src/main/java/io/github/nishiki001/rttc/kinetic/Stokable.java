package io.github.nishiki001.rttc.kinetic;

import net.minecraft.core.BlockPos;

/** The block entity of a fire that bellows can blow at, usually a multiblock's controller. */
public interface Stokable {
    /** Whether bellows pointing at this block reach the fire. May look at the shape, so bellows only ask now and then. */
    boolean takesAirAt(BlockPos wall);

    /** Whether it burns right now. Bellows need no power otherwise. */
    boolean isBurning();

    /** Every tick from each of the bellows; strength is 1 at full power. */
    void blow(float strength);
}
