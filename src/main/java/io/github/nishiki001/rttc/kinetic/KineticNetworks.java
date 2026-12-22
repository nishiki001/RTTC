package io.github.nishiki001.rttc.kinetic;

import io.github.nishiki001.rttc.network.BlockNetwork;
import io.github.nishiki001.rttc.network.BlockNetworks;
import io.github.nishiki001.rttc.registry.ModAttachments;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/**
 * All networks of one level, kept with the level but not saved: the blocks are the truth. A network is found when somebody asks for
 * it, and dropped when a part next to it changes or one of its chunks comes or goes. Whatever belonged to a dropped network is
 * looked at once more at the end of the tick, so that cut-off shafts stop turning. If nothing changes, nothing runs.
 */
public final class KineticNetworks extends BlockNetworks<KineticNetwork> {
    /** Ticks of too much power until a part breaks. */
    public static final int BREAKS_AFTER = 100;
    private static final int CREAK_INTERVAL = 20;
    /** Networks update at least this often while they have power. */
    private static final int LONGEST_UPDATE = 10;

    enum Strain {
        HOLDS, CREAKS, BREAKS
    }

    private static final class Strained {
        private int ticks;
        private long last, lastCreak = Long.MIN_VALUE / 2;
    }

    /** Kept here and not in the network, or a flickering clutch nearby would save the shaft by renewing its network. */
    private final Long2ObjectMap<Strained> strained = new Long2ObjectOpenHashMap<>();
    private LongSet changed = new LongOpenHashSet();

    /** Only through the attachment. */
    public KineticNetworks(ServerLevel level) {
        super(level);
    }

    /** The network of the part at this place, or null if there is none. */
    @Nullable
    public static KineticNetwork at(ServerLevel level, BlockPos pos) {
        return level.getData(ModAttachments.KINETIC_NETWORKS).find(pos);
    }

    @Override
    protected KineticNetwork create() {
        return new KineticNetwork(this, this.level);
    }

    @Override
    protected boolean isPart(BlockState state) {
        return state.getBlock() instanceof KineticPart;
    }

    @Override
    protected void dropped(BlockNetwork network) {
        this.changed.addAll(((KineticNetwork) network).parts());
    }

    /** A part that gets too much power right now. It recovers as fast as it wears. */
    Strain strain(BlockPos pos, long now) {
        Strained part = this.strained.get(pos.asLong());
        if (part == null) {
            this.strained.values().removeIf(s -> now - s.last > BREAKS_AFTER + LONGEST_UPDATE); // recovered long ago
            part = new Strained();
            this.strained.put(pos.asLong(), part);
        } else {
            long passed = now - part.last;
            part.ticks = (int) (passed <= LONGEST_UPDATE ? part.ticks + passed : Math.max(0, part.ticks - passed));
        }
        part.last = now;
        if (part.ticks >= BREAKS_AFTER) {
            this.strained.remove(pos.asLong());
            return Strain.BREAKS;
        }
        if (now - part.lastCreak < CREAK_INTERVAL) {
            return Strain.HOLDS;
        }
        part.lastCreak = now;
        return Strain.CREAKS;
    }

    @Override
    public void changed(BlockPos pos) {
        this.changed.add(pos.asLong());
        super.changed(pos);
    }

    /** For {@link KineticPart} blocks. */
    public static void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState) {
        if (level instanceof ServerLevel server && !connectsLike(state, oldState)) {
            server.getData(ModAttachments.KINETIC_NETWORKS).changed(pos);
        }
    }

    /** For {@link KineticPart} blocks. */
    public static void onRemove(Level level, BlockPos pos, BlockState newState) {
        if (level instanceof ServerLevel server && !(newState.getBlock() instanceof KineticPart)) { // else onPlace does it
            server.getData(ModAttachments.KINETIC_NETWORKS).changed(pos);
        }
    }

    private static boolean connectsLike(BlockState state, BlockState oldState) {
        if (state.getBlock() != oldState.getBlock()) {
            return false;
        }
        for (Direction side : Direction.values()) {
            if (((KineticPart) state.getBlock()).connects(state, side) != ((KineticPart) state.getBlock()).connects(oldState, side)) {
                return false;
            }
        }
        return true;
    }

    public static void onLevelTick(LevelTickEvent.Post event) {
        if (event.getLevel() instanceof ServerLevel level) {
            level.getExistingData(ModAttachments.KINETIC_NETWORKS).ifPresent(KineticNetworks::settle);
        }
    }

    private void settle() {
        if (this.changed.isEmpty()) {
            return;
        }
        LongSet places = this.changed;
        this.changed = new LongOpenHashSet();
        places.forEach(p -> {
            KineticNetwork network = find(BlockPos.of(p));
            if (network != null) {
                network.update();
            }
        });
    }
}
