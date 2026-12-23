package io.github.nishiki001.rttc.content.party;

import io.github.nishiki001.rttc.content.gauge.Reading;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.function.IntFunction;
import java.util.stream.IntStream;
import net.minecraft.ChatFormatting;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.player.Player;

/** The best players at something, best first. Each player is on it once. */
public final class BestList {
    public static final int PLACES = 8;

    public record Entry(UUID player, String name, int score) {
        public static final StreamCodec<ByteBuf, Entry> CODEC = StreamCodec.composite(UUIDUtil.STREAM_CODEC, Entry::player, ByteBufCodecs.STRING_UTF8, Entry::name, ByteBufCodecs.VAR_INT, Entry::score, Entry::new);
    }

    private final Comparator<Entry> order;
    private final List<Entry> entries = new ArrayList<>();

    private BestList(Comparator<Entry> order) {
        this.order = order;
    }

    public static BestList mostPoints() {
        return new BestList(Comparator.comparingInt(Entry::score).reversed());
    }

    public static BestList shortestTime() {
        return new BestList(Comparator.comparingInt(Entry::score));
    }

    public List<Entry> entries() {
        return List.copyOf(this.entries);
    }

    /** Returns the place that this got, from 0, or -1 if the player was better before or it isn't good enough. */
    public int add(Player player, int score) {
        return add(new Entry(player.getUUID(), player.getGameProfile().getName(), score));
    }

    private int add(Entry entry) {
        for (Entry other : this.entries) {
            if (other.player.equals(entry.player) && this.order.compare(other, entry) <= 0) {
                return -1;
            }
        }
        this.entries.removeIf(other -> other.player.equals(entry.player));
        this.entries.add(entry);
        this.entries.sort(this.order); // stable: of two that are as good, the first one stays ahead
        if (this.entries.size() > PLACES) {
            this.entries.removeLast();
        }
        return this.entries.indexOf(entry);
    }

    /** What is on the other list comes to this one. */
    public void takeFrom(BestList other) {
        other.entries.forEach(this::add);
        other.entries.clear();
    }

    /** In the player's chat. show makes a text of the score. */
    public void tell(Player player, Component title, IntFunction<String> show) {
        player.displayClientMessage(title.copy().withStyle(ChatFormatting.GOLD), false);
        for (int i = 0; i < this.entries.size(); i++) {
            player.displayClientMessage(Component.literal(i + 1 + ". " + this.entries.get(i).name + "  " + show.apply(this.entries.get(i).score)), false);
        }
    }

    /** For a display board. */
    public Reading reading(Component text, IntFunction<String> show) {
        return new Reading(this.entries.size() / (double) PLACES, "--", text,
                IntStream.range(0, this.entries.size()).mapToObj(i -> new Reading.Line(i + 1 + " " + this.entries.get(i).name, show.apply(this.entries.get(i).score))).toList());
    }

    public ListTag save() {
        ListTag tag = new ListTag();
        for (Entry entry : this.entries) {
            CompoundTag one = new CompoundTag();
            one.putUUID("player", entry.player);
            one.putString("name", entry.name);
            one.putInt("score", entry.score);
            tag.add(one);
        }
        return tag;
    }

    /** From the tag's list with this name. */
    public void load(CompoundTag tag, String name) {
        this.entries.clear();
        for (Tag entry : tag.getList(name, Tag.TAG_COMPOUND)) {
            CompoundTag one = (CompoundTag) entry;
            this.entries.add(new Entry(one.getUUID("player"), one.getString("name"), one.getInt("score")));
        }
    }
}
