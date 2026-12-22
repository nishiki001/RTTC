package io.github.nishiki001.rttc.electric;

import io.github.nishiki001.rttc.network.BlockNetworks;
import io.github.nishiki001.rttc.registry.ModAttachments;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** All cables of a level. */
public final class ElectricNetworks extends BlockNetworks<ElectricNetwork> {
    /** Only through the attachment. */
    public ElectricNetworks(ServerLevel level) {
        super(level);
    }

    /** The network of the cable at this place, or null if there is none. */
    @Nullable
    public static ElectricNetwork at(ServerLevel level, BlockPos pos) {
        return level.getData(ModAttachments.ELECTRIC_NETWORKS).find(pos);
    }

    @Override
    protected ElectricNetwork create() {
        return new ElectricNetwork(this, this.level);
    }

    @Override
    protected boolean isPart(BlockState state) {
        return state.getBlock() instanceof CableBlock;
    }
}
