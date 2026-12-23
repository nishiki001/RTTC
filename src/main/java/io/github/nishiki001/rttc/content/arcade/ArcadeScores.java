package io.github.nishiki001.rttc.content.arcade;

import io.github.nishiki001.rttc.content.gauge.Reading;
import io.github.nishiki001.rttc.content.party.BestList;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.saveddata.SavedData;

/** The best of everybody on the server, the same on every machine. */
public final class ArcadeScores extends SavedData {
    private static final String FILE = "rttc_arcade";
    private static final Factory<ArcadeScores> FACTORY = new Factory<>(ArcadeScores::new, ArcadeScores::load);

    private final Map<ArcadeGame.Title, BestList> best = new EnumMap<>(ArcadeGame.Title.class);

    private ArcadeScores() {
        for (ArcadeGame.Title title : ArcadeGame.Title.values()) {
            this.best.put(title, BestList.mostPoints());
        }
    }

    public static ArcadeScores of(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(FACTORY, FILE);
    }

    public List<BestList.Entry> best(ArcadeGame.Title title) {
        return this.best.get(title).entries();
    }

    /** Returns whether it got on the list, or higher up on it. */
    boolean add(ArcadeGame.Title title, Player player, int score) {
        if (score <= 0 || this.best.get(title).add(player, score) < 0) {
            return false;
        }
        setDirty();
        return true;
    }

    /** For display boards: the champion of each game. */
    public Reading read() {
        List<Reading.Line> lines = new ArrayList<>();
        this.best.forEach((title, list) -> list.entries().stream().limit(1).forEach(entry -> lines.add(new Reading.Line(entry.name(), title.name().charAt(0) + title.name().substring(1).toLowerCase(Locale.ROOT).replace('_', ' ') + " " + entry.score()))));
        return new Reading(lines.size() / (double) this.best.size(), "--", Component.translatable("message.rttc.arcade.champions", lines.size(), this.best.size()), lines);
    }

    static ArcadeScores load(CompoundTag tag, HolderLookup.Provider registries) {
        ArcadeScores scores = new ArcadeScores();
        scores.best.forEach((title, list) -> list.load(tag, key(title)));
        return scores;
    }

    private static String key(ArcadeGame.Title title) {
        return title.name().toLowerCase(Locale.ROOT);
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        this.best.forEach((title, list) -> tag.put(key(title), list.save()));
        return tag;
    }
}
