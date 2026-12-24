package io.github.nishiki001.rttc.content.rail;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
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

    private record Entry(BlockPos pos, String name) {
        static final Codec<Entry> CODEC = RecordCodecBuilder.create(i -> i.group(BlockPos.CODEC.fieldOf("pos").forGetter(Entry::pos), Codec.STRING.fieldOf("name").forGetter(Entry::name)).apply(i, Entry::new));
    }

    private final Map<BlockPos, String> names = new HashMap<>();

    static Stations of(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(FACTORY, FILE);
    }

    /** In all dimensions, each once, sorted. */
    static List<String> all(MinecraftServer server) {
        return StreamSupport.stream(server.getAllLevels().spliterator(), false).flatMap(level -> of(level).names.values().stream()).distinct().sorted(String.CASE_INSENSITIVE_ORDER).toList();
    }

    Map<BlockPos, String> all() {
        return Collections.unmodifiableMap(this.names);
    }

    @Nullable
    String name(BlockPos pos) {
        return this.names.get(pos);
    }

    /** With an empty name it has none any more. */
    static void name(ServerLevel level, BlockPos pos, String name) {
        Stations stations = of(level);
        String clean = name.strip();
        clean = clean.substring(0, Math.min(clean.length(), LONGEST)).strip();
        if (clean.isEmpty()) {
            stations.names.remove(pos);
        } else {
            stations.names.put(pos.immutable(), clean);
        }
        RailMap.of(level.getServer()).forgetRoutes();
        stations.setDirty();
    }

    /** All with that name, in all dimensions. */
    static Set<GlobalPos> platforms(MinecraftServer server, String name) {
        return StreamSupport.stream(server.getAllLevels().spliterator(), false).flatMap(level -> of(level).names.entrySet().stream()
                .filter(e -> e.getValue().equals(name)).map(e -> GlobalPos.of(level.dimension(), e.getKey()))).collect(Collectors.toSet());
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
