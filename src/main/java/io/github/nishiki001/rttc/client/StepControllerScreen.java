package io.github.nishiki001.rttc.client;

import io.github.nishiki001.rttc.content.logic.Program;
import io.github.nishiki001.rttc.content.logic.StepControllerMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** The sides that have a signal in each step, and below them when it goes on. A click there chooses the step for the buttons. */
public class StepControllerScreen extends GridScreen<StepControllerMenu> {
    private static final int CELL = 20, GO_ON = TOP + Program.SIDES * CELL + GAP, CHOSEN = GO_ON + CELL + GAP, ALL = CHOSEN + BUTTON + GAP;
    private static final int GLASS = 0xFF2A1210, NOW = 0xFF7F2E28, LAMP = 0xFFFF3B2B, WAIT = 0xFF3A3A3A, WAIT_NOW = 0xFF6E6E6E;
    private static final String[] SIDES = {"sequencer.left", "sequencer.back", "sequencer.right", "step_controller.top"};

    private int chosen;
    private Button run, until, shorter, longer;

    public StepControllerScreen(StepControllerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, Program.SIDES, Program.MOST, CELL, 40);
        this.imageHeight = ALL + BUTTON + MARGIN;
    }

    @Override
    protected void init() {
        super.init();
        int x = this.leftPos + MARGIN, right = this.leftPos + this.imageWidth - MARGIN, y = this.topPos + CHOSEN, all = this.topPos + ALL;
        this.until = addRenderableWidget(Button.builder(Component.empty(), b -> change(0)).bounds(x, y, right - x - 2 * BUTTON - 8, BUTTON).build());
        this.shorter = addRenderableWidget(Button.builder(Component.literal("-"), b -> change(1)).bounds(right - 2 * BUTTON - 4, y, BUTTON, BUTTON).build());
        this.longer = addRenderableWidget(Button.builder(Component.literal("+"), b -> change(2)).bounds(right - BUTTON, y, BUTTON, BUTTON).build());
        this.run = addRenderableWidget(Button.builder(Component.empty(), b -> press(StepControllerMenu.RUN)).bounds(x, all, 60, BUTTON).build());
        addRenderableWidget(Button.builder(Component.literal("-"), b -> press(StepControllerMenu.LESS)).bounds(x + 80, all, BUTTON, BUTTON).build());
        addRenderableWidget(Button.builder(Component.literal("+"), b -> press(StepControllerMenu.MORE)).bounds(x + 160, all, BUTTON, BUTTON).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.rttc.sequencer.clear"), b -> press(StepControllerMenu.CLEAR)).bounds(right - 62, all, 62, BUTTON).build());
    }

    private void change(int what) {
        press(StepControllerMenu.change(this.chosen, what));
    }

    @Override
    boolean isOn(int row, int step) {
        return this.menu.isOn(row, step);
    }

    @Override
    int length() {
        return this.menu.length();
    }

    @Override
    int now() {
        return this.menu.now();
    }

    @Override
    int color(int row, int step, boolean on, boolean now) {
        return on ? LAMP : now ? NOW : GLASS;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int step = step(mouseX, mouseY, GO_ON);
        if (step < 0) {
            return super.mouseClicked(mouseX, mouseY, button);
        }
        this.chosen = step;
        return true;
    }

    private Component time(int step) {
        int ticks = this.menu.ticks(step);
        return ticks < 20 ? Component.translatable("gui.rttc.step_controller.seconds", "0.5")
                : ticks < 1200 ? Component.translatable("gui.rttc.step_controller.seconds", ticks / 20) : Component.translatable("gui.rttc.step_controller.minutes", ticks / 1200);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        this.chosen = Math.clamp(this.chosen, 0, Math.max(0, length() - 1));
        boolean timed = this.menu.until(this.chosen) == Program.Until.TIME;
        this.shorter.active = this.longer.active = timed;
        this.until.setMessage(Component.translatable("gui.rttc.step_controller." + this.menu.until(this.chosen).getSerializedName(), this.chosen + 1, time(this.chosen)));
        this.run.setMessage(Component.translatable("gui.rttc.step_controller." + (now() < 0 ? "run" : "stop")));
        super.renderBg(g, partialTick, mouseX, mouseY);
        for (int step = 0; step < length(); step++) {
            cell(g, GO_ON, step, step == now() ? WAIT_NOW : WAIT);
            if (step == this.chosen) {
                frame(g, GO_ON, step);
            }
            Program.Until until = this.menu.until(step);
            int x = this.leftPos + left(step), y = this.topPos + GO_ON;
            if (until == Program.Until.TIME) {
                g.pose().pushPose();
                g.pose().translate(x + CELL / 2F, y + 7, 0);
                g.pose().scale(0.75F, 0.75F, 1);
                g.drawCenteredString(this.font, time(step), 0, 0, LIGHT);
                g.pose().popPose();
            } else { // a lamp, and the side it is at
                boolean below = until == Program.Until.BELOW_ON || until == Program.Until.BELOW_OFF, on = until == Program.Until.BELOW_ON || until == Program.Until.FRONT_ON;
                g.fill(x + 5, y + 4, x + 14, y + 13, LIGHT);
                g.fill(x + 6, y + 5, x + 13, y + 12, on ? LAMP : GLASS);
                if (below) {
                    g.fill(x + 5, y + 15, x + 14, y + 17, LIGHT);
                }
            }
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        int step = step(mouseX, mouseY, GO_ON);
        if (step >= 0) {
            g.renderTooltip(this.font, Component.translatable("gui.rttc.step_controller." + this.menu.until(step).getSerializedName(), step + 1, time(step)), mouseX, mouseY);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        super.renderLabels(g, mouseX, mouseY);
        for (int i = 0; i < SIDES.length; i++) {
            name(g, "gui.rttc." + SIDES[i], top(i));
        }
        name(g, "gui.rttc.step_controller.until", GO_ON);
        Component steps = Component.translatable("gui.rttc.step_controller.steps", length());
        g.drawString(this.font, steps, MARGIN + 130 - this.font.width(steps) / 2, ALL + 6, TEXT, false);
    }
}
