package io.github.nishiki001.rttc.kinetic;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

/** Connects all six sides: corners, splits and crossings. */
public class GearboxBlock extends TransmissionBlock {
    public GearboxBlock(KineticMaterial material) {
        super(material);
    }

    @Override
    public boolean connects(BlockState state, Direction side) {
        return true;
    }
}
