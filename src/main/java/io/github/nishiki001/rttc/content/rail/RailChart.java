package io.github.nishiki001.rttc.content.rail;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

/**
 * The railway of a dimension, drawn like the map of an underground. Everything is in cells of grain blocks, the first one in the northwest, and .5 is the
 * middle of one. A line goes straight or at 45 degrees, and cuts the corners.
 */
public record RailChart(ResourceKey<Level> dimension, int west, int north, int grain, int wide, int high, List<Segment> lines, List<Station> stations, List<Dot> portals) {
    static final RailChart NONE = new RailChart(Level.OVERWORLD, 0, 0, Tracks.SQUARE, 0, 0, List.of(), List.of(), List.of());
    private static final int MOST_STATIONS = 256, MOST_TRAINS = 128, NUMBERS = 6;
    /** All around, clockwise from the east. The first four are {@link Tracks#WAYS}, and four further is the way back. */
    private static final int[][] AROUND = {{1, 0}, {1, 1}, {0, 1}, {-1, 1}, {-1, 0}, {-1, -1}, {0, -1}, {1, -1}};

    /** From the middle of a cell, length times one cell further. lines has a bit for each dye. */
    public record Segment(int x, int z, int dx, int dz, int length, int lines) {}

    public record Dot(float x, float z) {
        static final Codec<Dot> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.FLOAT.fieldOf("x").forGetter(Dot::x), Codec.FLOAT.fieldOf("z").forGetter(Dot::z)).apply(i, Dot::new));
    }

    public record Station(String name, float x, float z) {
        static final Codec<Station> CODEC = RecordCodecBuilder.create(
                i -> i.group(Codec.STRING.fieldOf("name").forGetter(Station::name), Codec.FLOAT.fieldOf("x").forGetter(Station::x), Codec.FLOAT.fieldOf("z").forGetter(Station::z)).apply(i, Station::new));
    }

    /** dye is that of its line, and to may be empty. */
    public record Moving(float x, float z, int dye, String to) {
        static final Codec<Moving> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.FLOAT.fieldOf("x").forGetter(Moving::x), Codec.FLOAT.fieldOf("z").forGetter(Moving::z),
                Codec.INT.fieldOf("dye").forGetter(Moving::dye), Codec.STRING.fieldOf("to").forGetter(Moving::to)).apply(i, Moving::new));
    }

    private static final Codec<List<Segment>> LINES = Codec.INT_STREAM.comapFlatMap(RailChart::segments,
            lines -> lines.stream().flatMapToInt(line -> IntStream.of(line.x, line.z, line.dx, line.dz, line.length, line.lines)));
    static final Codec<RailChart> CODEC = RecordCodecBuilder.create(i -> i.group(Level.RESOURCE_KEY_CODEC.fieldOf("dimension").forGetter(RailChart::dimension), Codec.INT.fieldOf("west").forGetter(RailChart::west),
            Codec.INT.fieldOf("north").forGetter(RailChart::north), Codec.INT.fieldOf("grain").forGetter(RailChart::grain), Codec.INT.fieldOf("wide").forGetter(RailChart::wide),
            Codec.INT.fieldOf("high").forGetter(RailChart::high), LINES.fieldOf("lines").forGetter(RailChart::lines), Station.CODEC.listOf().fieldOf("stations").forGetter(RailChart::stations),
            Dot.CODEC.listOf().fieldOf("portals").forGetter(RailChart::portals)).apply(i, RailChart::new));
    static final StreamCodec<ByteBuf, RailChart> STREAM_CODEC = ByteBufCodecs.fromCodecTrusted(CODEC);

    private static DataResult<List<Segment>> segments(IntStream stream) {
        int[] all = stream.toArray();
        if (all.length % NUMBERS != 0) {
            return DataResult.error(() -> "Half a line");
        }
        List<Segment> lines = new ArrayList<>(all.length / NUMBERS);
        for (int i = 0; i < all.length; i += NUMBERS) {
            lines.add(new Segment(all[i], all[i + 1], all[i + 2], all[i + 3], all[i + 4], all[i + 5]));
        }
        return DataResult.success(lines);
    }

    /** All lines, stations and portals of a level, in cells that are as small as fits into so many. If there are too many stations, those far from here have no name. */
    static RailChart draw(ServerLevel level, int mostWide, int mostHigh, BlockPos here) {
        LongArrayList squares = new LongArrayList(), links = new LongArrayList();
        Long2ObjectMap<Integer> colors = new Long2ObjectOpenHashMap<>();
        Tracks.of(level).forEach(level.getGameTime(), (x, z, ways, lines) -> {
            long square = ChunkPos.asLong(x, z);
            squares.add(square);
            colors.put(square, (Integer) lines);
            for (int way = 0; way < Tracks.WAYS.length; way++) {
                if ((ways & 1 << way) != 0) {
                    links.add(square);
                    links.add(ChunkPos.asLong(x + Tracks.WAYS[way][0], z + Tracks.WAYS[way][1]));
                }
            }
        });
        List<BlockPos> portals = RailMap.of(level.getServer()).portals(level.dimension());
        var names = Stations.of(level).all();
        names.keySet().forEach(pos -> squares.add(Tracks.square(pos)));
        portals.forEach(pos -> squares.add(Tracks.square(pos)));
        if (squares.isEmpty()) {
            return new RailChart(level.dimension(), 0, 0, Tracks.SQUARE, 0, 0, List.of(), List.of(), List.of());
        }
        int west = Integer.MAX_VALUE, north = west, east = Integer.MIN_VALUE, south = east;
        for (long square : squares) {
            int x = ChunkPos.getX(square), z = ChunkPos.getZ(square);
            west = Math.min(west, x);
            east = Math.max(east, x);
            north = Math.min(north, z);
            south = Math.max(south, z);
        }
        int cell = 1;
        while ((east - west) / cell >= mostWide || (south - north) / cell >= mostHigh) {
            cell *= 2;
        }
        RailChart frame = new RailChart(level.dimension(), west * Tracks.SQUARE, north * Tracks.SQUARE, cell * Tracks.SQUARE, (east - west) / cell + 1, (south - north) / cell + 1, List.of(), List.of(), List.of());
        List<Station> stations = names.entrySet().stream().sorted(Comparator.comparingDouble((Map.Entry<BlockPos, String> e) -> e.getKey().distSqr(here)).thenComparing(Map.Entry::getKey))
                .limit(MOST_STATIONS).map(e -> new Station(e.getValue(), frame.x(e.getKey().getX() + 0.5), frame.z(e.getKey().getZ() + 0.5))).toList();
        List<Dot> gates = portals.stream().limit(MOST_STATIONS).map(pos -> new Dot(frame.x(pos.getX() + 0.5), frame.z(pos.getZ() + 0.5))).toList();
        Net net = new Net();
        stations.forEach(station -> net.fixed.add(ChunkPos.asLong((int) station.x, (int) station.z)));
        gates.forEach(gate -> net.fixed.add(ChunkPos.asLong((int) gate.x, (int) gate.z)));
        for (int i = 0; i < links.size(); i += 2) {
            long from = links.getLong(i), to = links.getLong(i + 1);
            if (colors.containsKey(to)) { // or it has been forgotten
                int one = colors.get(from), two = colors.get(to), both = one & two;
                net.link((ChunkPos.getX(from) - west) / cell, (ChunkPos.getZ(from) - north) / cell, (ChunkPos.getX(to) - west) / cell, (ChunkPos.getZ(to) - north) / cell, both == 0 ? one | two : both);
            }
        }
        return new RailChart(frame.dimension, frame.west, frame.north, frame.grain, frame.wide, frame.high, net.lines(), stations, gates);
    }

    /** All that are loaded. A new line may lead off the map until it is drawn again. */
    List<Moving> trains(ServerLevel level) {
        return Trains.places(level).filter(place -> x(place.at().x) >= 0 && z(place.at().z) >= 0 && x(place.at().x) <= this.wide && z(place.at().z) <= this.high)
                .limit(MOST_TRAINS).map(place -> new Moving(x(place.at().x), z(place.at().z), place.dye(), place.to())).toList();
    }

    /** The middle of its cell, so that it is on the line. */
    private float x(double block) {
        return Mth.floor((block - this.west) / this.grain) + 0.5F;
    }

    private float z(double block) {
        return Mth.floor((block - this.north) / this.grain) + 0.5F;
    }

    /** Which cells are connected, and by which lines. */
    private static final class Net {
        /** For each cell the lines to all {@link #AROUND}. */
        private final Long2ObjectMap<int[]> cells = new Long2ObjectOpenHashMap<>();
        /** Where a line has to pass. */
        private final LongSet fixed = new LongOpenHashSet();

        private void link(int x, int z, int toX, int toZ, int lines) {
            for (int way = 0; way < AROUND.length; way++) {
                if (toX - x == AROUND[way][0] && toZ - z == AROUND[way][1]) {
                    this.cells.computeIfAbsent(ChunkPos.asLong(x, z), at -> new int[AROUND.length])[way] |= lines;
                    this.cells.computeIfAbsent(ChunkPos.asLong(toX, toZ), at -> new int[AROUND.length])[back(way)] |= lines;
                }
            }
        }

        private static int back(int way) {
            return (way + 4) % AROUND.length;
        }

        private static long next(long cell, int way) {
            return ChunkPos.asLong(ChunkPos.getX(cell) + AROUND[way][0], ChunkPos.getZ(cell) + AROUND[way][1]);
        }

        /** A line that only turns by 90 degrees in a cell goes past it. Stairs become a slope that way. */
        private void cutCorner(long cell) {
            int[] lines = this.cells.get(cell);
            int[] ways = IntStream.range(0, AROUND.length).filter(way -> lines[way] != 0).toArray();
            if (this.fixed.contains(cell) || ways.length != 2 || ways[0] % 2 != 0 || ways[1] - ways[0] != 2 && ways[1] - ways[0] != 6 || lines[ways[0]] != lines[ways[1]]) {
                return;
            }
            long one = next(cell, ways[0]), two = next(cell, ways[1]);
            this.cells.get(one)[back(ways[0])] = 0;
            this.cells.get(two)[back(ways[1])] = 0;
            link(ChunkPos.getX(one), ChunkPos.getZ(one), ChunkPos.getX(two), ChunkPos.getZ(two), lines[ways[0]]);
            Arrays.fill(lines, 0);
        }

        private List<Segment> lines() {
            long[] order = this.cells.keySet().longStream().boxed().sorted(Comparator.comparingInt((Long cell) -> ChunkPos.getZ(cell)).thenComparingInt(ChunkPos::getX)).mapToLong(Long::longValue).toArray();
            Arrays.stream(order).forEach(this::cutCorner);
            List<Segment> out = new ArrayList<>();
            for (long cell : order) {
                for (int way = 0; way < Tracks.WAYS.length; way++) {
                    int lines = this.cells.get(cell)[way];
                    if (lines == 0 || this.cells.get(next(cell, back(way))) instanceof int[] before && before[way] == lines) {
                        continue; // it began further back
                    }
                    int length = 1;
                    for (long at = next(cell, way); this.cells.get(at)[way] == lines; at = next(at, way)) {
                        length++;
                    }
                    out.add(new Segment(ChunkPos.getX(cell), ChunkPos.getZ(cell), AROUND[way][0], AROUND[way][1], length, lines));
                }
            }
            return out;
        }
    }
}
