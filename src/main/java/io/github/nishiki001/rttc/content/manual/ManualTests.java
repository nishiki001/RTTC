package io.github.nishiki001.rttc.content.manual;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.multiblock.MultiblockController;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Style;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Whether the wiki can be read as the manual, and leads nowhere else than to its own pages. */
@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class ManualTests {
    private static final String EMPTY = "empty";

    private ManualTests() {}

    private static Manual.Page read(String file) {
        try (var stream = RTTC.class.getResourceAsStream("/assets/rttc/" + Manual.FOLDER + file)) {
            return stream == null ? null : Manual.parse(file, new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).lines().toList());
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private static List<Manual.Target> links(Manual.Page page) {
        List<Manual.Target> links = new ArrayList<>();
        for (Manual.Block block : page.blocks()) {
            List<String> texts = switch (block) {
                case Manual.Heading heading -> List.of(heading.text());
                case Manual.Paragraph paragraph -> List.of(paragraph.text());
                case Manual.Table table -> table.rows().stream().flatMap(List::stream).toList();
                case Manual.Picture picture -> List.of(picture.caption());
                case Manual.Goals goals -> List.of();
            };
            texts.forEach(text -> Manual.inline(text, s -> s).visit((style, part) -> {
                if (style.getClickEvent() != null && style.getClickEvent().getAction() == ClickEvent.Action.CHANGE_PAGE) {
                    links.add(Manual.Target.of(style.getClickEvent().getValue(), page.file()));
                }
                return Optional.empty();
            }, Style.EMPTY));
        }
        return links;
    }

    private static Map<String, Manual.Page> pages(GameTestHelper h) {
        Map<String, Manual.Page> pages = new HashMap<>();
        Manual.Page contents = read(Manual.CONTENTS);
        h.assertTrue(contents != null, "should have contents");
        for (Manual.Target target : links(contents)) {
            Manual.Page page = read(target.file());
            h.assertTrue(page != null, "missing page " + target.file());
            pages.put(target.file(), page);
        }
        return pages;
    }

    @GameTest(template = EMPTY)
    public static void everyLinkLeadsSomewhere(GameTestHelper h) {
        Map<String, Manual.Page> pages = pages(h);
        for (Manual.Page page : pages.values()) {
            for (Manual.Target target : links(page)) {
                Manual.Page to = pages.get(target.file());
                h.assertTrue(to != null, page.file() + " links to " + target.file() + ", which isn't in the contents");
                h.assertTrue(target.anchor().isEmpty() || to.blocks().stream().anyMatch(b -> b instanceof Manual.Heading heading && Manual.anchor(heading.text()).equals(target.anchor())),
                        page.file() + " links to " + target);
            }
        }
        h.succeed();
    }

    /** Also every multiblock is shown somewhere. */
    @GameTest(template = EMPTY)
    public static void picturesExist(GameTestHelper h) {
        Set<String> structures = new TreeSet<>();
        for (Manual.Page page : pages(h).values()) {
            for (Manual.Block block : page.blocks()) {
                if (block instanceof Manual.Picture picture) {
                    if (picture.structure() == null) {
                        h.assertTrue(RTTC.class.getResource("/assets/rttc/" + Manual.FOLDER + picture.file()) != null, page.file() + " shows " + picture.file());
                    } else {
                        structures.add(picture.structure());
                        h.assertTrue(BuiltInRegistries.BLOCK.get(RTTC.id(picture.structure())) instanceof MultiblockController, page.file() + " shows " + picture.structure());
                    }
                }
            }
        }
        Set<String> all = BuiltInRegistries.BLOCK.stream().filter(block -> block instanceof MultiblockController).map(block -> BuiltInRegistries.BLOCK.getKey(block).getPath()).collect(Collectors.toCollection(TreeSet::new));
        all.removeAll(structures);
        h.assertTrue(all.isEmpty(), "never shown: " + all);
        h.succeed();
    }

    /** Every chapter has a list to tick off, of advancements that exist, and none is in two of them. */
    @GameTest(template = EMPTY)
    public static void chaptersHaveGoals(GameTestHelper h) {
        Set<String> seen = new HashSet<>();
        for (Manual.Page page : pages(h).values()) {
            List<String> goals = page.blocks().stream().flatMap(block -> block instanceof Manual.Goals list ? list.advancements().stream() : Stream.empty()).toList();
            h.assertTrue(goals.isEmpty() != page.file().startsWith("chapter-"), page.file() + " has " + goals.size() + " goals");
            for (String goal : goals) {
                h.assertTrue(h.getLevel().getServer().getAdvancements().get(RTTC.id(goal)) != null, "no such advancement: " + goal);
                h.assertTrue(seen.add(goal), "twice: " + goal);
            }
        }
        h.succeed();
    }

    /** Tables without a header are recipes, which are shown with items. */
    @GameTest(template = EMPTY)
    public static void recipesNameRealItems(GameTestHelper h) {
        Set<String> names = BuiltInRegistries.ITEM.stream().map(item -> item.getDescription().getString()).collect(Collectors.toSet());
        Set<String> unknown = pages(h).values().stream().flatMap(page -> page.blocks().stream()).filter(b -> b instanceof Manual.Table table && !table.hasHeader())
                .flatMap(b -> ((Manual.Table) b).rows().stream()).flatMap(List::stream).map(Manual::plain).filter(cell -> !cell.isEmpty() && !names.contains(cell))
                .collect(Collectors.toCollection(TreeSet::new));
        h.assertTrue(unknown.isEmpty(), "no items: " + unknown);
        h.succeed();
    }

    @GameTest(template = EMPTY)
    public static void readsMarkdown(GameTestHelper h) {
        Manual.Page page = Manual.parse("a.md", List.of("# One *", "", "Some **bold", "text** and [a link](B-C.md#two-three).", "- first", "  goes on", "- second", "", "| | |", "|---|---|", "| x | |", "## Two, three", "end", "<!-- goals: iron plate -->", "![A mill](images/structures/stamp_mill.png)"));
        h.assertTrue(page.blocks().size() == 9 && page.title().equals("One *"), "should have 9 parts, has " + page.blocks());
        h.assertTrue(page.blocks().get(7).equals(new Manual.Goals(List.of("iron", "plate"))), "should be goals");
        h.assertTrue(page.blocks().getLast() instanceof Manual.Picture picture && "stamp_mill".equals(picture.structure()) && new Manual.Picture("", "images/a.png").structure() == null, "should be a structure");
        h.assertTrue(Manual.plain(page.blocks().get(1)).equals("Some bold text and a link."), "should join lines");
        h.assertTrue(page.blocks().get(2).equals(new Manual.Paragraph("•", 1, "first goes on")), "should be a list");
        h.assertTrue(page.blocks().get(4).equals(new Manual.Table(List.of(List.of("", ""), List.of("x", "")))), "should be a table");
        h.assertTrue(links(page).equals(List.of(new Manual.Target("b-c.md", "two-three"))) && Manual.anchor("Two, three").equals("two-three"), "should find the link");
        List<Manual.Hit> hits = Manual.search(List.of(page), "TWO end");
        h.assertTrue(hits.size() == 1 && hits.getFirst().target().equals(new Manual.Target("a.md", "two-three")), "should find the section");
        h.succeed();
    }
}
