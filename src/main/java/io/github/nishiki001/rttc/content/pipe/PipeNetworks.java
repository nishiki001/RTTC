package io.github.nishiki001.rttc.content.pipe;

import io.github.nishiki001.rttc.network.BlockNetworks;
import io.github.nishiki001.rttc.registry.ModAttachments;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

/** All item pipes of a level. Only found where something with an address is on its way, or a {@link StationPipeBlock} asks. */
public final class PipeNetworks extends BlockNetworks<PipeNetwork> {
    /** Only through the attachment. */
    public PipeNetworks(ServerLevel level) {
        super(level);
    }

    /** The network of the pipe at this place, or null if there is none. */
    @Nullable
    static PipeNetwork at(ServerLevel level, BlockPos pos) {
        PipeNetworks all = level.getData(ModAttachments.PIPE_NETWORKS);
        PipeNetwork network = all.find(pos);
        return network == null || network.isUsable() ? network : all.find(pos);
    }

    @Override
    protected PipeNetwork create() {
        return new PipeNetwork(this, this.level);
    }

    @Override
    protected boolean isPart(BlockState state) {
        return state.getBlock() instanceof ItemPipeBlock;
    }
}
