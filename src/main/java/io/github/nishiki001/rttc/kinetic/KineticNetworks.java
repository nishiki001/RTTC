package io.github.nishiki001.rttc.kinetic;

import io.github.nishiki001.rttc.registry.ModAttachments;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.HashSet;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/**
 * All networks of one level, kept with the level but not saved: the blocks are the truth. A network is found when somebody asks for
 * it, and dropped when a part next to it changes or one of its chunks comes or goes. Whatever belonged to a dropped network is
 * looked at once more at the end of the tick, so that cut-off shafts stop turning. If nothing changes, nothing runs.
 */
public final class KineticNetworks {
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

    private final ServerLevel level;
    private final Long2ObjectMap<KineticNetwork> byPart = new Long2ObjectOpenHashMap<>();
    private final Long2ObjectMap<Set<KineticNetwork>> byChunk = new Long2ObjectOpenHashMap<>();
    /** Kept here and not in the network, or a flickering clutch nearby would save the shaft by renewing its network. */
    private final Long2ObjectMap<Strained> strained = new Long2ObjectOpenHashMap<>();
    private LongSet changed = new LongOpenHashSet();

    /** Only through the attachment. */
    public KineticNetworks(ServerLevel level) {
        this.level = level;
    }

    /** The network of the part at this place, or null if there is none. */
    @Nullable
    public static KineticNetwork at(ServerLevel level, BlockPos pos) {
        return level.getData(ModAttachments.KINETIC_NETWORKS).find(pos);
    }

    @Nullable
    private KineticNetwork find(BlockPos pos) {
        KineticNetwork network = this.byPart.get(pos.asLong());
        if (network != null) {
            return network;
        }
        LevelChunk chunk = loadedChunk(this.level, pos);
        if (chunk == null || !(chunk.getBlockState(pos).getBlock() instanceof KineticPart)) {
            return null;
        }
        KineticNetwork found = new KineticNetwork(this, this.level, pos);
        found.parts.forEach(p -> this.byPart.put(p, found));
        found.chunks.forEach(c -> this.byChunk.computeIfAbsent(c, k -> new HashSet<>()).add(found));
        return found;
    }

    void drop(KineticNetwork network) {
        network.valid = false;
        network.parts.forEach(p -> this.byPart.remove(p, network));
        network.chunks.forEach(c -> {
            Set<KineticNetwork> there = this.byChunk.get(c);
            if (there != null && there.remove(network) && there.isEmpty()) {
                this.byChunk.remove(c);
            }
        });
        this.changed.addAll(network.parts);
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

    private void changed(BlockPos pos) {
        this.changed.add(pos.asLong());
        dropAt(pos);
        for (Direction side : Direction.values()) {
            dropAt(pos.relative(side));
        }
    }

    private void dropAt(BlockPos pos) {
        KineticNetwork network = this.byPart.get(pos.asLong());
        if (network != null) {
            drop(network);
        }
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

    public static void onChunkLoad(ChunkEvent.Load event) {
        onChunk(event);
    }

    public static void onChunkUnload(ChunkEvent.Unload event) {
        onChunk(event);
    }

    private static void onChunk(ChunkEvent event) {
        if (event.getLevel() instanceof ServerLevel level) {
            level.getExistingData(ModAttachments.KINETIC_NETWORKS).ifPresent(networks -> {
                Set<KineticNetwork> there = networks.byChunk.get(event.getChunk().getPos().toLong());
                if (there != null) {
                    Set.copyOf(there).forEach(networks::drop);
                }
            });
        }
    }

    /** Never loads anything; null if it isn't loaded. */
    @Nullable
    public static LevelChunk loadedChunk(ServerLevel level, BlockPos pos) {
        return level.getChunkSource().getChunkNow(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()));
    }
}
