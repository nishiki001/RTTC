package io.github.nishiki001.rttc.content.redstone;

import io.github.nishiki001.rttc.network.SettlingNetworks;
import io.github.nishiki001.rttc.registry.ModAttachments;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

/** All redstone cables of a level. */
public final class SignalNetworks extends SettlingNetworks<SignalNetwork> {
    /** While cables look at what is around them, they give no signal themselves, or they would keep each other on. */
    boolean listening;

    /** Only through the attachment. */
    public SignalNetworks(ServerLevel level) {
        super(level);
    }

    /** The network of the cable at this place, or null if there is none. */
    @Nullable
    static SignalNetwork at(ServerLevel level, BlockPos pos) {
        return level.getData(ModAttachments.SIGNAL_NETWORKS).find(pos);
    }

    @Override
    protected SignalNetwork create() {
        return new SignalNetwork(this, this.level);
    }

    @Override
    protected boolean isPart(BlockState state) {
        return state.getBlock() instanceof RedstoneCableBlock;
    }

    @Override
    protected void settle(SignalNetwork network) {
        network.settle();
    }
}
