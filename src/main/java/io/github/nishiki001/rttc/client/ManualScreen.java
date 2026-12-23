package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.client.multiblock.StructureView;
import io.github.nishiki001.rttc.content.manual.Manual.Target;
import io.github.nishiki001.rttc.content.manual.Manual;
import io.github.nishiki001.rttc.mixin.client.ClientAdvancementsAccessor;
import io.github.nishiki001.rttc.multiblock.MultiblockController;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.util.PngInfo;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/** Shows the wiki's pages, which are files in the assets. Recipes become crafting grids. */
final class ManualScreen extends Screen {
    static final KeyMapping KEY = new KeyMapping("key.rttc.manual", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H, "key.categories.rttc");

    private static final int MARGIN = 10, SIDEBAR = 104, HEADER = 22, LINE = 10, PAD = 6, SLOT = 18, BAR = 6, MAX_WIDTH = 520;
    private static final int TEXT = 0x3A3024, TITLE = 0x20180C, LINK = 0x2347A8, GREY = 0xFFC6C6C6, PAPER = 0xFFEBE1C8, SHADE = 0xFFDACDAC, FRAME = 0xFFB8A67E, DARK = 0xFF373737, SLOT_GREY = 0xFF8B8B8B;
    private static final int DONE = 0xFF3F8F2F, FADED = 0x857A66, BOX = 9;
    /** How far down each column of a tick begins, from left to right in its box. */
    private static final int[] TICK = {3, 4, 5, 4, 3, 2, 1, 0, -1};
    private static final int STEP = 30;
    private static final int STRUCTURE = 130, BUTTON = 14;

    /** One line of text or a row of slots, at its place on the whole page. */
    private record Piece(int x, int y, int scale, @Nullable FormattedCharSequence text, List<ItemStack> slots) {}

    /** At its place on the page. file is a texture. */
    private record Image(int x, int y, int width, int height, ResourceLocation file) {}

    /** A multiblock that can be turned with the mouse. A click on its buttons takes layers off or puts them back. */
    private static final class Structure {
        private final StructureView view;
        private final int y, width, height;
        private int shown;

        private Structure(StructureView view, int y, int width, int height) {
            this.view = view;
            this.y = y;
            this.width = width;
            this.height = height;
            this.shown = view.layers();
        }

        private void show(int layers) {
            this.shown = Mth.clamp(layers, 1, this.view.layers());
            this.view.showLayers(this.shown);
        }
    }

    /** A filled rectangle under the text. */
    private record Box(int x, int y, int width, int height, int colour) {}

    private record Visit(Target target, double scroll) {}

    // what was open last, also when it is opened again
    private static Target place = new Target(Manual.HOME, "");
    private static double scroll;
    private static final Deque<Visit> BACK = new ArrayDeque<>();

    @Nullable
    private final Screen parent;
    private final Map<String, Manual.Page> pages = new HashMap<>();
    private final Map<String, Item> items = new HashMap<>();
    private final List<Piece> pieces = new ArrayList<>(), contents = new ArrayList<>();
    private final List<Box> boxes = new ArrayList<>();
    private final List<Image> images = new ArrayList<>();
    private final List<Structure> structures = new ArrayList<>();
    @Nullable
    private Structure turning;
    private final Map<String, Integer> anchors = new HashMap<>();
    private int contentsHeight;
    private int left, right, top, bottom, textLeft, textRight, height2;
    private double contentsScroll;
    private boolean dragging;
    private String query;
    private EditBox search;

    private ManualScreen(@Nullable Screen parent, String query) {
        super(Component.translatable("item.rttc.manual"));
        this.parent = parent;
        this.query = query;
        Minecraft.getInstance().getResourceManager().listResources(Manual.FOLDER.substring(0, Manual.FOLDER.length() - 1), file -> file.getPath().endsWith(".md")).forEach((file, resource) -> {
            if (file.getNamespace().equals(RTTC.MODID)) {
                String name = file.getPath().substring(Manual.FOLDER.length());
                this.pages.put(name, read(file, name, resource));
            }
        });
        for (Item item : BuiltInRegistries.ITEM) {
            this.items.putIfAbsent(item.getDescription().getString(), item);
        }
    }

    private static Manual.Page read(ResourceLocation file, String name, Resource resource) {
        try (BufferedReader reader = resource.openAsReader()) {
            return Manual.parse(name, reader.lines().toList());
        } catch (IOException e) {
            RTTC.LOGGER.error("Can't read {}", file, e);
            return new Manual.Page(name, List.of());
        }
    }

    /** At the page that was open last. */
    static void open() {
        Minecraft.getInstance().setScreen(new ManualScreen(Minecraft.getInstance().screen, ""));
    }

    static void onTick(ClientTickEvent.Post event) {
        while (KEY.consumeClick()) {
            open();
        }
    }

    /** Over an item in an inventory it opens what the manual says about it. */
    static void onKey(ScreenEvent.KeyPressed.Post event) {
        if (event.getScreen() instanceof AbstractContainerScreen<?> screen && KEY.matches(event.getKeyCode(), event.getScanCode())) {
            ItemStack stack = screen.getSlotUnderMouse() == null ? ItemStack.EMPTY : screen.getSlotUnderMouse().getItem();
            ManualScreen manual = new ManualScreen(screen, "");
            if (!stack.isEmpty()) {
                manual.lookUp(stack.getItem().getDescription().getString());
            }
            Minecraft.getInstance().setScreen(manual);
        }
    }

    /** Straight to the place that explains it, if there is just one with this heading, and else a list. */
    private void lookUp(String name) {
        List<Manual.Hit> exact = Manual.search(sorted(), name).stream().filter(hit -> hit.heading().equalsIgnoreCase(name) && !hit.target().file().equals(Manual.RECIPES)).toList();
        if (exact.size() == 1) {
            BACK.push(new Visit(place, scroll));
            place = exact.getFirst().target();
            scroll = -1;
        } else {
            this.query = name;
        }
    }

    /** In the order of the contents, without those. */
    private List<Manual.Page> sorted() {
        List<Manual.Page> sorted = new ArrayList<>();
        for (Target target : listed()) {
            Manual.Page page = this.pages.get(target.file());
            if (page != null) {
                sorted.add(page);
            }
        }
        return sorted;
    }

    private List<Target> listed() {
        List<Target> targets = new ArrayList<>();
        for (Manual.Block block : this.pages.getOrDefault(Manual.CONTENTS, new Manual.Page("", List.of())).blocks()) {
            Manual.inline(block instanceof Manual.Paragraph line ? line.text() : "", s -> s).visit((style, text) -> {
                if (style.getClickEvent() != null) {
                    targets.add(Target.of(style.getClickEvent().getValue(), Manual.CONTENTS));
                }
                return Optional.empty();
            }, Style.EMPTY);
        }
        return targets;
    }

    @Override
    protected void init() {
        int wide = Math.min(this.width - 2 * MARGIN, MAX_WIDTH);
        this.left = (this.width - wide) / 2;
        this.right = this.left + wide;
        this.top = MARGIN;
        this.bottom = this.height - MARGIN;
        this.textLeft = this.left + SIDEBAR + 2 * PAD;
        this.textRight = this.right - 2 * PAD - BAR;
        this.search = new EditBox(this.font, this.left + PAD, this.top + PAD, SIDEBAR, 14, Component.translatable("gui.rttc.manual.search"));
        this.search.setHint(Component.translatable("gui.rttc.manual.search"));
        this.search.setValue(this.query);
        this.search.setResponder(text -> {
            this.query = text;
            scroll = 0;
            layOut();
        });
        addRenderableWidget(this.search);
        this.contents.clear();
        int y = 0;
        for (Manual.Block block : this.pages.getOrDefault(Manual.CONTENTS, new Manual.Page("", List.of())).blocks()) {
            if (block instanceof Manual.Heading heading) { // of a group of pages
                y = contents(Component.literal(Manual.plain(heading.text())).withStyle(s -> s.withBold(true).withColor(TITLE)), 0, y == 0 ? 0 : y + 5);
            } else if (block instanceof Manual.Paragraph line) {
                Component text = Manual.inline(line.text(), style -> {
                    boolean open = Target.of(style.getClickEvent().getValue(), Manual.CONTENTS).file().equals(place.file());
                    return style.withColor(open ? TITLE : LINK).withBold(open);
                });
                y = contents(text, 4, y);
            }
        }
        this.contentsHeight = y;
        layOut();
    }

    private int contents(Component text, int x, int y) {
        for (FormattedCharSequence line : this.font.split(text, SIDEBAR - 6 - x)) {
            this.contents.add(new Piece(x, y, 1, line, List.of()));
            y += LINE + 1;
        }
        return y;
    }

    private static Component link(String text, String target, boolean open) {
        return Component.literal(text).withStyle(Style.EMPTY.withColor(open ? TITLE : LINK).withBold(open).withClickEvent(new ClickEvent(ClickEvent.Action.CHANGE_PAGE, target)));
    }

    private static Component inline(String text) {
        return Manual.inline(text, style -> style.withColor(LINK).withUnderlined(true));
    }

    /** Works out where everything on the page goes. */
    private void layOut() {
        this.pieces.clear();
        this.boxes.clear();
        releaseImages();
        this.structures.clear();
        this.turning = null;
        this.anchors.clear();
        int y = 0;
        if (!this.query.isBlank()) {
            y = text(Component.translatable("gui.rttc.manual.found", this.query).withStyle(s -> s.withBold(true)), 0, y, 1) + 4;
            for (Manual.Hit hit : Manual.search(sorted(), this.query)) {
                String name = hit.page().equals(hit.heading()) ? hit.page() : hit.page() + " › " + hit.heading();
                y = text(link(name, hit.target().file() + "#" + hit.target().anchor(), false), 0, y, 1) + 2;
            }
        } else {
            for (Manual.Block block : this.pages.getOrDefault(place.file(), new Manual.Page("", List.of())).blocks()) {
                y = switch (block) {
                    case Manual.Heading heading -> heading(heading, y);
                    case Manual.Paragraph paragraph -> {
                        int indent = paragraph.indent() * 10;
                        if (!paragraph.mark().isEmpty()) {
                            this.pieces.add(new Piece(indent - 2 - this.font.width(paragraph.mark()), y, 1, FormattedCharSequence.forward(paragraph.mark(), Style.EMPTY), List.of()));
                        }
                        yield text(inline(paragraph.text()), indent, y, 1) + (paragraph.mark().isEmpty() ? 5 : 2);
                    }
                    case Manual.Table table -> isRecipe(table) ? recipe(table, y) : table(table, y);
                    case Manual.Picture picture -> picture.structure() == null ? image(picture, y) : structure(picture, y);
                    case Manual.Goals goals -> goals(goals, y);
                };
            }
        }
        this.height2 = y;
        if (scroll < 0) {
            scroll = this.anchors.getOrDefault(place.anchor(), 0);
        }
        scroll = Mth.clamp(scroll, 0, maxScroll());
    }

    private int heading(Manual.Heading heading, int y) {
        int from = y == 0 ? 0 : y + 6;
        this.anchors.putIfAbsent(Manual.anchor(heading.text()), from);
        int end = text(inline(heading.text()).copy().withStyle(s -> s.withBold(true).withColor(TITLE)), 0, from, heading.level() == 1 ? 2 : 1);
        if (heading.level() <= 2) {
            this.boxes.add(new Box(0, end, this.textRight - this.textLeft, 1, FRAME));
        }
        return end + 4;
    }

    private int text(FormattedText text, int x, int y, int scale) {
        for (FormattedCharSequence line : this.font.split(text, Math.max(20, (this.textRight - this.textLeft - x) / scale))) {
            this.pieces.add(new Piece(x, y, scale, line, List.of()));
            y += LINE * scale;
        }
        return y;
    }

    /** A box for each, with a tick in it once this player has done it. */
    private int goals(Manual.Goals goals, int y) {
        Set<ResourceLocation> done = done();
        int x = BOX + 8, top = y, count = (int) goals.advancements().stream().filter(name -> done.contains(RTTC.id(name))).count();
        y = text(Component.translatable("gui.rttc.manual.goals", count, goals.advancements().size()).withStyle(s -> s.withBold(true).withColor(TITLE)), 4, y + 4, 1) + 3;
        List<Box> ticks = new ArrayList<>();
        for (String name : goals.advancements()) {
            boolean ticked = done.contains(RTTC.id(name));
            ticks.add(new Box(4, y - 1, BOX, BOX, FRAME));
            ticks.add(new Box(5, y, BOX - 2, BOX - 2, PAPER));
            for (int i = 0; i < TICK.length && ticked; i++) {
                ticks.add(new Box(4 + i, y + TICK[i], 1, 3, DONE));
            }
            y = text(Component.translatable("advancements.rttc." + name + ".description").withStyle(s -> ticked ? s.withColor(FADED) : s), x, y, 1) + 2;
        }
        this.boxes.add(new Box(0, top, this.textRight - this.textLeft, y + 2 - top, SHADE));
        this.boxes.addAll(ticks);
        return y + 8;
    }

    private Set<ResourceLocation> done() {
        Set<ResourceLocation> done = new HashSet<>();
        if (this.minecraft.getConnection() != null) {
            ((ClientAdvancementsAccessor) this.minecraft.getConnection().getAdvancements()).rttc$progress().forEach((advancement, progress) -> {
                if (progress.isDone()) {
                    done.add(advancement.id());
                }
            });
        }
        return done;
    }

    private int image(Manual.Picture picture, int y) {
        ResourceLocation file = RTTC.id(Manual.FOLDER + picture.file());
        Optional<Resource> resource = this.minecraft.getResourceManager().getResource(file);
        if (resource.isPresent()) {
            try (InputStream stream = resource.get().open()) {
                PngInfo size = PngInfo.fromStream(stream);
                int width = Math.min(this.textRight - this.textLeft - 4, size.width()), height = width * size.height() / size.width();
                this.boxes.add(new Box(0, y, width + 4, height + 4, FRAME));
                this.images.add(new Image(2, y + 2, width, height, file));
                this.minecraft.getTextureManager().getTexture(file).setFilter(true, false); // it is shrunk, never drawn pixel by pixel
                y += height + 6;
            } catch (IOException e) {
                RTTC.LOGGER.error("Can't read {}", file, e);
            }
        }
        return caption(picture, y);
    }

    private int caption(Manual.Picture picture, int y) {
        return text(inline(picture.caption()).copy().withStyle(s -> s.withItalic(true)), 2, y, 1) + 6;
    }

    /** With what it takes at its right. */
    private int structure(Manual.Picture picture, int y) {
        Block block = BuiltInRegistries.BLOCK.get(RTTC.id(picture.structure()));
        if (!(block instanceof MultiblockController controller)) {
            return caption(picture, y);
        }
        int full = this.textRight - this.textLeft, width = full - SLOT - 4;
        List<ItemStack> needed = new ArrayList<>(List.of(new ItemStack(block)));
        controller.multiblock().materials().forEach((part, count) -> needed.add(new ItemStack(part, count)));
        int height = Math.max(needed.size() * SLOT + 4, Math.min(STRUCTURE, viewHeight() - 2 * PAD)); // small windows see all of it, too
        this.boxes.add(new Box(0, y, full, height, SHADE));
        this.structures.add(new Structure(new StructureView(block, controller.multiblock()), y, width, height));
        for (int i = 0; i < needed.size(); i++) {
            this.pieces.add(new Piece(width + 2, y + 2 + i * SLOT, 1, null, List.of(needed.get(i))));
        }
        return caption(picture, y + height + 2);
    }

    /** Up to 3 by 3, without a header, and nothing in it but items. */
    private boolean isRecipe(Manual.Table table) {
        return !table.hasHeader() && table.rows().getFirst().size() <= 3 && table.rows().size() <= 4
                && table.rows().stream().flatMap(List::stream).allMatch(cell -> cell.isEmpty() || this.items.containsKey(Manual.plain(cell)));
    }

    private int recipe(Manual.Table table, int y) {
        for (List<String> row : table.rows().subList(1, table.rows().size())) {
            List<ItemStack> slots = row.stream().map(cell -> new ItemStack(this.items.getOrDefault(Manual.plain(cell), Items.AIR))).toList();
            this.pieces.add(new Piece(0, y, 1, null, slots));
            y += SLOT;
        }
        return y + 6;
    }

    private int table(Manual.Table table, int y) {
        int columns = table.rows().getFirst().size(), room = this.textRight - this.textLeft - columns * 2 * 3;
        int[] natural = new int[columns], widths = new int[columns];
        int sum = 0;
        for (int c = 0; c < columns; c++) {
            for (List<String> row : table.rows()) {
                natural[c] = Math.max(natural[c], c < row.size() ? this.font.width(inline(row.get(c)).copy().withStyle(s -> s.withBold(true))) + 1 : 0);
            }
            sum += natural[c];
        }
        // narrow columns keep their width, and the wide ones share the rest
        int left = room, wide = sum;
        for (int c = 0; c < columns; c++) {
            widths[c] = natural[c];
            if (sum > room && natural[c] <= room / columns) {
                left -= natural[c];
                wide -= natural[c];
            }
        }
        for (int c = 0; c < columns && sum > room; c++) {
            if (natural[c] > room / columns) {
                widths[c] = left * natural[c] / wide;
            }
        }
        boolean header = table.hasHeader();
        for (int r = header ? 0 : 1; r < table.rows().size(); r++) {
            List<String> row = table.rows().get(r);
            int x = 0, end = y + LINE;
            for (int c = 0; c < columns && c < row.size(); c++) {
                Component cell = r == 0 ? inline(row.get(c)).copy().withStyle(s -> s.withBold(true)) : inline(row.get(c));
                int lineY = y + 2;
                for (FormattedCharSequence line : this.font.split(cell, Math.max(20, widths[c]))) {
                    this.pieces.add(new Piece(x + 3, lineY, 1, line, List.of()));
                    lineY += LINE;
                }
                end = Math.max(end, lineY);
                x += widths[c] + 6;
            }
            if (r % 2 == 0) {
                this.boxes.add(new Box(0, y, x, end - y, SHADE));
            }
            y = end;
        }
        return y + 6;
    }

    private int viewTop() {
        return this.top + HEADER;
    }

    private int viewHeight() {
        return this.bottom - PAD - viewTop() - 2 * PAD;
    }

    private int maxScroll() {
        return Math.max(0, this.height2 - viewHeight());
    }

    private int maxContentsScroll() {
        return Math.max(0, this.contentsHeight - viewHeight());
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderTransparentBackground(graphics);
        graphics.fill(this.left - 1, this.top - 1, this.right + 1, this.bottom + 1, 0xFF000000);
        graphics.fill(this.left, this.top, this.right, this.bottom, 0xFFFFFFFF);
        graphics.fill(this.left + 2, this.top + 2, this.right, this.bottom, 0xFF555555);
        graphics.fill(this.left + 2, this.top + 2, this.right - 2, this.bottom - 2, GREY);
        paper(graphics, this.left + PAD, this.left + PAD + SIDEBAR);
        paper(graphics, this.textLeft - PAD, this.right - PAD);
    }

    private void paper(GuiGraphics graphics, int from, int to) {
        graphics.fill(from, viewTop(), to, this.bottom - PAD, DARK);
        graphics.fill(from + 1, viewTop() + 1, to, this.bottom - PAD, 0xFFFFFFFF);
        graphics.fill(from + 1, viewTop() + 1, to - 1, this.bottom - PAD - 1, PAPER);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawString(this.font, BACK.isEmpty() ? Component.empty() : Component.translatable("gui.rttc.manual.back"), this.textLeft, this.top + PAD + 3, isOverBack(mouseX, mouseY) ? LINK : TEXT, false);
        graphics.enableScissor(this.left + PAD, viewTop() + 1, this.right - PAD - 1, this.bottom - PAD - 1);
        int contentsY = viewTop() + PAD - (int) this.contentsScroll;
        for (Piece piece : this.contents) {
            graphics.drawString(this.font, piece.text, this.left + PAD + 4, contentsY + piece.y, TEXT, false);
        }
        graphics.disableScissor();
        graphics.enableScissor(this.textLeft - PAD, viewTop() + 1, this.right - PAD - 1, this.bottom - PAD - 1);
        int from = viewTop() + PAD - (int) scroll;
        for (Box box : this.boxes) {
            graphics.fill(this.textLeft + box.x, from + box.y, this.textLeft + box.x + box.width, from + box.y + box.height, box.colour);
        }
        for (Image image : this.images) {
            if (from + image.y < this.bottom && from + image.y + image.height > viewTop()) {
                graphics.blit(image.file, this.textLeft + image.x, from + image.y, 0, 0, image.width, image.height, image.width, image.height);
            }
        }
        for (Structure structure : this.structures) {
            int y = from + structure.y;
            if (y < this.bottom && y + structure.height > viewTop()) {
                structure.view.render(graphics, this.textLeft, y, structure.width, structure.height);
                graphics.pose().pushPose();
                graphics.pose().translate(0, 0, 200); // in front of the blocks
                Component layers = Component.translatable("gui.rttc.manual.layers", structure.shown, structure.view.layers());
                graphics.drawString(this.font, "-", this.textLeft + 5, y + 4, structure.shown > 1 ? LINK : FRAME & 0xFFFFFF, false);
                graphics.drawString(this.font, "+", this.textLeft + BUTTON + 5, y + 4, structure.shown < structure.view.layers() ? LINK : FRAME & 0xFFFFFF, false);
                graphics.drawString(this.font, layers, this.textLeft + 2 * BUTTON + 4, y + 4, TEXT, false);
                graphics.pose().popPose();
            }
        }
        for (Piece piece : this.pieces) {
            int y = from + piece.y;
            if (y < viewTop() - 2 * SLOT || y > this.bottom) {
                continue;
            }
            if (piece.text != null) {
                graphics.pose().pushPose();
                graphics.pose().translate(this.textLeft + piece.x, y, 0);
                graphics.pose().scale(piece.scale, piece.scale, 1);
                graphics.drawString(this.font, piece.text, 0, 0, TEXT, false);
                graphics.pose().popPose();
            }
            for (int i = 0; i < piece.slots.size(); i++) {
                int x = this.textLeft + piece.x + i * SLOT;
                graphics.fill(x, y, x + SLOT, y + SLOT, DARK);
                graphics.fill(x + 1, y + 1, x + SLOT, y + SLOT, 0xFFFFFFFF);
                graphics.fill(x + 1, y + 1, x + SLOT - 1, y + SLOT - 1, SLOT_GREY);
                graphics.renderItem(piece.slots.get(i), x + 1, y + 1);
                graphics.renderItemDecorations(this.font, piece.slots.get(i), x + 1, y + 1);
            }
        }
        graphics.disableScissor();
        if (maxScroll() > 0) {
            int bar = barHeight(), y = viewTop() + 1 + (int) ((viewSpan() - bar) * scroll / maxScroll()), x = this.right - PAD - 1 - BAR;
            graphics.fill(x, viewTop() + 1, x + BAR, this.bottom - PAD - 1, SHADE);
            graphics.fill(x, y, x + BAR, y + bar, FRAME);
        }
        ItemStack item = itemAt(mouseX, mouseY);
        if (!item.isEmpty()) {
            graphics.renderTooltip(this.font, item, mouseX, mouseY);
        }
    }

    private int viewSpan() {
        return this.bottom - PAD - viewTop() - 2;
    }

    private int barHeight() {
        return Math.max(16, viewSpan() * viewHeight() / Math.max(1, this.height2));
    }

    private boolean isOverBack(double x, double y) {
        return !BACK.isEmpty() && x >= this.textLeft && x < this.textLeft + 60 && y >= this.top + 2 && y < viewTop();
    }

    private boolean isInView(double y) {
        return y > viewTop() && y < this.bottom - PAD;
    }

    private ItemStack itemAt(double x, double y) {
        double pageY = y - viewTop() - PAD + (int) scroll;
        for (Piece piece : this.pieces) {
            int column = Mth.floor((x - this.textLeft - piece.x) / SLOT);
            if (isInView(y) && column >= 0 && column < piece.slots.size() && pageY >= piece.y && pageY < piece.y + SLOT) {
                return piece.slots.get(column);
            }
        }
        return ItemStack.EMPTY;
    }

    @Nullable
    private Structure structureAt(double x, double y) {
        double pageY = y - viewTop() - PAD + (int) scroll;
        return this.structures.stream().filter(s -> isInView(y) && x >= this.textLeft && x < this.textLeft + s.width && pageY >= s.y && pageY < s.y + s.height).findFirst().orElse(null);
    }

    @Nullable
    private Style styleAt(double x, double y) {
        if (!isInView(y)) {
            return null;
        }
        boolean inContents = x < this.left + PAD + SIDEBAR;
        double pageX = x - (inContents ? this.left + PAD + 4 : this.textLeft), pageY = y - viewTop() - PAD + (int) (inContents ? this.contentsScroll : scroll);
        for (Piece piece : inContents ? this.contents : this.pieces) {
            if (piece.text != null && pageY >= piece.y && pageY < piece.y + LINE * piece.scale && pageX >= piece.x && pageX < piece.x + this.font.width(piece.text) * piece.scale) {
                return this.font.getSplitter().componentStyleAtWidth(piece.text, (int) (pageX - piece.x) / piece.scale);
            }
        }
        return null;
    }

    private void go(Target target) {
        BACK.push(new Visit(place, scroll));
        place = target;
        scroll = -1;
        reopen();
    }

    private void goBack() {
        if (!BACK.isEmpty()) {
            Visit visit = BACK.pop();
            place = visit.target;
            scroll = visit.scroll;
            reopen();
        }
    }

    private void reopen() {
        this.query = "";
        rebuildWidgets();
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (isOverBack(x, y)) {
            goBack();
            return true;
        }
        if (maxScroll() > 0 && isInView(y) && x >= this.right - PAD - 1 - BAR && x < this.right - PAD) {
            this.dragging = true;
            return mouseDragged(x, y, button, 0, 0);
        }
        Structure structure = structureAt(x, y);
        if (structure != null) {
            int which = (int) (x - this.textLeft) / BUTTON;
            if (y - viewTop() - PAD + (int) scroll - structure.y < BUTTON && which < 2) {
                structure.show(structure.shown + (which == 0 ? -1 : 1));
            } else {
                this.turning = structure;
            }
            return true;
        }
        Style style = styleAt(x, y);
        if (style != null && style.getClickEvent() != null) {
            if (style.getClickEvent().getAction() == ClickEvent.Action.OPEN_URL) {
                return handleComponentClicked(style); // vanilla asks first
            }
            go(Target.of(style.getClickEvent().getValue(), place.file()));
            return true;
        }
        ItemStack item = itemAt(x, y);
        if (!item.isEmpty()) {
            double before = scroll;
            Target from = place;
            lookUp(item.getItem().getDescription().getString());
            if (this.query.isEmpty()) {
                rebuildWidgets();
            } else {
                BACK.push(new Visit(from, before));
                scroll = 0;
                rebuildWidgets();
            }
            return true;
        }
        return super.mouseClicked(x, y, button);
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        this.dragging = false;
        this.turning = null;
        return super.mouseReleased(x, y, button);
    }

    @Override
    public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        if (this.turning != null) {
            this.turning.view.drag(dx, dy);
            return true;
        }
        if (!this.dragging) {
            return super.mouseDragged(x, y, button, dx, dy);
        }
        scroll = Mth.clamp((y - viewTop() - barHeight() / 2.0) / Math.max(1, viewSpan() - barHeight()), 0, 1) * maxScroll();
        return true;
    }

    @Override
    public boolean mouseScrolled(double x, double y, double dx, double dy) {
        if (x < this.left + PAD + SIDEBAR) {
            this.contentsScroll = Mth.clamp(this.contentsScroll - dy * STEP, 0, maxContentsScroll());
        } else {
            scroll = Mth.clamp(scroll - dy * STEP, 0, maxScroll());
        }
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        if (super.keyPressed(key, scanCode, modifiers)) {
            return true;
        }
        if (this.search.isFocused()) {
            return false;
        }
        switch (key) {
            case GLFW.GLFW_KEY_PAGE_DOWN, GLFW.GLFW_KEY_SPACE -> scroll = Math.min(maxScroll(), scroll + viewHeight() - LINE);
            case GLFW.GLFW_KEY_PAGE_UP -> scroll = Math.max(0, scroll - viewHeight() + LINE);
            case GLFW.GLFW_KEY_HOME -> scroll = 0;
            case GLFW.GLFW_KEY_END -> scroll = maxScroll();
            case GLFW.GLFW_KEY_BACKSPACE -> goBack();
            default -> {
                if (!KEY.matches(key, scanCode) && !this.minecraft.options.keyInventory.matches(key, scanCode)) {
                    return false;
                }
                onClose();
            }
        }
        return true;
    }

    /** The pictures are only kept while their page is open. */
    private void releaseImages() {
        this.images.forEach(image -> this.minecraft.getTextureManager().release(image.file));
        this.images.clear();
    }

    @Override
    public void removed() {
        releaseImages();
    }

    /** Back to the inventory it was opened from. */
    @Override
    public void onClose() {
        this.minecraft.setScreen(this.parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
