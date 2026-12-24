package io.github.nishiki001.rttc.content.rail;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.Arrays;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * Where trains have driven in a level, for the {@link MapBoardBlock}. Nobody ever looks for rails: each train notes the square it is in and the one it came
 * from, and a square where none has been for a long time is forgotten, so torn up tracks vanish by themselves.
 */
final class Tracks extends SavedData {
    /** Side of a square in blocks. More than a train goes in a tick, so there are no gaps. */
    static final int SQUARE = 4;
    /** In ticks: 20 days of the game, and how exactly it is noted. */
    static final long FORGET = 480000;
    private static final long EXACT = 1200;
    /** For so long a colour surely stays, and at most twice as long. */
    private static final long SEASON = FORGET / 4;
    private static final int NUMBERS = 3;
    private static final String FILE = "rttc_tracks";
    private static final Factory<Tracks> FACTORY = new Factory<>(Tracks::new, Tracks::load);

    /** To a square next to it, once for both: east, southeast, south, southwest. */
    static final int[][] WAYS = {{1, 0}, {1, 1}, {0, 1}, {-1, 1}};

    private static final class Square {
        /** When a train was there last. */
        private long last;
        /** A bit for each of {@link #WAYS}. */
        private int links;
        /** A bit for each dye: the lines of this season and of the one before. */
        private int colors, before;

        private int lines() {
            return this.colors | this.before;
        }
    }

    interface Visitor {
        /** links has a bit for each of {@link #WAYS}, lines one for each dye. */
        void visit(int x, int z, int links, int lines);
    }

    /** Their x and z are packed like those of a chunk. */
    private final Long2ObjectMap<Square> squares = new Long2ObjectOpenHashMap<>();

    static Tracks of(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(FACTORY, FILE);
    }

    static long square(BlockPos pos) {
        return ChunkPos.asLong(Math.floorDiv(pos.getX(), SQUARE), Math.floorDiv(pos.getZ(), SQUARE));
    }

    /** A train on the line of this dye has come from another square, which may be anywhere. */
    void drives(long square, long from, int dye, long now) {
        Square here = this.squares.get(square);
        boolean changed = here == null;
        if (here == null) {
            here = new Square();
            here.last = now;
            this.squares.put(square, here);
        }
        if (now / SEASON != here.last / SEASON) {
            here.before = now / SEASON - here.last / SEASON == 1 ? here.colors : 0;
            here.colors = 0;
        }
        if (now - here.last > EXACT || (here.colors & 1 << dye) == 0) {
            here.last = now;
            here.colors |= 1 << dye;
            changed = true;
        }
        if (changed | link(square, from) | link(from, square)) {
            setDirty();
        }
    }

    /** Only if the second is one of the first one's {@link #WAYS}. Returns whether that is new. */
    private boolean link(long first, long second) {
        for (int i = 0; i < WAYS.length; i++) {
            if (second == ChunkPos.asLong(ChunkPos.getX(first) + WAYS[i][0], ChunkPos.getZ(first) + WAYS[i][1]) && this.squares.get(first) instanceof Square square && (square.links & 1 << i) == 0) {
                square.links |= 1 << i;
                return true;
            }
        }
        return false;
    }

    void forEach(long now, Visitor visitor) {
        if (this.squares.values().removeIf(square -> now - square.last > FORGET)) {
            setDirty();
        }
        this.squares.forEach((at, square) -> visitor.visit(ChunkPos.getX(at), ChunkPos.getZ(at), square.links, square.lines()));
    }

    boolean isEmpty() {
        return this.squares.isEmpty();
    }

    private static Tracks load(CompoundTag tag, HolderLookup.Provider registries) {
        Tracks tracks = new Tracks();
        long[] at = tag.getLongArray("at"), last = tag.getLongArray("last");
        int[] numbers = tag.getIntArray("numbers");
        for (int i = 0; i < Math.min(numbers.length / NUMBERS, Math.min(at.length, last.length)); i++) {
            Square square = new Square();
            square.last = last[i];
            square.links = numbers[i * NUMBERS];
            square.colors = numbers[i * NUMBERS + 1];
            square.before = numbers[i * NUMBERS + 2];
            tracks.squares.put(at[i], square);
        }
        return tracks;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        long[] at = this.squares.keySet().toLongArray();
        int[] numbers = new int[at.length * NUMBERS];
        for (int i = 0; i < at.length; i++) {
            Square square = this.squares.get(at[i]);
            numbers[i * NUMBERS] = square.links;
            numbers[i * NUMBERS + 1] = square.colors;
            numbers[i * NUMBERS + 2] = square.before;
        }
        tag.putLongArray("at", at);
        tag.putLongArray("last", Arrays.stream(at).map(square -> this.squares.get(square).last).toArray());
        tag.putIntArray("numbers", numbers);
        return tag;
    }
}
