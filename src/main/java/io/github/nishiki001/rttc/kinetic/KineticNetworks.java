package io.github.nishiki001.rttc.kinetic;

import io.github.nishiki001.rttc.network.SettlingNetworks;
import io.github.nishiki001.rttc.registry.ModAttachments;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;

/**
 * All networks of one level, kept with the level but not saved: the blocks are the truth. A network is found when somebody asks for
 * it, and dropped when a part next to it changes or one of its chunks comes or goes. Cut-off shafts stop turning when the tick ends.
 */
public final class KineticNetworks extends SettlingNetworks<KineticNetwork> {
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
    protected void settle(KineticNetwork network) {
        network.update();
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

    /** Belts on a slope are connected diagonally, and shaft hatches with their controller. */
    @Override
    protected void changedFar(BlockPos pos) {
        BlockState state = loadedState(pos);
        if (state != null && state.getBlock() instanceof KineticPart part) {
            part.farParts(pos, state, this::loadedState).forEach(this::dropAt);
        }
        for (Direction side : Direction.Plane.HORIZONTAL) {
            dropAt(pos.relative(side).above());
            dropAt(pos.relative(side).below());
        }
    }

    @Nullable
    private BlockState loadedState(BlockPos pos) {
        LevelChunk chunk = loadedChunk(this.level, pos);
        return chunk == null ? null : chunk.getBlockState(pos);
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
        return ((KineticPart) state.getBlock()).linksLike(state, oldState);
    }
}
