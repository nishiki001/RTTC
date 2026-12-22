package io.github.nishiki001.rttc.kinetic;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * A block that power goes through: shafts and gearboxes, and the machines at their ends. Two neighbours are connected if both say
 * so. Implementations must call {@link KineticNetworks#onPlace} and {@link KineticNetworks#onRemove}; machines have a block entity
 * that is a {@link KineticMachine}.
 */
public interface KineticPart {
    /** Set by the network on every part that has it, while there is power. For animated textures. */
    BooleanProperty TURNING = BooleanProperty.create("turning");

    /** On sources with a visible direction, next to HORIZONTAL_AXIS: which way it turns. Set by the network, the same for all that lie along one axis. */
    BooleanProperty REVERSED = BooleanProperty.create("reversed");

    boolean connects(BlockState state, Direction side);

    /** The most power it takes, in Nm. Machines take any. */
    default int limit() {
        return Integer.MAX_VALUE;
    }
}
