package io.github.nishiki001.rttc.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Steps from left to right, and rows that are on or off in each of them. Several can be painted by dragging. */
abstract class GridScreen<M extends AbstractContainerMenu> extends AbstractContainerScreen<M> {
    static final int MARGIN = 10, TOP = 20, GAP = 5, BUTTON = 20, TEXT = 0x404040;
    static final int LIGHT = 0xFFFFFFFF;
    private static final int GREY = 0xFFC6C6C6, DARK = 0xFF555555, BLACK = 0xFF000000;

    private final int rows, steps, cell, grid;
    /** Whether dragging switches on, and the last place it has been at; -1 if nothing is dragged. */
    private boolean painting;
    private int painted = -1;

    GridScreen(M menu, Inventory inventory, Component title, int rows, int steps, int cell, int names) {
        super(menu, inventory, title);
        this.rows = rows;
        this.steps = steps;
        this.cell = cell;
        this.grid = MARGIN + names;
        this.imageWidth = this.grid + steps * cell + MARGIN;
    }

    abstract boolean isOn(int row, int step);

    /** How many steps can be painted now. */
    abstract int length();

    /** The step it is at, or -1. */
    abstract int now();

    abstract int color(int row, int step, boolean on, boolean now);

    int top(int row) {
        return TOP + row * this.cell;
    }

    int left(int step) {
        return this.grid + step * this.cell;
    }

    void press(int button) {
        this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, button);
    }

    /** The step there, or -1. */
    int step(double mouseX, double mouseY, int top) {
        int step = (int) Math.floor((mouseX - this.leftPos - this.grid) / this.cell), y = this.topPos + top;
        return step >= 0 && step < length() && mouseY >= y && mouseY < y + this.cell ? step : -1;
    }

    /** The place there, which is also its button, or -1. */
    private int at(double mouseX, double mouseY) {
        for (int row = 0; row < this.rows; row++) {
            int step = step(mouseX, mouseY, top(row));
            if (step >= 0) {
                return row * this.steps + step;
            }
        }
        return -1;
    }

    private boolean isOn(int place) {
        return isOn(place / this.steps, place % this.steps);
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
        int right = this.leftPos + this.imageWidth, bottom = this.topPos + this.imageHeight;
        g.fill(this.leftPos, this.topPos, right, bottom, BLACK);
        g.fill(this.leftPos + 1, this.topPos + 1, right - 1, bottom - 1, DARK);
        g.fill(this.leftPos + 1, this.topPos + 1, right - 3, bottom - 3, LIGHT);
        g.fill(this.leftPos + 3, this.topPos + 3, right - 3, bottom - 3, GREY);
        int now = now();
        for (int row = 0; row < this.rows; row++) {
            for (int step = 0; step < length(); step++) {
                boolean on = isOn(row, step);
                cell(g, top(row), step, color(row, step, on, step == now));
                if (step == now && on) {
                    frame(g, top(row), step);
                }
            }
        }
    }

    void cell(GuiGraphics g, int top, int step, int color) {
        int x = this.leftPos + left(step), y = this.topPos + top;
        g.fill(x, y, x + this.cell - 1, y + this.cell - 1, color);
    }

    void frame(GuiGraphics g, int top, int step) {
        g.renderOutline(this.leftPos + left(step), this.topPos + top, this.cell - 1, this.cell - 1, LIGHT);
    }

    void name(GuiGraphics g, String key, int top) {
        g.drawString(this.font, Component.translatable(key), MARGIN, top + (this.cell - this.font.lineHeight + 1) / 2, TEXT, false);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(this.font, this.title, MARGIN, 7, TEXT, false);
    }
}
