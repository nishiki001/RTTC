package io.github.nishiki001.rttc.client;

import com.mojang.datafixers.util.Pair;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.pipe.RequestMenu;
import io.github.nishiki001.rttc.content.pipe.RequestPayloads;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/** Everything that there is by name, with a search. A click orders it. The orders are at the left. */
public class RequestScreen extends MachineScreen<RequestMenu> {
    private static final WidgetSprites CANCEL = new WidgetSprites(RTTC.id("workbench/clear"), RTTC.id("workbench/clear_highlighted"));
    private static final ResourceLocation BACKGROUND = RTTC.id("panel/background"), SLOT = RTTC.id("electric/slot");
    private static final int COLUMNS = 9, ROWS = 5, CELL = 18;
    private static final int BAR_X = RequestMenu.STOCK_X + COLUMNS * CELL + 1, BAR_WIDTH = 6, HANDLE = 15;

    private static final int ORDER_X = 8, ORDER_Y = 19, NOTE_Y = 130, NOTE_WIDTH = 64, GREEN = 0xFF55FF55, RED = 0xFFA02020, INK = 0xFF404040;

    private EditBox search;
    private final List<ImageButton> cancels = new ArrayList<>();
    private List<RequestPayloads.Entry> shown = List.of();
    private int row, updates = -1;
    private boolean dragging;

    RequestScreen(RequestMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, BACKGROUND);
        this.imageWidth = 254;
        this.imageHeight = 204;
        this.inventoryLabelX = RequestMenu.STOCK_X;
        this.inventoryLabelY = 111;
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
        this.cancels.clear();
        for (int i = 0; i < RequestMenu.ORDERS; i++) {
            int number = i;
            ImageButton cancel = new ImageButton(this.leftPos + ORDER_X + 52, this.topPos + ORDER_Y + i * CELL + 2, 12, 12, CANCEL, b -> order(number, 0, BlockPos.ZERO), CommonComponents.GUI_CANCEL);
            cancel.setTooltip(Tooltip.create(CommonComponents.GUI_CANCEL));
            this.cancels.add(addRenderableWidget(cancel));
        }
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
        this.shown = this.menu.kinds().stream().filter(entry -> (entry.count() > 0 || entry.made()) && name(entry).toLowerCase(Locale.ROOT).contains(wanted))
                .sorted(Comparator.comparing(RequestScreen::name).thenComparing(RequestPayloads.Entry::id)).toList();
        for (int i = 0; i < this.cancels.size(); i++) {
            this.cancels.get(i).visible = i < this.menu.orders().size();
        }
        this.row = Mth.clamp(this.row, 0, lastRow());
    }

    private static String name(RequestPayloads.Entry entry) {
        return entry.kind().getHoverName().getString();
    }

    /** That can be the first one to be seen. */
    private int lastRow() {
        return Math.max(0, Mth.positiveCeilDiv(this.shown.size(), COLUMNS) - ROWS);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        RequestPayloads.Entry entry = entryAt(mouseX, mouseY);
        if (entry != null) {
            List<Component> lines = new ArrayList<>(getTooltipFromContainerItem(entry.kind()));
            lines.add(Component.translatable("gui.rttc.request_pipe.count", entry.count()).withStyle(ChatFormatting.GRAY));
            if (entry.made()) {
                lines.add(Component.translatable("gui.rttc.request_pipe.made").withStyle(ChatFormatting.GREEN));
            }
            g.renderTooltip(this.font, lines, entry.kind().getTooltipImage(), entry.kind(), mouseX, mouseY);
        }
        for (int i = 0; i < this.menu.orders().size(); i++) {
            if (isHovering(ORDER_X, ORDER_Y + i * CELL, 50, 16, mouseX, mouseY)) {
                RequestPayloads.Running order = this.menu.orders().get(i);
                g.renderTooltip(this.font, Component.translatable("gui.rttc.request_pipe.running", order.here(), order.amount(), order.kind().getHoverName()), mouseX, mouseY);
            }
        }
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        g.blitSprite(BACKGROUND, this.leftPos, this.topPos, this.imageWidth, this.imageHeight);
        this.menu.slots.forEach(slot -> g.blitSprite(SLOT, this.leftPos + slot.x - 1, this.topPos + slot.y - 1, 18, 18));
        int left = this.leftPos + RequestMenu.STOCK_X, top = this.topPos + RequestMenu.STOCK_Y;
        for (int i = 0; i < ROWS * COLUMNS; i++) {
            int x = left + i % COLUMNS * CELL, y = top + i / COLUMNS * CELL;
            g.blitSprite(SLOT, x - 1, y - 1, 18, 18);
            if (this.row * COLUMNS + i < this.shown.size()) {
                RequestPayloads.Entry entry = this.shown.get(this.row * COLUMNS + i);
                g.renderFakeItem(entry.kind(), x, y);
                g.renderItemDecorations(this.font, entry.kind(), x, y, "");
                small(g, entry.count() <= 1 ? "" : shortened(entry.count()), x, y);
                if (entry.made()) {
                    g.pose().pushPose();
                    g.pose().translate(0, 0, 200);
                    g.drawString(this.font, "+", x, y - 1, GREEN);
                    g.pose().popPose();
                }
            }
        }
        if (this.menu.kinds().isEmpty()) {
            g.drawWordWrap(this.font, Component.translatable("gui.rttc.request_pipe.empty"), left + 4, top + 4, COLUMNS * CELL - 8, 0xFFFFFFFF);
        }
        for (int i = 0; i < this.menu.orders().size(); i++) {
            RequestPayloads.Running order = this.menu.orders().get(i);
            int x = this.leftPos + ORDER_X, y = this.topPos + ORDER_Y + i * CELL;
            g.renderFakeItem(order.kind(), x, y);
            g.pose().pushPose();
            g.pose().translate(x + 18, y + 5, 0);
            g.pose().scale(0.666F, 0.666F, 1);
            g.drawString(this.font, shortened(order.here()) + "/" + shortened(order.amount()), 0, 0, INK, false);
            g.pose().popPose();
        }
        if (this.menu.orders().isEmpty()) {
            g.drawWordWrap(this.font, Component.translatable("gui.rttc.request_pipe.hint"), this.leftPos + ORDER_X, this.topPos + ORDER_Y, NOTE_WIDTH, INK);
        }
        if (this.menu.note() != null) {
            g.drawWordWrap(this.font, this.menu.note(), this.leftPos + ORDER_X, this.topPos + NOTE_Y, NOTE_WIDTH, RED);
        }
        int handle = this.topPos + RequestMenu.STOCK_Y + (lastRow() == 0 ? 0 : this.row * (ROWS * CELL - 2 - HANDLE) / lastRow());
        g.fill(this.leftPos + BAR_X, handle, this.leftPos + BAR_X + BAR_WIDTH, handle + HANDLE, OrderScreen.DARK);
        g.fill(this.leftPos + BAR_X, handle, this.leftPos + BAR_X + BAR_WIDTH - 1, handle + HANDLE - 1, OrderScreen.LIGHT);
        int hovered = cellAt(mouseX, mouseY);
        if (hovered >= 0) {
            renderSlotHighlight(g, left + hovered % COLUMNS * CELL, top + hovered / COLUMNS * CELL, 0);
        }
    }

    private static String shortened(int count) {
        return count < 10_000 ? Integer.toString(count) : count < 1_000_000 ? count / 1000 + "k" : count / 1_000_000 + "M";
    }

    /** At the corner of an item, or five digits wouldn't fit. */
    private void small(GuiGraphics g, String text, int x, int y) {
        float scale = text.length() > 2 ? 0.666F : 1;
        g.pose().pushPose();
        g.pose().translate(x + 17 - this.font.width(text) * scale, y + 17 - 8 * scale, 200);
        g.pose().scale(scale, scale, 1);
        g.drawString(this.font, text, 0, 0, 0xFFFFFF);
        g.pose().popPose();
    }

    /** From 0, whatever is in it, or -1. */
    private int cellAt(double mouseX, double mouseY) {
        double x = mouseX - this.leftPos - RequestMenu.STOCK_X + 1, y = mouseY - this.topPos - RequestMenu.STOCK_Y + 1;
        return x < 0 || y < 0 || x >= COLUMNS * CELL || y >= ROWS * CELL ? -1 : (int) x / CELL + (int) y / CELL * COLUMNS;
    }

    @Nullable
    private RequestPayloads.Entry entryAt(double mouseX, double mouseY) {
        int cell = cellAt(mouseX, mouseY);
        return cell < 0 || this.row * COLUMNS + cell >= this.shown.size() ? null : this.shown.get(this.row * COLUMNS + cell);
    }

    /** For JEI: what is under the mouse, and where. */
    @Nullable
    public Pair<ItemStack, Rect2i> stockAt(double mouseX, double mouseY) {
        RequestPayloads.Entry entry = entryAt(mouseX, mouseY);
        int cell = cellAt(mouseX, mouseY);
        return entry == null ? null : Pair.of(entry.kind(), new Rect2i(this.leftPos + RequestMenu.STOCK_X + cell % COLUMNS * CELL, this.topPos + RequestMenu.STOCK_Y + cell / COLUMNS * CELL, 16, 16));
    }

    private boolean isOnBar(double mouseX, double mouseY) {
        return isHovering(BAR_X, RequestMenu.STOCK_Y, BAR_WIDTH, ROWS * CELL - 2, mouseX, mouseY);
    }

    private void drag(double mouseY) {
        double at = (mouseY - this.topPos - RequestMenu.STOCK_Y - HANDLE / 2.0) / (ROWS * CELL - 2 - HANDLE);
        this.row = Mth.clamp((int) Math.round(at * lastRow()), 0, lastRow());
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (isOnBar(mouseX, mouseY)) {
            this.dragging = true;
            drag(mouseY);
            return true;
        }
        RequestPayloads.Entry entry = entryAt(mouseX, mouseY);
        if (entry != null && button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            this.minecraft.setScreen(new OrderScreen(this, entry.kind(), this.menu.places(), (to, amount) -> order(entry.id(), amount, to)));
            return true;
        }
        if (!this.search.isMouseOver(mouseX, mouseY)) {
            setFocused(null);
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void order(int id, int amount, BlockPos to) {
        PacketDistributor.sendToServer(new RequestPayloads.Order(this.menu.containerId, id, amount, to));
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
