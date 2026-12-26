package io.github.nishiki001.rttc.kinetic;

import java.util.List;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/**
 * A block that power goes through: shafts and gearboxes, and the machines at their ends. Two neighbours are connected if both say
 * so. Implementations must call {@link KineticNetworks#onPlace} and {@link KineticNetworks#onRemove}; machines have a block entity
 * that is a {@link KineticMachine}.
 */
public interface KineticPart {
    /** Set by the network on every part that has it, while there is power. For animated textures. */
    BooleanProperty TURNING = BooleanProperty.create("turning");

    /** On parts with a visible direction, next to an axis: which way it turns. East and south are forwards. Set by the network, the same for all that lie along one axis. */
    BooleanProperty REVERSED = BooleanProperty.create("reversed");

    /** On parts whose look or work on the client depends on it: how fast it turns, in rad/s. Set by the network, and kept while it stands still. */
    IntegerProperty SPEED = IntegerProperty.create("speed", 1, 4);

    boolean connects(BlockState state, Direction side);

    /** The most power it takes, in Nm. Machines take any. */
    default int limit() {
        return Integer.MAX_VALUE;
    }

    /** Other parts that it is connected with although they don't touch, which must say the same. loaded gives null for what isn't loaded; such places count as well. */
    default List<BlockPos> farParts(BlockPos pos, BlockState state, Function<BlockPos, BlockState> loaded) {
        return List.of();
    }

    /** For blocks with {@link #farParts}: whether both states have them at the same places. */
    default boolean linksLike(BlockState state, BlockState other) {
        return true;
    }

    /** Power it takes just to turn, in Nm. For parts without a block entity; machines say what they need themselves. */
    default int load() {
        return 0;
    }
}
