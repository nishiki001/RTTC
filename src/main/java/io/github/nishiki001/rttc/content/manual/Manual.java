package io.github.nishiki001.rttc.content.manual;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.UnaryOperator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import org.jetbrains.annotations.Nullable;

/** Reads the part of Markdown that the wiki uses: headings, paragraphs, lists, tables, pictures, bold, code and links between pages. */
public final class Manual {
    /** Where the build puts docs/wiki, with names in lower case. */
    public static final String FOLDER = "manual/";
    public static final String HOME = "home.md", CONTENTS = "_sidebar.md", RECIPES = "recipes.md";
    private static final String STRUCTURES = "images/structures/";

    public sealed interface Block permits Heading, Paragraph, Table, Picture, Goals {}

    /** level is 1 for the title of the page. */
    public record Heading(int level, String text) implements Block {}

    /** mark is what stands before it in a list, or empty; indent counts how deep the list is. */
    public record Paragraph(String mark, int indent, String text) implements Block {}

    /** The first row is the header, which may be empty. */
    public record Table(List<List<String>> rows) implements Block {
        public boolean hasHeader() {
            return this.rows.getFirst().stream().anyMatch(cell -> !cell.isEmpty());
        }
    }

    /** Advancements that belong to the page, which the manual ticks off. On the web it is a comment that nobody sees: {@code <!-- goals: iron plate -->}. */
    public record Goals(List<String> advancements) implements Block {}

    /** On a line of its own. file is as the link says it. */
    public record Picture(String caption, String file) implements Block {
        /** The multiblock it shows, by the name of its controller, or null for an ordinary picture. The manual draws those itself. */
        @Nullable
        public String structure() {
            return this.file.startsWith(STRUCTURES) ? this.file.substring(STRUCTURES.length(), this.file.lastIndexOf('.')) : null;
        }
    }

    public record Page(String file, List<Block> blocks) {
        public String title() {
            return this.blocks.stream().filter(b -> b instanceof Heading).map(b -> plain(((Heading) b).text)).findFirst().orElse(this.file);
        }
    }

    private static final Pattern LIST = Pattern.compile("( *)([-*]|\\d+\\.) +(.*)");
    private static final Pattern QUOTE = Pattern.compile("^> ?");
    private static final Pattern HEADING = Pattern.compile("(#+) +(.*)");
    private static final Pattern PICTURE = Pattern.compile("!\\[([^]]*)]\\(([^)]+)\\)");
    private static final Pattern GOALS = Pattern.compile("<!-- goals: (.+) -->");
    private static final Pattern RULE = Pattern.compile("[|\\-: ]+");
    /** Bold, code, a link, or italic. */
    private static final Pattern INLINE = Pattern.compile("\\*\\*(.+?)\\*\\*|`([^`]+)`|\\[([^]]+)]\\(([^)]+)\\)|\\*([^*]+)\\*");

    private Manual() {}

    public static Page parse(String file, List<String> lines) {
        List<Block> blocks = new ArrayList<>();
        StringBuilder text = new StringBuilder();
        String mark = "";
        int indent = 0;
        List<List<String>> rows = new ArrayList<>();
        for (int i = 0; i <= lines.size(); i++) {
            String line = i < lines.size() ? QUOTE.matcher(lines.get(i)).replaceFirst("") : "";
            boolean table = line.startsWith("|");
            if (!table && !rows.isEmpty()) {
                blocks.add(new Table(List.copyOf(rows)));
                rows.clear();
            }
            Matcher heading = HEADING.matcher(line), list = LIST.matcher(line), picture = PICTURE.matcher(line.strip()), goals = GOALS.matcher(line);
            if (line.isBlank() || table || heading.matches() || picture.matches() || goals.matches() || list.matches()) {
                if (!text.isEmpty()) {
                    blocks.add(new Paragraph(mark, indent, text.toString()));
                    text.setLength(0);
                }
                mark = "";
                indent = 0;
            }
            if (table) {
                if (!RULE.matcher(line).matches() || rows.isEmpty()) {
                    rows.add(cells(line));
                }
            } else if (heading.matches()) {
                blocks.add(new Heading(heading.group(1).length(), heading.group(2)));
            } else if (picture.matches()) {
                blocks.add(new Picture(picture.group(1), picture.group(2)));
            } else if (goals.matches()) {
                blocks.add(new Goals(List.of(goals.group(1).split(" "))));
            } else if (list.matches()) {
                indent = list.group(1).length() / 2 + 1;
                mark = Character.isDigit(list.group(2).charAt(0)) ? list.group(2) : "•";
                text.append(list.group(3));
            } else if (!line.isBlank()) {
                text.append(text.isEmpty() ? "" : " ").append(line.strip());
            }
        }
        return new Page(file, List.copyOf(blocks));
    }

    private static List<String> cells(String line) {
        List<String> cells = new ArrayList<>();
        String inside = line.strip().substring(1);
        for (String cell : (inside.endsWith("|") ? inside.substring(0, inside.length() - 1) : inside).split("\\|", -1)) {
            cells.add(cell.strip());
        }
        return List.copyOf(cells);
    }

    /** With its bold parts, and links that carry their target in a {@link ClickEvent.Action#CHANGE_PAGE} event, or OPEN_URL to the web. */
    public static MutableComponent inline(String text, UnaryOperator<Style> link) {
        MutableComponent made = Component.empty();
        Matcher matcher = INLINE.matcher(text);
        int from = 0;
        while (matcher.find()) {
            made.append(text.substring(from, matcher.start()));
            if (matcher.group(1) != null) {
                made.append(inline(matcher.group(1), link).withStyle(style -> style.withBold(true)));
            } else if (matcher.group(2) != null) {
                made.append(matcher.group(2));
            } else if (matcher.group(5) != null) {
                made.append(inline(matcher.group(5), link).withStyle(style -> style.withItalic(true)));
            } else {
                String target = matcher.group(4);
                made.append(inline(matcher.group(3), link).withStyle(style -> link.apply(style.withClickEvent(new ClickEvent(target.startsWith("https://") ? ClickEvent.Action.OPEN_URL : ClickEvent.Action.CHANGE_PAGE, target)))));
            }
            from = matcher.end();
        }
        return made.append(text.substring(from));
    }

    /** Without any marks. */
    public static String plain(String text) {
        return inline(text, style -> style).getString();
    }

    /** What a link to this heading is called, as on GitHub. */
    public static String anchor(String heading) {
        return plain(heading).toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{N} _-]", "").replace(' ', '-');
    }

    /** Everything that can be read in a block. */
    public static String plain(Block block) {
        return switch (block) {
            case Heading heading -> plain(heading.text);
            case Paragraph paragraph -> plain(paragraph.text);
            case Picture picture -> plain(picture.caption);
            case Goals goals -> "";
            case Table table -> plain(String.join(" ", table.rows.stream().map(row -> String.join(" ", row)).toList()));
        };
    }

    /** A page, or a place on it: anchor is empty for the top. */
    public record Target(String file, String anchor) {
        /** Of a link on that page. */
        public static Target of(String link, String page) {
            int hash = link.indexOf('#');
            String file = hash < 0 ? link : link.substring(0, hash);
            return new Target(file.isEmpty() ? page : file.toLowerCase(Locale.ROOT), hash < 0 ? "" : link.substring(hash + 1));
        }
    }

    /** What was found, and where. */
    public record Hit(Target target, String page, String heading) {}

    /** Sections that have all of these words, those with all of them in their heading first. */
    public static List<Hit> search(List<Page> pages, String query) {
        String[] words = query.toLowerCase(Locale.ROOT).strip().split("\\s+");
        List<Hit> inHeading = new ArrayList<>(), inText = new ArrayList<>();
        for (Page page : pages) {
            String heading = page.title();
            StringBuilder text = new StringBuilder();
            for (int i = 0; i <= page.blocks.size(); i++) {
                Block block = i < page.blocks.size() ? page.blocks.get(i) : null;
                if (block == null || block instanceof Heading && !text.isEmpty()) {
                    boolean titled = hasAll(heading, words);
                    if (titled || hasAll(heading + " " + text, words)) {
                        (titled ? inHeading : inText).add(new Hit(new Target(page.file, heading.equals(page.title()) ? "" : anchor(heading)), page.title(), heading));
                    }
                    text.setLength(0);
                }
                if (block instanceof Heading next) {
                    heading = plain(next.text);
                }
                if (block != null) {
                    text.append(plain(block)).append(' ');
                }
            }
        }
        inHeading.addAll(inText);
        return inHeading;
    }

    private static boolean hasAll(String text, String[] words) {
        String lower = text.toLowerCase(Locale.ROOT);
        for (String word : words) {
            if (!lower.contains(word)) {
                return false;
            }
        }
        return true;
    }
}
