package io.github.nishiki001.rttc.client;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.machine.PanelMenu;
import io.github.nishiki001.rttc.machine.PanelPayload;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/** Of every {@link io.github.nishiki001.rttc.machine.Panelled} machine. Drawn from parts, by scripts/art/electric.py. */
public class PanelScreen extends MachineScreen<PanelMenu> {
    private static final ResourceLocation SHAFT = RTTC.id("panel/shaft");
    private static final ResourceLocation ENERGY = RTTC.id("electric/gauge"), HEAT = RTTC.id("electric/heat"), ARROW = RTTC.id("electric/arrow"), ARROW_FULL = RTTC.id("electric/arrow_full");
    private static final int GAUGE_Y = PanelMenu.TOP + 2, ARROW_H = 17, ARROW_Y = PanelMenu.TOP + (PanelMenu.HEIGHT - ARROW_H) / 2;
    private static final int FRAME = 0xFF39404C, EMPTY = 0xFF20242C, TITLE = 0x404040, TEXT = 0x20242C;
    private static final int MARK = 0xFFF0D060, GRID = 10, GRID_COLOR = 0xFF2E343E;
    private static final int PICTURE = 0x503070C0, CARD = 0x50D08020;
    private static final float SMALL = 0.75F;
    private static final int MARGIN = 8, LINE = 9, LINES = 3, BUTTON_H = 18, NUMBER_H = 16, DIGITS = 8;

    private final ResourceLocation background, slot;
    private final List<Button> buttons = new ArrayList<>();
    private final List<EditBox> numbers = new ArrayList<>();
    /** What the server knows, or null before it has told. */
    private Integer[] known;

    public PanelScreen(PanelMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, null); // drawn from parts below
        String skin = menu.skin == Panel.Skin.METAL ? "" : "_" + menu.skin.name().toLowerCase(Locale.ROOT);
        this.background = RTTC.id("panel/background" + skin);
        this.slot = skin.isEmpty() ? RTTC.id("electric/slot") : RTTC.id("panel/slot" + skin);
        this.imageWidth = menu.imageWidth;
        this.imageHeight = menu.imageHeight;
    }

    @Override
    protected void init() {
        super.init();
        this.buttons.clear();
        int count = this.menu.buttons, columns = count == 0 ? 1 : Mth.positiveCeilDiv(count, this.menu.buttonRows()), width = (this.imageWidth - 2 * MARGIN + 2) / columns;
        for (int i = 0; i < count; i++) {
            int id = i;
            this.buttons.add(addRenderableWidget(Button.builder(Component.empty(), b -> this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, id))
                    .bounds(this.leftPos + MARGIN + i % columns * width, this.topPos + this.menu.buttonsY() + i / columns * PanelMenu.BUTTONS, width - 2, BUTTON_H).build()));
        }
        addNumbers();
    }

    private int numberX(int number) {
        return MARGIN + number * (this.imageWidth - 2 * MARGIN + 2) / Math.max(1, this.menu.numbers);
    }

    private void addNumbers() {
        this.numbers.clear();
        this.known = new Integer[this.menu.numbers];
        for (int i = 0; i < this.menu.numbers; i++) {
            int id = i, left = numberX(i) + this.font.width(this.menu.numberLabel(i)) + 4;
            EditBox box = new EditBox(this.font, this.leftPos + left, this.topPos + this.menu.numbersY() + 1, numberX(i + 1) - 4 - left, NUMBER_H, this.menu.numberLabel(i));
            box.setFilter(text -> text.matches("-?\\d{0," + DIGITS + "}"));
            box.setResponder(text -> typed(id, text));
            this.numbers.add(addRenderableWidget(box));
        }
    }

    private void typed(int number, String text) {
        if (this.known[number] == null || text.isEmpty() || text.equals("-") || Integer.parseInt(text) == this.known[number]) {
            return;
        }
        this.known[number] = Integer.parseInt(text);
        PacketDistributor.sendToServer(new PanelPayload.Typed(this.menu.containerId, number, this.known[number]));
    }

    /** Never while the player types, because the answer comes later. */
    private void showNumbers(PanelPayload shown) {
        for (int i = 0; i < this.numbers.size(); i++) {
            if (!shown.numbers().get(i).equals(this.known[i]) && !(this.numbers.get(i).isFocused() && this.known[i] != null)) {
                this.known[i] = shown.numbers().get(i);
                this.numbers.get(i).setValue(this.known[i].toString());
            }
        }
    }

    /** Or a digit would swap items, and a letter close the screen. */
    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        if (key != GLFW.GLFW_KEY_ESCAPE && key != GLFW.GLFW_KEY_TAB && getFocused() instanceof EditBox box && box.canConsumeInput()) {
            box.keyPressed(key, scanCode, modifiers);
            return true;
        }
        return super.keyPressed(key, scanCode, modifiers);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        PanelPayload shown = this.menu.shown();
        if (shown != null) {
            showNumbers(shown);
        }
        for (int i = 0; shown != null && i < this.buttons.size(); i++) {
            this.buttons.get(i).setMessage(shown.buttons().get(i));
        }
        super.render(g, mouseX, mouseY, partialTick);
        for (int i = 0; shown != null && i < this.menu.gauges; i++) {
            if (isHovering(gaugeX(i), GAUGE_Y, PanelMenu.GAUGE_W, PanelMenu.GAUGE_H, mouseX, mouseY)) {
                g.renderTooltip(this.font, shown.gauges().get(i).text(), mouseX, mouseY);
            }
        }
        if (this.hoveredSlot != null && !this.hoveredSlot.hasItem() && this.menu.hint(this.hoveredSlot) != null) {
            g.renderTooltip(this.font, this.font.split(this.menu.hint(this.hoveredSlot), PanelMenu.WIDTH), mouseX, mouseY);
        }
        for (int i = 0; shown != null && i < this.menu.graphs; i++) {
            if (isHovering(this.menu.graphX(i), GAUGE_Y, PanelMenu.GRAPH_W, PanelMenu.GAUGE_H, mouseX, mouseY)) {
                g.renderTooltip(this.font, this.font.split(shown.graphs().get(i).text(), PanelMenu.WIDTH), mouseX, mouseY);
            }
        }
    }

    /** Each column of a line reaches up or down to the next one, so that it has no gaps, and has a shadow under it. */
    private void graph(GuiGraphics g, PanelPayload.Graph graph, int left, int bottom) {
        int right = left + PanelMenu.GRAPH_W;
        for (int x = left + GRID; x < right; x += GRID) {
            g.fill(x, bottom - PanelMenu.GAUGE_H, x + 1, bottom, GRID_COLOR);
        }
        for (int y = bottom - GRID; y > bottom - PanelMenu.GAUGE_H; y -= GRID) {
            g.fill(left, y, right, y + 1, GRID_COLOR);
        }
        for (int x = left; graph.mark() >= 0 && x < right; x += 4) {
            g.fill(x, bottom - graph.mark(), x + 2, bottom - graph.mark() + 1, MARK);
        }
        for (PanelPayload.Line line : graph.lines()) {
            for (int i = 0; i < line.heights().size(); i++) {
                int height = Math.max(1, line.heights().get(i)), before = i == 0 ? height : Math.max(1, line.heights().get(i - 1));
                g.fillGradient(left + i, bottom - height, left + i + 1, bottom, 0x50000000 | line.color(), line.color());
                g.fill(left + i, bottom - Math.max(height, before), left + i + 1, bottom - Math.min(height, before) + 1, 0xFF000000 | line.color());
            }
        }
        g.pose().pushPose();
        g.pose().translate(left + 2, bottom - PanelMenu.GAUGE_H + 2, 0);
        g.pose().scale(SMALL, SMALL, 1);
        g.drawString(this.font, graph.value(), 0, 0, 0xFFFFFF, true);
        g.pose().popPose();
    }

    private int gaugeX(int number) {
        return this.menu.gaugesX + number * 18;
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos, y = this.topPos;
        g.blitSprite(this.background, x, y, this.imageWidth, this.imageHeight);
        for (Slot slot : this.menu.slots) {
            g.blitSprite(this.slot, x + slot.x - 1, y + slot.y - 1, 18, 18);
            if (this.menu.isPicture(slot) || this.menu.isCard(slot)) {
                g.fill(x + slot.x, y + slot.y, x + slot.x + 16, y + slot.y + 16, this.menu.isCard(slot) ? CARD : PICTURE);
            }
        }
        PanelPayload shown = this.menu.shown();
        for (int i = 0; i < this.menu.gauges; i++) {
            int left = x + gaugeX(i), top = y + GAUGE_Y;
            g.fill(left - 2, top - 2, left + PanelMenu.GAUGE_W + 2, top + PanelMenu.GAUGE_H + 2, FRAME);
            g.fill(left - 1, top - 1, left + PanelMenu.GAUGE_W + 1, top + PanelMenu.GAUGE_H + 1, EMPTY);
            if (shown != null) {
                PanelPayload.Gauge gauge = shown.gauges().get(i);
                if (gauge.look() == Panel.Look.FLUID) {
                    fluid(g, gauge.stack(), left, top + PanelMenu.GAUGE_H, gauge.level());
                } else {
                    gauge(g, gauge.look() == Panel.Look.ENERGY ? ENERGY : gauge.look() == Panel.Look.HEAT ? HEAT : SHAFT, gaugeX(i), GAUGE_Y, PanelMenu.GAUGE_W, PanelMenu.GAUGE_H,
                            (float) gauge.level() / PanelMenu.GAUGE_H);
                }
            }
        }
        for (int i = 0; i < this.menu.graphs; i++) {
            int left = x + this.menu.graphX(i), top = y + GAUGE_Y;
            g.fill(left - 2, top - 2, left + PanelMenu.GRAPH_W + 2, top + PanelMenu.GAUGE_H + 2, FRAME);
            g.fill(left - 1, top - 1, left + PanelMenu.GRAPH_W + 1, top + PanelMenu.GAUGE_H + 1, EMPTY);
            if (shown != null) {
                graph(g, shown.graphs().get(i), left, top + PanelMenu.GAUGE_H);
            }
        }
        if (this.menu.arrowX >= 0) {
            g.blitSprite(ARROW, x + this.menu.arrowX, y + ARROW_Y, PanelMenu.ARROW_W, ARROW_H);
            if (shown != null && shown.progress() > 0) {
                g.blitSprite(ARROW_FULL, PanelMenu.ARROW_W, ARROW_H, 0, 0, x + this.menu.arrowX, y + ARROW_Y, shown.progress(), ARROW_H);
            }
        }
    }

    /** Its own texture, stacked up from the bottom. */
    private void fluid(GuiGraphics g, FluidStack fluid, int x, int bottom, int height) {
        if (fluid.isEmpty() || height <= 0) {
            return;
        }
        IClientFluidTypeExtensions look = IClientFluidTypeExtensions.of(fluid.getFluid());
        TextureAtlasSprite sprite = this.minecraft.getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(look.getStillTexture(fluid));
        int tint = look.getTintColor(fluid);
        g.enableScissor(x, bottom - height, x + PanelMenu.GAUGE_W, bottom);
        for (int up = 16; up < height + 16; up += 16) {
            g.blit(x, bottom - up, 0, 16, 16, sprite, FastColor.ARGB32.red(tint) / 255F, FastColor.ARGB32.green(tint) / 255F, FastColor.ARGB32.blue(tint) / 255F, 1);
        }
        g.disableScissor();
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, TITLE, false);
        for (int i = 0; i < this.menu.numbers; i++) {
            g.drawString(this.font, this.menu.numberLabel(i), numberX(i), this.menu.numbersY() + 5, TITLE, false);
        }
        if (this.menu.shown() != null) {
            List<FormattedCharSequence> lines = this.font.split(this.menu.shown().status(), this.imageWidth - 2 * MARGIN);
            for (int i = 0; i < Math.min(LINES, lines.size()); i++) {
                g.drawString(this.font, lines.get(i), (this.imageWidth - this.font.width(lines.get(i))) / 2, PanelMenu.textY() + i * LINE, TEXT, false);
            }
        }
    }
}
