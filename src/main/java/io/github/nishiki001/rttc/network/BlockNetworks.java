package io.github.nishiki001.rttc.network;

import io.github.nishiki001.rttc.registry.ModAttachments;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.event.level.ChunkEvent;
import org.jetbrains.annotations.Nullable;

/**
 * All networks of one kind in a level: shafts, pipes, cables, redstone cables, solar panels. A network is found when somebody asks for it, and forgotten when a block or a
 * chunk of it changes. Not saved. Never loads anything.
 */
public abstract class BlockNetworks<N extends BlockNetwork> {
    protected final ServerLevel level;
    private final Long2ObjectMap<N> byPart = new Long2ObjectOpenHashMap<>();
    private final Long2ObjectMap<Set<BlockNetwork>> byChunk = new Long2ObjectOpenHashMap<>();

    protected BlockNetworks(ServerLevel level) {
        this.level = level;
    }

    /** A new, empty one. */
    protected abstract N create();

    protected abstract boolean isPart(BlockState state);

    /** Called for every network that is forgotten. */
    protected void dropped(BlockNetwork network) {}

    /** The network of the part at this place, or null if there is none. */
    @Nullable
    public final N find(BlockPos pos) {
        N network = this.byPart.get(pos.asLong());
        if (network != null) {
            return network;
        }
        LevelChunk chunk = loadedChunk(this.level, pos);
        if (chunk == null || !isPart(chunk.getBlockState(pos))) {
            return null;
        }
        N found = create();
        found.find(pos);
        found.parts.forEach(p -> this.byPart.put(p, found));
        found.chunks.forEach(c -> this.byChunk.computeIfAbsent(c, k -> new HashSet<>()).add(found));
        return found;
    }

    final void drop(BlockNetwork network) {
        network.valid = false;
        network.parts.forEach(p -> this.byPart.remove(p, network));
        network.chunks.forEach(c -> {
            Set<BlockNetwork> there = this.byChunk.get(c);
            if (there != null && there.remove(network) && there.isEmpty()) {
                this.byChunk.remove(c);
            } else if (there != null && network.isTooLong()) { // others may be parts of the same line, which could be short enough now
                List.copyOf(there).stream().filter(n -> n.valid && n.isTooLong()).forEach(this::drop);
            }
        });
        dropped(network);
    }

    /** A part was placed, removed or connects differently now. */
    public void changed(BlockPos pos) {
        dropAt(pos);
        for (Direction side : Direction.values()) {
            dropAt(pos.relative(side));
        }
        changedFar(pos);
    }

    /** For kinds with {@link BlockNetwork#farParts} at fixed places: they have to be dropped as well. */
    protected void changedFar(BlockPos pos) {}

    protected final void dropAt(BlockPos pos) {
        N network = this.byPart.get(pos.asLong());
        if (network != null) {
            drop(network);
        }
    }

    public static void onChunkLoad(ChunkEvent.Load event) {
        onChunk(event);
    }

    public static void onChunkUnload(ChunkEvent.Unload event) {
        onChunk(event);
    }

    private static void onChunk(ChunkEvent event) {
        if (event.getLevel() instanceof ServerLevel level) {
            long chunk = event.getChunk().getPos().toLong();
            level.getExistingData(ModAttachments.KINETIC_NETWORKS).ifPresent(networks -> dropIn(networks, chunk));
            level.getExistingData(ModAttachments.ELECTRIC_NETWORKS).ifPresent(networks -> dropIn(networks, chunk));
            level.getExistingData(ModAttachments.SIGNAL_NETWORKS).ifPresent(networks -> dropIn(networks, chunk));
            level.getExistingData(ModAttachments.FLUID_NETWORKS).ifPresent(networks -> dropIn(networks, chunk));
            level.getExistingData(ModAttachments.PIPE_NETWORKS).ifPresent(networks -> dropIn(networks, chunk));
            level.getExistingData(ModAttachments.SOLAR_FIELDS).ifPresent(networks -> dropIn(networks, chunk));
        }
    }

    private static void dropIn(BlockNetworks<?> networks, long chunk) {
        Set<BlockNetwork> there = networks.byChunk.get(chunk);
        if (there != null) {
            Set.copyOf(there).forEach(networks::drop);
        }
    }

    /** Never loads anything; null if it isn't loaded. */
    @Nullable
    public static LevelChunk loadedChunk(ServerLevel level, BlockPos pos) {
        return level.getChunkSource().getChunkNow(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()));
    }
}
