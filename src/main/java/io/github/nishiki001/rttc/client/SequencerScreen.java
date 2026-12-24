package io.github.nishiki001.rttc.client;

import io.github.nishiki001.rttc.content.music.SequencerMenu;
import io.github.nishiki001.rttc.content.music.Tune;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** The steps from left to right, the tones from high to low, and below them the lights. Several can be painted by dragging. */
public class SequencerScreen extends AbstractContainerScreen<SequencerMenu> {
    private static final int MARGIN = 10, TOP = 20, CELL = 11, NAMES = 30, GAP = 5, BUTTON = 20;
    private static final int GRID = MARGIN + NAMES, HEIGHT = Tune.ROWS * CELL + GAP;
    private static final int GREY = 0xFFC6C6C6, LIGHT = 0xFFFFFFFF, DARK = 0xFF555555, BLACK = 0xFF000000, GLASS = 0xFF10240F, BEAT = 0xFF1B3A19, NOW = 0xFF3F7F3A, TONE = 0xFF63F35B, LAMP = 0xFFFFC23C;
    private static final String[] SIDES = {"left", "back", "right"};

    /** Whether dragging switches on, and the last place it has been at; -1 if nothing is dragged. */
    private boolean painting;
    private int painted = -1;
    private Button play;

    public SequencerScreen(SequencerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = GRID + Tune.STEPS * CELL + MARGIN;
        this.imageHeight = TOP + HEIGHT + GAP + BUTTON + MARGIN;
    }

    @Override
    protected void init() {
        super.init();
        int y = this.topPos + TOP + HEIGHT + GAP, x = this.leftPos + MARGIN;
        this.play = addRenderableWidget(Button.builder(Component.empty(), b -> press(SequencerMenu.PLAY)).bounds(x, y, 50, BUTTON).build());
        addRenderableWidget(Button.builder(Component.literal("-"), b -> press(SequencerMenu.SLOWER)).bounds(x + 56, y, BUTTON, BUTTON).build());
        addRenderableWidget(Button.builder(Component.literal("+"), b -> press(SequencerMenu.FASTER)).bounds(x + 114, y, BUTTON, BUTTON).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.rttc.sequencer.clear"), b -> press(SequencerMenu.CLEAR)).bounds(this.leftPos + this.imageWidth - MARGIN - 62, y, 62, BUTTON).build());
    }

    private void press(int button) {
        this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, button);
    }

    private static int top(int row) {
        return TOP + row * CELL + (row >= Tune.TONES ? GAP : 0);
    }

    /** The button of the place there, or -1. */
    private int at(double mouseX, double mouseY) {
        int step = (int) Math.floor((mouseX - this.leftPos - GRID) / CELL);
        for (int row = 0; row < Tune.ROWS; row++) {
            int y = this.topPos + top(row);
            if (step >= 0 && step < Tune.STEPS && mouseY >= y && mouseY < y + CELL) {
                return SequencerMenu.button(row, step);
            }
        }
        return -1;
    }

    private boolean isOn(int button) {
        return this.menu.isOn(button / Tune.STEPS, button % Tune.STEPS);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int place = at(mouseX, mouseY);
        if (place < 0) {
            return super.mouseClicked(mouseX, mouseY, button);
        }
        this.painting = !isOn(place);
        this.painted = place;
        press(place);
        return true;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        int place = this.painted < 0 ? -1 : at(mouseX, mouseY);
        if (place >= 0 && place != this.painted) {
            this.painted = place;
            if (isOn(place) != this.painting) {
                press(place);
            }
        }
        return this.painted >= 0 || super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        this.painted = -1;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        this.play.setMessage(Component.translatable(this.menu.isPlaying() ? "gui.rttc.sequencer.stop" : "gui.rttc.sequencer.play"));
        int right = this.leftPos + this.imageWidth, bottom = this.topPos + this.imageHeight;
        g.fill(this.leftPos, this.topPos, right, bottom, BLACK);
        g.fill(this.leftPos + 1, this.topPos + 1, right - 1, bottom - 1, DARK);
        g.fill(this.leftPos + 1, this.topPos + 1, right - 3, bottom - 3, LIGHT);
        g.fill(this.leftPos + 3, this.topPos + 3, right - 3, bottom - 3, GREY);
        int now = this.menu.isPlaying() && this.menu.pace() > 0 ? Tune.step(this.minecraft.level.getGameTime(), this.menu.pace()) : -1;
        for (int row = 0; row < Tune.ROWS; row++) {
            int y = this.topPos + top(row);
            for (int step = 0; step < Tune.STEPS; step++) {
                int x = this.leftPos + GRID + step * CELL;
                g.fill(x, y, x + CELL - 1, y + CELL - 1, this.menu.isOn(row, step) ? row < Tune.TONES ? TONE : LAMP : step == now ? NOW : step % 4 == 0 ? BEAT : GLASS);
                if (step == now && this.menu.isOn(row, step)) {
                    g.renderOutline(x, y, CELL - 1, CELL - 1, LIGHT);
                }
            }
        }
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(this.font, this.title, MARGIN, 7, 0x404040, false);
        g.drawString(this.font, Component.translatable("gui.rttc.sequencer.high"), MARGIN, top(0) + 1, 0x404040, false);
        g.drawString(this.font, Component.translatable("gui.rttc.sequencer.low"), MARGIN, top(Tune.TONES - 1) + 1, 0x404040, false);
        for (int i = 0; i < SIDES.length; i++) {
            g.drawString(this.font, Component.translatable("gui.rttc.sequencer." + SIDES[i]), MARGIN, top(Tune.TONES + i) + 1, 0x404040, false);
        }
        if (this.menu.pace() > 0) {
            Component pace = Component.translatable("gui.rttc.sequencer.pace", 300 / this.menu.pace()); // four steps are a beat
            g.drawString(this.font, pace, MARGIN + 95 - this.font.width(pace) / 2, TOP + HEIGHT + GAP + 6, 0x404040, false);
        }
    }
}
