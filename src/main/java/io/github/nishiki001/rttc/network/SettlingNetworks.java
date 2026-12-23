package io.github.nishiki001.rttc.network;

import io.github.nishiki001.rttc.registry.ModAttachments;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/**
 * Networks that have an effect on the world by themselves. Whatever belonged to one that was forgotten, or was reported here, is looked at once more at the
 * end of the tick, so that what was cut off stops. If nothing changes, nothing runs.
 */
public abstract class SettlingNetworks<N extends BlockNetwork> extends BlockNetworks<N> {
    private LongSet changed = new LongOpenHashSet();

    protected SettlingNetworks(ServerLevel level) {
        super(level);
    }

    /** Something has changed around this network. Called once for each place that was reported, so it must be cheap if nothing is new. */
    protected abstract void settle(N network);

    /** The network of the part at this place is looked at when the tick ends. */
    public final void settleLater(BlockPos pos) {
        this.changed.add(pos.asLong());
    }

    @Override
    protected final void dropped(BlockNetwork network) {
        this.changed.addAll(network.parts);
    }

    @Override
    public final void changed(BlockPos pos) {
        settleLater(pos);
        super.changed(pos);
    }

    public static void onLevelTick(LevelTickEvent.Post event) {
        if (event.getLevel() instanceof ServerLevel level) {
            level.getExistingData(ModAttachments.KINETIC_NETWORKS).ifPresent(SettlingNetworks::settleAll);
            level.getExistingData(ModAttachments.SIGNAL_NETWORKS).ifPresent(SettlingNetworks::settleAll);
        }
    }

    private void settleAll() {
        if (this.changed.isEmpty()) {
            return;
        }
        LongSet places = this.changed;
        this.changed = new LongOpenHashSet();
        places.forEach(p -> {
            N network = find(BlockPos.of(p));
            if (network != null) {
                settle(network);
            }
        });
    }
}
