package io.github.nishiki001.rttc.content.rail;

import it.unimi.dsi.fastutil.longs.Long2LongMap;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import java.util.Arrays;
import java.util.function.LongConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * Where trains have driven in a level, for the {@link MapBoardBlock}. Nobody ever looks for rails: each train notes the square it is in, and a square
 * where none has been for a long time is forgotten, so torn up tracks vanish by themselves.
 */
final class Tracks extends SavedData {
    /** Side of a square in blocks. More than a train goes in a tick, so there are no gaps. */
    static final int SQUARE = 4;
    /** In ticks: 20 days of the game, and how exactly it is noted. */
    static final long FORGET = 480000;
    private static final long EXACT = 1200;
    private static final String FILE = "rttc_tracks";
    private static final Factory<Tracks> FACTORY = new Factory<>(Tracks::new, Tracks::load);

    /** The last time for each square. Its x and z are packed like those of a chunk. */
    private final Long2LongMap squares = new Long2LongOpenHashMap();

    static Tracks of(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(FACTORY, FILE);
    }

    static long square(BlockPos pos) {
        return ChunkPos.asLong(Math.floorDiv(pos.getX(), SQUARE), Math.floorDiv(pos.getZ(), SQUARE));
    }

    void drives(long square, long now) {
        if (!this.squares.containsKey(square) || now - this.squares.get(square) > EXACT) {
            this.squares.put(square, now);
            setDirty();
        }
    }

    void forEach(long now, LongConsumer square) {
        if (this.squares.values().removeIf(last -> now - last > FORGET)) {
            setDirty();
        }
        this.squares.keySet().forEach(square);
    }

    boolean isEmpty() {
        return this.squares.isEmpty();
    }

    private static Tracks load(CompoundTag tag, HolderLookup.Provider registries) {
        Tracks tracks = new Tracks();
        long[] squares = tag.getLongArray("squares"), times = tag.getLongArray("times");
        for (int i = 0; i < Math.min(squares.length, times.length); i++) {
            tracks.squares.put(squares[i], times[i]);
        }
        return tracks;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        long[] squares = this.squares.keySet().toLongArray();
        tag.putLongArray("squares", squares);
        tag.putLongArray("times", Arrays.stream(squares).map(this.squares::get).toArray());
        return tag;
    }
}
