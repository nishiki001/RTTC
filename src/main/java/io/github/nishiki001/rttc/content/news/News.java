package io.github.nishiki001.rttc.content.news;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.ServerLevelData;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.AdvancementEvent;

/** What newspapers write about: deaths, advancements and beaten bosses. There is one edition a day, put together when the first one is printed, so all of a day stack. */
public final class News extends SavedData {
    enum Kind { DEATH, FEAT, BOSS }

    private record Story(Kind kind, long day, Component text) {
        private static final Codec<Story> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.intRange(0, Kind.values().length - 1).xmap(n -> Kind.values()[n], Kind::ordinal).fieldOf("kind").forGetter(Story::kind),
                Codec.LONG.fieldOf("day").forGetter(Story::day), ComponentSerialization.CODEC.fieldOf("text").forGetter(Story::text)).apply(i, Story::new));
    }

    private static final String FILE = "rttc_news", KEY = "newspaper.rttc.";
    private static final Factory<News> FACTORY = new Factory<>(News::new, News::load);
    /** So many of the newest are in the paper, and none that are older than this, in days. */
    static final int STORIES = 8;
    private static final int OLD = 3, ON_A_PAGE = 2;
    /** How many of each there are in the language file. */
    private static final int HEADLINES = 4, ADVERTS = 12;
    private static final int DAY = 24000, HOUR = 1000;

    private final List<Story> stories = new ArrayList<>();
    private long printedOn = -1;
    private WrittenBookContent edition = WrittenBookContent.EMPTY;

    private News() {}

    static News of(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(FACTORY, FILE);
    }

    private static long day(MinecraftServer server) {
        return server.overworld().getDayTime() / DAY + 1;
    }

    /** What the game tells nobody isn't in the paper either. */
    public static void onDeath(LivingDeathEvent event) {
        LivingEntity dead = event.getEntity();
        if (!(dead.level() instanceof ServerLevel level)) {
            return;
        }
        if (dead instanceof ServerPlayer && level.getGameRules().getBoolean(GameRules.RULE_SHOWDEATHMESSAGES)) {
            of(level.getServer()).add(level.getServer(), Kind.DEATH, dead.getCombatTracker().getDeathMessage());
        } else if (dead.getType().is(Tags.EntityTypes.BOSSES)) {
            of(level.getServer()).add(level.getServer(), Kind.BOSS, dead.getCombatTracker().getDeathMessage());
        }
    }

    public static void onAdvancement(AdvancementEvent.AdvancementEarnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && player.serverLevel().getGameRules().getBoolean(GameRules.RULE_ANNOUNCE_ADVANCEMENTS)) {
            event.getAdvancement().value().display().filter(display -> display.shouldAnnounceChat())
                    .ifPresent(display -> of(player.server).add(player.server, Kind.FEAT, display.getType().createAnnouncement(event.getAdvancement(), player)));
        }
    }

    void add(MinecraftServer server, Kind kind, Component text) {
        this.stories.add(new Story(kind, day(server), text));
        if (this.stories.size() > STORIES) {
            this.stories.removeFirst();
        }
        setDirty();
    }

    /** Puts today's news into it. */
    void print(MinecraftServer server, ItemStack newspaper) {
        long day = day(server);
        if (this.printedOn != day) {
            this.printedOn = day;
            this.edition = compose(server, day);
            setDirty();
        }
        newspaper.set(DataComponents.WRITTEN_BOOK_CONTENT, this.edition);
    }

    private WrittenBookContent compose(MinecraftServer server, long day) {
        this.stories.removeIf(story -> day - story.day > OLD || story.day > day); // somebody may have set the time back
        List<Component> pages = new ArrayList<>();
        pages.add(text("title").withStyle(ChatFormatting.BOLD).append("\n").append(text("day", day).withStyle(style -> style.withBold(false))).append("\n\n")
                .append(heading("weather")).append(weather(server.getWorldData().overworldData())).append("\n\n")
                .append(heading("night")).append(text("moon." + server.overworld().getMoonPhase()).withStyle(style -> style.withBold(false))));
        MutableComponent page = null;
        for (int i = 0; i < this.stories.size(); i++) { // the newest first
            Story story = this.stories.get(this.stories.size() - 1 - i);
            if (i % ON_A_PAGE == 0) {
                page = Component.empty();
                pages.add(page);
            } else {
                page.append("\n\n");
            }
            page.append(heading("headline." + story.kind.name().toLowerCase(Locale.ROOT) + "." + Math.floorMod(story.day + i, HEADLINES))).append(story.text);
        }
        if (this.stories.isEmpty()) {
            pages.add(Component.empty().append(heading("nothing.title")).append(text("nothing")));
        }
        pages.add(Component.empty().append(heading("advert")).append(text("advert." + Math.floorMod(day, ADVERTS))));
        return new WrittenBookContent(Filterable.passThrough(Long.toString(day)), "", 0, pages.stream().map(Filterable::passThrough).toList(), true);
    }

    /** rainTime is how long it stays as it is, whether it rains or not. */
    private static Component weather(ServerLevelData level) {
        int hours = Math.max(1, Math.max(level.getRainTime(), level.getClearWeatherTime()) / HOUR);
        return text(level.isRaining() ? "rain" : hours < DAY / HOUR ? "dry" : "sunny", hours).withStyle(style -> style.withBold(false));
    }

    private static MutableComponent text(String key, Object... values) {
        return Component.translatable(KEY + key, values);
    }

    private static MutableComponent heading(String key) {
        return Component.empty().append(text(key).withStyle(ChatFormatting.BOLD)).append("\n");
    }

    private static News load(CompoundTag tag, HolderLookup.Provider registries) {
        News news = new News();
        var ops = registries.createSerializationContext(NbtOps.INSTANCE);
        Story.CODEC.listOf().parse(ops, tag.get("stories")).ifSuccess(news.stories::addAll);
        WrittenBookContent.CODEC.parse(ops, tag.get("edition")).ifSuccess(edition -> {
            news.edition = edition;
            news.printedOn = tag.getLong("printed_on");
        });
        return news;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        var ops = registries.createSerializationContext(NbtOps.INSTANCE);
        Story.CODEC.listOf().encodeStart(ops, this.stories).ifSuccess(stories -> tag.put("stories", stories));
        if (this.printedOn >= 0) {
            WrittenBookContent.CODEC.encodeStart(ops, this.edition).ifSuccess(edition -> tag.put("edition", edition));
            tag.putLong("printed_on", this.printedOn);
        }
        return tag;
    }

    /** For tests: as if the world had been saved and loaded. */
    News again(HolderLookup.Provider registries) {
        return load(save(new CompoundTag(), registries), registries);
    }
}
