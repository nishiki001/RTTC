package io.github.nishiki001.rttc.content.steam;

import io.github.nishiki001.rttc.content.gauge.Reading;
import io.github.nishiki001.rttc.kinetic.KineticNetworks;
import io.github.nishiki001.rttc.machine.Described;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jetbrains.annotations.Nullable;

/** A block entity that gives steam to every machine that touches it, without a pipe. */
public interface SteamSource extends Reading.Source, Described {
    /** Whether it has steam to give. Once empty, it first has to build up pressure again, or too many users would only make it stutter. */
    boolean hasPressure();

    /** One tick's worth for one user. */
    boolean takeSteam();

    /** Whether touching it is enough. */
    default boolean servesNeighbours() {
        return true;
    }

    /** The one at this place, or null, also if it is so far away that it stands still; never loads anything. */
    @Nullable
    static SteamSource at(ServerLevel level, BlockPos pos) {
        LevelChunk chunk = KineticNetworks.loadedChunk(level, pos);
        return chunk != null && level.shouldTickBlocksAt(pos) && chunk.getBlockEntity(pos) instanceof SteamSource source && source.servesNeighbours() ? source : null;
    }
}
