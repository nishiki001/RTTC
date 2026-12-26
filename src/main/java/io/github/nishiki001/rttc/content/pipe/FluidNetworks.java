package io.github.nishiki001.rttc.content.pipe;

import io.github.nishiki001.rttc.network.BlockNetworks;
import io.github.nishiki001.rttc.registry.ModAttachments;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** All fluid pipes of a level. */
public final class FluidNetworks extends BlockNetworks<FluidNetwork> {
    /** Only through the attachment. */
    public FluidNetworks(ServerLevel level) {
        super(level);
    }

    /** The network of the pipe at this place, or null if there is none. */
    @Nullable
    static FluidNetwork at(ServerLevel level, BlockPos pos) {
        return level.getData(ModAttachments.FLUID_NETWORKS).find(pos);
    }

    /** Whether something that is pushed into the pipe at this place hasn't reached the ends of the line yet. */
    public static boolean isFilling(ServerLevel level, BlockPos pos) {
        FluidNetwork network = at(level, pos);
        return network != null && network.isFilling();
    }

    @Override
    protected FluidNetwork create() {
        return new FluidNetwork(this, this.level);
    }

    @Override
    protected boolean isPart(BlockState state) {
        return state.getBlock() instanceof FluidPipeBlock;
    }
}
