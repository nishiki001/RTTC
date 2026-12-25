package io.github.nishiki001.rttc.client;

import com.mojang.datafixers.util.Pair;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.desk.DeskMenu;
import io.github.nishiki001.rttc.content.desk.DeskPayloads;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/** The stock by name, with a search, and a crafting grid at its left. The server does what is clicked. Drawn by scripts/art/stock_screen.py. */
public class StoreDeskScreen extends MachineScreen<DeskMenu> {
    private static final WidgetSprites CLEAR = new WidgetSprites(RTTC.id("workbench/clear"), RTTC.id("workbench/clear_highlighted"));
    private static final int COLUMNS = 9, ROWS = 5, CELL = 18;
    private static final int BAR_X = DeskMenu.STOCK_X + COLUMNS * CELL + 1, BAR_WIDTH = 6, HANDLE = 15;

    /** What there is to say about an order, below the grid. */
    private static final int NOTE_Y = 122, NOTE_WIDTH = 72, NOTE_HEIGHT = 82, GREEN = 0xFF55FF55, YELLOW = 0xFFFFE14D;

    private final int light, dark;
    private EditBox search;
    private Button cancel;
    private List<Integer> shown = List.of();
    private int row, updates = -1;
    private boolean dragging;

    private StoreDeskScreen(DeskMenu menu, Inventory inventory, Component title, String texture, int light, int dark) {
        super(menu, inventory, title, RTTC.id("textures/gui/" + texture + ".png"));
        this.light = light;
        this.dark = dark;
        this.imageWidth = 254;
        this.imageHeight = 204;
        this.inventoryLabelX = DeskMenu.STOCK_X;
        this.inventoryLabelY = 111;
    }

    static StoreDeskScreen wooden(DeskMenu menu, Inventory inventory, Component title) {
        return new StoreDeskScreen(menu, inventory, title, "store_desk", 0xFFDEBE82, 0xFF34260F);
    }

    static StoreDeskScreen titanium(DeskMenu menu, Inventory inventory, Component title) {
        return new StoreDeskScreen(menu, inventory, title, "quantum_storage", OrderScreen.LIGHT, OrderScreen.DARK);
    }

    @Override
    protected void init() {
        super.init();
        this.titleLabelX = 8;
        String before = this.search == null ? "" : this.search.getValue();
        this.search = new EditBox(this.font, this.leftPos + 148, this.topPos + 4, 98, 13, Component.translatable("gui.rttc.manual.search"));
        this.search.setHint(Component.translatable("gui.rttc.manual.search"));
        this.search.setValue(before);
        this.search.setResponder(text -> {
            this.row = 0;
            list();
        });
        addRenderableWidget(this.search);
        Component clear = Component.translatable("gui.rttc.store_desk.clear");
        ImageButton button = new ImageButton(this.leftPos + 9, this.topPos + 87, 12, 12, CLEAR, b -> this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, DeskMenu.CLEAR), clear);
        button.setTooltip(Tooltip.create(clear));
        addRenderableWidget(button);
        this.cancel = Button.builder(CommonComponents.GUI_CANCEL, b -> order(0, 0, false)).bounds(this.leftPos + 6, this.topPos + NOTE_Y + NOTE_HEIGHT - 20, NOTE_WIDTH - 12, 16).build();
        addRenderableWidget(this.cancel);
        list();
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        if (this.updates != this.menu.updates()) {
            list();
        }
    }

    private void list() {
        this.updates = this.menu.updates();
        String wanted = this.search.getValue().toLowerCase(Locale.ROOT).trim();
        this.shown = IntStream.range(0, this.menu.kinds()).filter(id -> this.menu.count(id) > 0 || this.menu.isOrderable(id)).boxed().filter(id -> name(id).toLowerCase(Locale.ROOT).contains(wanted))
                .sorted(Comparator.comparing(this::name).thenComparing(id -> id)).toList();
        this.row = Mth.clamp(this.row, 0, lastRow());
    }

    private String name(int id) {
        return this.menu.kind(id).getHoverName().getString();
    }

    /** That can be the first one to be seen. */
    private int lastRow() {
        return Math.max(0, Mth.positiveCeilDiv(this.shown.size(), COLUMNS) - ROWS);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        int id = kindAt(mouseX, mouseY);
        if (id >= 0 && this.menu.getCarried().isEmpty()) {
            ItemStack kind = this.menu.kind(id);
            List<Component> lines = new ArrayList<>(getTooltipFromContainerItem(kind));
            lines.add(Component.translatable("gui.rttc.store_desk.count", this.menu.count(id)).withStyle(ChatFormatting.GRAY));
            if (this.menu.isOrderable(id)) {
                if (this.menu.kept(id) > 0) {
                    lines.add(Component.translatable("gui.rttc.order.kept", this.menu.kept(id)).withStyle(ChatFormatting.YELLOW));
                }
                lines.add(Component.translatable("gui.rttc.order.hint").withStyle(ChatFormatting.GREEN));
            }
            g.renderTooltip(this.font, lines, kind.getTooltipImage(), kind, mouseX, mouseY);
        }
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        super.renderBg(g, partialTick, mouseX, mouseY);
        int left = this.leftPos + DeskMenu.STOCK_X, top = this.topPos + DeskMenu.STOCK_Y;
        for (int i = 0; i < ROWS * COLUMNS && this.row * COLUMNS + i < this.shown.size(); i++) {
            int id = this.shown.get(this.row * COLUMNS + i), x = left + i % COLUMNS * CELL, y = top + i / COLUMNS * CELL;
            g.renderFakeItem(this.menu.kind(id), x, y);
            g.renderItemDecorations(this.font, this.menu.kind(id), x, y, "");
            count(g, this.menu.count(id), x, y);
            if (this.menu.isOrderable(id)) {
                g.pose().pushPose();
                g.pose().translate(0, 0, 200);
                g.drawString(this.font, "+", x, y - 1, this.menu.kept(id) > 0 ? YELLOW : GREEN);
                g.pose().popPose();
            }
        }
        if (this.menu.kinds() == 0) {
            g.drawWordWrap(this.font, Component.translatable("gui.rttc.store_desk.empty"), left + 4, top + 4, COLUMNS * CELL - 8, 0xFFFFFFFF);
        }
        if (this.menu.orderText() != null) {
            int x = this.leftPos, y = this.topPos + NOTE_Y;
            g.fill(x, y, x + NOTE_WIDTH, y + NOTE_HEIGHT, this.dark);
            g.fill(x + 1, y + 1, x + NOTE_WIDTH - 1, y + NOTE_HEIGHT - 1, this.light);
            g.drawWordWrap(this.font, this.menu.orderText(), x + 4, y + 4, NOTE_WIDTH - 6, this.dark);
        }
        this.cancel.visible = this.menu.isOrderRunning();
        int handle = this.topPos + DeskMenu.STOCK_Y + (lastRow() == 0 ? 0 : this.row * (ROWS * CELL - 2 - HANDLE) / lastRow());
        g.fill(this.leftPos + BAR_X, handle, this.leftPos + BAR_X + BAR_WIDTH, handle + HANDLE, this.dark);
        g.fill(this.leftPos + BAR_X, handle, this.leftPos + BAR_X + BAR_WIDTH - 1, handle + HANDLE - 1, this.light);
        int hovered = cellAt(mouseX, mouseY);
        if (hovered >= 0) {
            renderSlotHighlight(g, left + hovered % COLUMNS * CELL, top + hovered / COLUMNS * CELL, 0);
        }
    }

    /** Small, or five digits wouldn't fit. */
    private void count(GuiGraphics g, int count, int x, int y) {
        if (count <= 1) {
            return;
        }
        String text = count < 10_000 ? Integer.toString(count) : count < 1_000_000 ? count / 1000 + "k" : count / 1_000_000 + "M";
        float scale = text.length() > 2 ? 0.666F : 1;
        g.pose().pushPose();
        g.pose().translate(x + 17 - this.font.width(text) * scale, y + 17 - 8 * scale, 200);
        g.pose().scale(scale, scale, 1);
        g.drawString(this.font, text, 0, 0, 0xFFFFFF);
        g.pose().popPose();
    }

    /** From 0, whatever is in it, or -1. */
    private int cellAt(double mouseX, double mouseY) {
        double x = mouseX - this.leftPos - DeskMenu.STOCK_X + 1, y = mouseY - this.topPos - DeskMenu.STOCK_Y + 1;
        return x < 0 || y < 0 || x >= COLUMNS * CELL || y >= ROWS * CELL ? -1 : (int) x / CELL + (int) y / CELL * COLUMNS;
    }

    /** Its number, or -1. */
    private int kindAt(double mouseX, double mouseY) {
        int cell = cellAt(mouseX, mouseY);
        return cell < 0 || this.row * COLUMNS + cell >= this.shown.size() ? -1 : this.shown.get(this.row * COLUMNS + cell);
    }

    /** For JEI: what is under the mouse, and where. */
    @Nullable
    public Pair<ItemStack, Rect2i> stockAt(double mouseX, double mouseY) {
        int id = kindAt(mouseX, mouseY), cell = cellAt(mouseX, mouseY);
        return id < 0 ? null : Pair.of(this.menu.kind(id), new Rect2i(this.leftPos + DeskMenu.STOCK_X + cell % COLUMNS * CELL, this.topPos + DeskMenu.STOCK_Y + cell / COLUMNS * CELL, 16, 16));
    }

    private boolean isOnBar(double mouseX, double mouseY) {
        return isHovering(BAR_X, DeskMenu.STOCK_Y, BAR_WIDTH, ROWS * CELL - 2, mouseX, mouseY);
    }

    private void drag(double mouseY) {
        double at = (mouseY - this.topPos - DeskMenu.STOCK_Y - HANDLE / 2.0) / (ROWS * CELL - 2 - HANDLE);
        this.row = Mth.clamp((int) Math.round(at * lastRow()), 0, lastRow());
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (isOnBar(mouseX, mouseY)) {
            this.dragging = true;
            drag(mouseY);
            return true;
        }
        int over = kindAt(mouseX, mouseY);
        if (over >= 0 && this.menu.isOrderable(over) && this.menu.getCarried().isEmpty() && (button == GLFW.GLFW_MOUSE_BUTTON_MIDDLE || this.menu.count(over) == 0)) {
            this.minecraft.setScreen(new OrderScreen(this, this.menu.kind(over), this.menu.kept(over), (amount, keep) -> order(over, amount, keep)));
            return true;
        }
        if (cellAt(mouseX, mouseY) >= 0 && button <= GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
            setFocused(null);
            boolean right = button == GLFW.GLFW_MOUSE_BUTTON_RIGHT;
            int id = kindAt(mouseX, mouseY);
            if (!this.menu.getCarried().isEmpty()) {
                send(id, right ? DeskPayloads.Action.PUT_ONE : DeskPayloads.Action.PUT_ALL);
            } else if (id >= 0) {
                send(id, hasShiftDown() ? DeskPayloads.Action.TAKE_HOME : right ? DeskPayloads.Action.TAKE_HALF : DeskPayloads.Action.TAKE_STACK);
            }
            return true;
        }
        if (!this.search.isMouseOver(mouseX, mouseY)) {
            setFocused(null);
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void order(int id, int amount, boolean keep) {
        PacketDistributor.sendToServer(new DeskPayloads.Order(this.menu.containerId, id, amount, keep));
    }

    private void send(int id, DeskPayloads.Action action) {
        PacketDistributor.sendToServer(new DeskPayloads.Click(this.menu.containerId, Math.max(0, id), action));
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (this.dragging) {
            drag(mouseY);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        this.dragging = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (cellAt(mouseX, mouseY) >= 0 || isOnBar(mouseX, mouseY)) {
            this.row = Mth.clamp(this.row - (int) Math.signum(scrollY), 0, lastRow());
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    /** Letters are for the search while somebody types in it, also the one that closes screens. */
    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        if (this.search.isFocused() && key != GLFW.GLFW_KEY_ESCAPE) {
            this.search.keyPressed(key, scanCode, modifiers);
            return true;
        }
        return super.keyPressed(key, scanCode, modifiers);
    }
}
