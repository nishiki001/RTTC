package io.github.nishiki001.rttc.content.rail;

import io.github.nishiki001.rttc.machine.WallBoardBlock;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Knows the map if it is the one that draws it. The lines are sent when they change, the trains once a second, and nothing while nobody is near. */
public class MapBoardBlockEntity extends BlockEntity {
    /** How many cells fit on one board, each way. */
    public static final int CELLS = 24;
    private static final int NEAR = 48, MOST_STATIONS = 256, MOST_TRAINS = 128;
    /** Looks at the lines only every so many times. */
    private static final int RARELY = 10;

    /** x and z are cells, and .5 is the middle of one. */
    public record Station(String name, float x, float z) {}

    /** color as in {@link PaintedCart#color()}. */
    public record Dot(float x, float z, int color) {}

    /** From left to right: length cells that belong together. */
    public record Line(int x, int z, int length) {}

    /** Cells from west to east and from north to south, and what is on them. */
    public record Chart(ResourceKey<Level> dimension, int wide, int high, List<Line> lines, List<Station> stations, List<Dot> portals) {
        static final Chart NONE = new Chart(Level.OVERWORLD, 0, 0, List.of(), List.of(), List.of());
    }

    /** Null for the one where it hangs. */
    @Nullable
    private ResourceKey<Level> shown;
    @Nullable
    private WallBoardBlock.Size size;
    private Chart chart = Chart.NONE;
    private List<Dot> trains = List.of();
    /** Of the chart: the first block in the northwest, and the side of a cell in blocks. */
    private int west, north, grain = Tracks.SQUARE;
    private int looks;

    public MapBoardBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MAP_BOARD.get(), pos, state);
    }

    /** Null if it draws nothing. */
    @Nullable
    public WallBoardBlock.Size size() {
        return this.size;
    }

    public Chart chart() {
        return this.chart;
    }

    public List<Dot> trains() {
        return this.trains;
    }

    /** Whether it is the one that draws, and so has to look again. */
    boolean look(ServerLevel level) {
        WallBoardBlock.Size size = WallBoardBlock.size(level, this.worldPosition, getBlockState());
        boolean other = this.size == null ? size != null : !this.size.equals(size);
        this.size = size;
        if (size == null) {
            if (other) {
                this.chart = Chart.NONE;
                this.trains = List.of();
                send(level);
            }
            return false;
        }
        if (!other && level.getNearestPlayer(this.worldPosition.getX(), this.worldPosition.getY(), this.worldPosition.getZ(), NEAR, player -> true) == null) {
            this.looks = 0;
            return true;
        }
        refresh(level, other);
        return true;
    }

    private void refresh(ServerLevel level, boolean other) {
        ServerLevel shown = shown(level);
        if (other || this.looks % RARELY == 0) {
            Chart chart = draw(shown, this.size);
            if (other || !chart.equals(this.chart)) {
                this.chart = chart;
                this.trains = trains(shown);
                send(level);
            }
        }
        this.looks++;
        List<Dot> trains = trains(shown);
        if (!trains.equals(this.trains)) {
            this.trains = trains;
            var packet = ClientboundBlockEntityDataPacket.create(this, (board, registries) -> withTrains(new CompoundTag()));
            level.getChunkSource().chunkMap.getPlayers(new ChunkPos(this.worldPosition), false).forEach(player -> player.connection.send(packet));
        }
    }

    private void send(ServerLevel level) {
        level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    private ServerLevel shown(ServerLevel here) {
        ServerLevel shown = this.shown == null ? null : here.getServer().getLevel(this.shown);
        return shown == null ? here : shown;
    }

    void turnPage(ServerLevel here) {
        if (this.size == null) {
            return; // it hasn't looked yet
        }
        ServerLevel shown = shown(here);
        List<ServerLevel> pages = StreamSupport.stream(here.getServer().getAllLevels().spliterator(), false)
                .filter(level -> level == here || level == shown || !Tracks.of(level).isEmpty() || !Stations.of(level).all().isEmpty()).toList();
        this.shown = pages.get((pages.indexOf(shown) + 1) % pages.size()).dimension();
        setChanged();
        refresh(here, true);
    }

    /** All lines, stations and portals of a level, in cells that are as small as fits. If there are too many stations, those far away have no name. */
    private Chart draw(ServerLevel level, WallBoardBlock.Size size) {
        LongArrayList squares = new LongArrayList();
        Tracks.of(level).forEach(level.getGameTime(), squares::add);
        List<BlockPos> portals = RailMap.of(level.getServer()).portals(level.dimension());
        var names = Stations.of(level).all();
        names.keySet().forEach(pos -> squares.add(Tracks.square(pos)));
        portals.forEach(pos -> squares.add(Tracks.square(pos)));
        if (squares.isEmpty()) {
            return new Chart(level.dimension(), 0, 0, List.of(), List.of(), List.of());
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
        while ((east - west) / cell >= size.wide() * CELLS || (south - north) / cell >= size.high() * CELLS) {
            cell *= 2;
        }
        int wide = (east - west) / cell + 1, high = (south - north) / cell + 1;
        BitSet cells = new BitSet(wide * high);
        for (long square : squares) {
            cells.set((ChunkPos.getZ(square) - north) / cell * wide + (ChunkPos.getX(square) - west) / cell);
        }
        List<Line> lines = new ArrayList<>();
        for (int from = cells.nextSetBit(0); from >= 0; ) {
            int to = Math.min(cells.nextClearBit(from), (from / wide + 1) * wide);
            lines.add(new Line(from % wide, from / wide, to - from));
            from = cells.nextSetBit(to);
        }
        this.west = west * Tracks.SQUARE;
        this.north = north * Tracks.SQUARE;
        this.grain = cell * Tracks.SQUARE;
        List<Station> stations = names.entrySet().stream().sorted(Comparator.comparingDouble((Map.Entry<BlockPos, String> e) -> e.getKey().distSqr(this.worldPosition)).thenComparing(Map.Entry::getKey)).limit(MOST_STATIONS)
                .map(e -> new Station(e.getValue(), x(e.getKey().getX() + 0.5), z(e.getKey().getZ() + 0.5))).toList();
        return new Chart(level.dimension(), wide, high, lines, stations, portals.stream().limit(MOST_STATIONS).map(pos -> new Dot(x(pos.getX() + 0.5), z(pos.getZ() + 0.5), 0)).toList());
    }

    /** All that are loaded. A new line may lead off the map until it is drawn again. */
    private List<Dot> trains(ServerLevel level) {
        return Trains.places(level).filter(place -> x(place.at().x) >= 0 && z(place.at().z) >= 0 && x(place.at().x) <= this.chart.wide && z(place.at().z) <= this.chart.high)
                .limit(MOST_TRAINS).map(place -> new Dot(x(place.at().x), z(place.at().z), place.color())).toList();
    }

    /** The middle of its cell, so that it is on the line. */
    private float x(double block) {
        return Mth.floor((block - this.west) / this.grain) + 0.5F;
    }

    private float z(double block) {
        return Mth.floor((block - this.north) / this.grain) + 0.5F;
    }

    private CompoundTag withTrains(CompoundTag tag) {
        putDots(tag, "trains", this.trains);
        return tag;
    }

    private static void putDots(CompoundTag tag, String name, List<Dot> dots) {
        int[] numbers = new int[dots.size() * 3];
        for (int i = 0; i < dots.size(); i++) {
            numbers[i * 3] = Float.floatToIntBits(dots.get(i).x);
            numbers[i * 3 + 1] = Float.floatToIntBits(dots.get(i).z);
            numbers[i * 3 + 2] = dots.get(i).color;
        }
        tag.putIntArray(name, numbers);
    }

    private static List<Dot> dots(CompoundTag tag, String name) {
        int[] numbers = tag.getIntArray(name);
        List<Dot> dots = new ArrayList<>(numbers.length / 3);
        for (int i = 0; i + 2 < numbers.length; i += 3) {
            dots.add(new Dot(Float.intBitsToFloat(numbers[i]), Float.intBitsToFloat(numbers[i + 1]), numbers[i + 2]));
        }
        return dots;
    }

    /** Only the choice of the dimension: the rest is drawn again within a second. */
    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (this.shown != null) {
            tag.putString("shown", this.shown.location().toString());
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = withTrains(new CompoundTag());
        tag.putIntArray("size", this.size == null ? new int[0] : new int[] {this.size.wide(), this.size.high()});
        tag.putString("dimension", this.chart.dimension.location().toString());
        tag.putInt("wide", this.chart.wide);
        tag.putInt("high", this.chart.high);
        tag.putIntArray("lines", this.chart.lines.stream().flatMapToInt(line -> IntStream.of(line.x, line.z, line.length)).toArray());
        putDots(tag, "portals", this.chart.portals);
        ListTag stations = new ListTag();
        for (Station station : this.chart.stations) {
            CompoundTag one = new CompoundTag();
            one.putString("name", station.name);
            one.putFloat("x", station.x);
            one.putFloat("z", station.z);
            stations.add(one);
        }
        tag.put("stations", stations);
        return tag;
    }

    /** From the disk, or from the server: everything, or only the trains. */
    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("shown")) {
            ResourceLocation id = ResourceLocation.tryParse(tag.getString("shown"));
            this.shown = id == null ? null : ResourceKey.create(Registries.DIMENSION, id);
        }
        if (tag.contains("trains")) {
            this.trains = dots(tag, "trains");
        }
        if (tag.contains("size")) {
            int[] size = tag.getIntArray("size"), lines = tag.getIntArray("lines");
            this.size = size.length == 2 ? new WallBoardBlock.Size(size[0], size[1]) : null;
            List<Line> list = new ArrayList<>(lines.length / 3);
            for (int i = 0; i + 2 < lines.length; i += 3) {
                list.add(new Line(lines[i], lines[i + 1], lines[i + 2]));
            }
            this.chart = new Chart(ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(tag.getString("dimension"))), tag.getInt("wide"), tag.getInt("high"), list,
                    tag.getList("stations", Tag.TAG_COMPOUND).stream().map(CompoundTag.class::cast).map(one -> new Station(one.getString("name"), one.getFloat("x"), one.getFloat("z"))).toList(), dots(tag, "portals"));
        }
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
