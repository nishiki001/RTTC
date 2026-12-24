package io.github.nishiki001.rttc.content.satellite;

import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** The laser satellites above one dimension: for each player when each of theirs is charged. Nothing ticks. */
final class Satellites extends SavedData {
    /** In ticks. */
    static final int CHARGING = 12_000;
    private static final String FILE = "rttc_satellites";
    private static final Factory<Satellites> FACTORY = new Factory<>(Satellites::new, Satellites::load);

    private final Map<UUID, LongList> ready = new HashMap<>();

    static Satellites of(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(FACTORY, FILE);
    }

    /** Where there is a sky at all. */
    static boolean canFlyAbove(ServerLevel level) {
        return level.dimensionType().hasSkyLight() && !level.dimensionType().hasCeiling();
    }

    /** It arrives charged. */
    void add(UUID owner, long now) {
        this.ready.computeIfAbsent(owner, id -> new LongArrayList()).add(now);
        setDirty();
    }

    int count(UUID owner) {
        return this.ready.getOrDefault(owner, LongList.of()).size();
    }

    int charged(UUID owner, long now) {
        return (int) this.ready.getOrDefault(owner, LongList.of()).longStream().filter(time -> time <= now).count();
    }

    /** Ticks until the next one is charged. */
    long wait(UUID owner, long now) {
        return Math.max(0, this.ready.getOrDefault(owner, LongList.of()).longStream().min().orElse(now) - now);
    }

    /** Uses a charged one. Returns whether there was one. */
    boolean fire(UUID owner, long now) {
        LongList times = this.ready.getOrDefault(owner, LongList.of());
        for (int i = 0; i < times.size(); i++) {
            if (times.getLong(i) <= now) {
                times.set(i, now + CHARGING);
                setDirty();
                return true;
            }
        }
        return false;
    }

    static Satellites load(CompoundTag tag, HolderLookup.Provider registries) {
        Satellites satellites = new Satellites();
        for (String owner : tag.getAllKeys()) {
            satellites.ready.put(UUID.fromString(owner), new LongArrayList(tag.getLongArray(owner)));
        }
        return satellites;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        this.ready.forEach((owner, times) -> tag.putLongArray(owner.toString(), times.toLongArray()));
        return tag;
    }
}
