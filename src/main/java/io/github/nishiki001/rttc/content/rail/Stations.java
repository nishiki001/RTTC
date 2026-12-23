package io.github.nishiki001.rttc.content.rail;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** The names of the station rails in a level. Several with the same name are platforms of one station. */
final class Stations extends SavedData {
    static final int LONGEST = 24;
    private static final String FILE = "rttc_stations";
    private static final Factory<Stations> FACTORY = new Factory<>(Stations::new, Stations::load);
    /** Ticks after which a way is looked for again, because there may be a shorter one by now. */
    private static final int REMEMBER = 24000;

    private record Entry(BlockPos pos, String name) {
        static final Codec<Entry> CODEC = RecordCodecBuilder.create(i -> i.group(BlockPos.CODEC.fieldOf("pos").forGetter(Entry::pos), Codec.STRING.fieldOf("name").forGetter(Entry::name)).apply(i, Entry::new));
    }

    /** From where, with the front one way and the end the other, and to where. */
    record Trip(RouteSearch.Place front, RouteSearch.Place back, String to) {}

    private record Known(Route route, long since) {}

    private final Map<BlockPos, String> names = new HashMap<>();
    /** Not saved. */
    private final Map<Trip, Known> routes = new HashMap<>();

    static Stations of(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(FACTORY, FILE);
    }

    /** In all dimensions, each once, sorted. */
    static List<String> all(MinecraftServer server) {
        return StreamSupport.stream(server.getAllLevels().spliterator(), false).flatMap(level -> of(level).names.values().stream()).distinct().sorted(String.CASE_INSENSITIVE_ORDER).toList();
    }

    @Nullable
    String name(BlockPos pos) {
        return this.names.get(pos);
    }

    /** With an empty name it has none any more. */
    void name(BlockPos pos, String name) {
        String clean = name.strip();
        clean = clean.substring(0, Math.min(clean.length(), LONGEST)).strip();
        if (clean.isEmpty()) {
            this.names.remove(pos);
        } else {
            this.names.put(pos.immutable(), clean);
        }
        this.routes.clear();
        setDirty();
    }

    Set<BlockPos> platforms(String name) {
        return this.names.entrySet().stream().filter(e -> e.getValue().equals(name)).map(Map.Entry::getKey).collect(Collectors.toSet());
    }

    @Nullable
    Route route(Trip trip, long now) {
        Known known = this.routes.get(trip);
        return known == null || now - known.since > REMEMBER ? null : known.route;
    }

    void remember(Trip trip, Route route, long now) {
        this.routes.values().removeIf(known -> now - known.since > REMEMBER);
        this.routes.put(trip, new Known(route, now));
    }

    /** It led somewhere else. */
    void forget(Route route) {
        this.routes.values().removeIf(known -> known.route == route);
    }

    static Stations load(CompoundTag tag, HolderLookup.Provider registries) {
        Stations stations = new Stations();
        Entry.CODEC.listOf().parse(NbtOps.INSTANCE, tag.get("stations")).ifSuccess(list -> list.forEach(entry -> stations.names.put(entry.pos, entry.name)));
        return stations;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.put("stations", Entry.CODEC.listOf().encodeStart(NbtOps.INSTANCE, this.names.entrySet().stream().map(e -> new Entry(e.getKey(), e.getValue())).toList()).getOrThrow());
        return tag;
    }
}
