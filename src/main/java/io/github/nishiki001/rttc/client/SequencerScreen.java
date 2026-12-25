package io.github.nishiki001.rttc.client;

import io.github.nishiki001.rttc.content.music.SequencerMenu;
import io.github.nishiki001.rttc.content.music.Tune;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** The tones from high to low, and below them the lights. */
public class SequencerScreen extends GridScreen<SequencerMenu> {
    private static final int CELL = 11, HEIGHT = Tune.ROWS * CELL + GAP;
    private static final int GLASS = 0xFF10240F, BEAT = 0xFF1B3A19, NOW = 0xFF3F7F3A, TONE = 0xFF63F35B, LAMP = 0xFFFFC23C;
    private static final String[] SIDES = {"left", "back", "right"};

    private Button play;

    public SequencerScreen(SequencerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, Tune.ROWS, Tune.STEPS, CELL, 30);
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

    @Override
    int top(int row) {
        return super.top(row) + (row >= Tune.TONES ? GAP : 0);
    }

    @Override
    boolean isOn(int row, int step) {
        return this.menu.isOn(row, step);
    }

    @Override
    int length() {
        return Tune.STEPS;
    }

    @Override
    int now() {
        return this.menu.isPlaying() && this.menu.pace() > 0 ? Tune.step(this.minecraft.level.getGameTime(), this.menu.pace()) : -1;
    }

    @Override
    int color(int row, int step, boolean on, boolean now) {
        return on ? row < Tune.TONES ? TONE : LAMP : now ? NOW : step % 4 == 0 ? BEAT : GLASS;
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        this.play.setMessage(Component.translatable(this.menu.isPlaying() ? "gui.rttc.sequencer.stop" : "gui.rttc.sequencer.play"));
        super.renderBg(g, partialTick, mouseX, mouseY);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        super.renderLabels(g, mouseX, mouseY);
        name(g, "gui.rttc.sequencer.high", top(0));
        name(g, "gui.rttc.sequencer.low", top(Tune.TONES - 1));
        for (int i = 0; i < SIDES.length; i++) {
            name(g, "gui.rttc.sequencer." + SIDES[i], top(Tune.TONES + i));
        }
        if (this.menu.pace() > 0) {
            Component pace = Component.translatable("gui.rttc.sequencer.pace", 300 / this.menu.pace()); // four steps are a beat
            g.drawString(this.font, pace, MARGIN + 95 - this.font.width(pace) / 2, TOP + HEIGHT + GAP + 6, TEXT, false);
        }
    }
}
