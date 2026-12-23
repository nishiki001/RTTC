package io.github.nishiki001.rttc.content.arcade;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.saveddata.SavedData;

/** The best of everybody on the server, the same on every machine. Each player is on a list once. */
public final class ArcadeScores extends SavedData {
    public static final int PLACES = 8;
    private static final String FILE = "rttc_arcade";
    private static final Factory<ArcadeScores> FACTORY = new Factory<>(ArcadeScores::new, ArcadeScores::load);

    public record Entry(UUID player, String name, int score) {}

    private final Map<ArcadeGame.Title, List<Entry>> best = new EnumMap<>(ArcadeGame.Title.class);

    private ArcadeScores() {
        for (ArcadeGame.Title title : ArcadeGame.Title.values()) {
            this.best.put(title, new ArrayList<>());
        }
    }

    public static ArcadeScores of(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(FACTORY, FILE);
    }

    /** Best first. */
    public List<Entry> best(ArcadeGame.Title title) {
        return List.copyOf(this.best.get(title));
    }

    /** Returns whether it got on the list, or higher up on it. */
    boolean add(ArcadeGame.Title title, Player player, int score) {
        List<Entry> list = this.best.get(title);
        UUID id = player.getUUID();
        if (score <= 0 || list.stream().anyMatch(entry -> entry.player.equals(id) && entry.score >= score) || list.size() >= PLACES && list.getLast().score >= score) {
            return false;
        }
        list.removeIf(entry -> entry.player.equals(id));
        list.add(new Entry(id, player.getGameProfile().getName(), score));
        list.sort(Comparator.comparingInt(Entry::score).reversed()); // stable: whoever was first stays first
        if (list.size() > PLACES) {
            list.removeLast();
        }
        setDirty();
        return true;
    }

    private static String key(ArcadeGame.Title title) {
        return title.name().toLowerCase(Locale.ROOT);
    }

    static ArcadeScores load(CompoundTag tag, HolderLookup.Provider registries) {
        ArcadeScores scores = new ArcadeScores();
        scores.best.forEach((title, list) -> {
            for (Tag entry : tag.getList(key(title), Tag.TAG_COMPOUND)) {
                CompoundTag one = (CompoundTag) entry;
                list.add(new Entry(one.getUUID("player"), one.getString("name"), one.getInt("score")));
            }
        });
        return scores;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        this.best.forEach((title, list) -> {
            ListTag entries = new ListTag();
            for (Entry entry : list) {
                CompoundTag one = new CompoundTag();
                one.putUUID("player", entry.player);
                one.putString("name", entry.name);
                one.putInt("score", entry.score);
                entries.add(one);
            }
            tag.put(key(title), entries);
        });
        return tag;
    }
}
