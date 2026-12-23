package io.github.nishiki001.rttc.client;

import io.github.nishiki001.rttc.content.rail.Schedule;
import io.github.nishiki001.rttc.content.rail.ScheduleMenu;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;

/** All stations on the left: a click adds one. The stops on the right: a click on what a train waits for changes that. */
public class ScheduleScreen extends AbstractContainerScreen<ScheduleMenu> {
    private static final int MARGIN = 8, TOP = 30, LINE = 13, LINES = 10, NAMES = 104, STOPS = 196, BUTTON = 11, NAME = 98;
    private static final int BLACK = 0xFF000000, LIGHT = 0xFFFFFFFF, DARK = 0xFF555555, GREY = 0xFFC6C6C6, PAPER = 0xFFF2E8CC, HOVER = 0xFFDCCB9A, INK = 0xFF3A2E1C, FAINT = 0xFF8A7A5C, RED = 0xFFB02020;

    private final List<Schedule.Stop> stops;
    private int namesFrom, stopsFrom;

    public ScheduleScreen(ScheduleMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.stops = new ArrayList<>(menu.schedule.stops());
        this.imageWidth = MARGIN * 3 + NAMES + STOPS;
        this.imageHeight = TOP + LINES * LINE + MARGIN;
    }

    private int left(boolean right) {
        return this.leftPos + MARGIN + (right ? NAMES + MARGIN : 0);
    }

    /** The line of a list under the mouse, or -1. */
    private int line(double x, double y, boolean right) {
        int left = left(right), row = Mth.floor((y - this.topPos - TOP) / LINE);
        int line = row + (right ? this.stopsFrom : this.namesFrom);
        return x < left || x >= left + (right ? STOPS : NAMES) || row < 0 || row >= LINES || line >= (right ? this.stops.size() : this.menu.names.size()) ? -1 : line;
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        int name = line(x, y, false), stop = line(x, y, true);
        if (name >= 0 && this.stops.size() < Schedule.MOST) {
            this.stops.add(new Schedule.Stop(this.menu.names.get(name), Schedule.Leave.DONE));
            this.stopsFrom = Math.max(0, this.stops.size() - LINES);
        } else if (stop >= 0) {
            Schedule.Stop old = this.stops.get(stop);
            int at = (int) x - left(true);
            if (at >= STOPS - BUTTON) {
                this.stops.remove(stop);
                this.stopsFrom = Math.min(this.stopsFrom, Math.max(0, this.stops.size() - LINES));
            } else if (at >= STOPS - 2 * BUTTON && stop > 0) {
                this.stops.set(stop, this.stops.get(stop - 1));
                this.stops.set(stop - 1, old);
            } else if (at >= NAME && at < STOPS - 2 * BUTTON) {
                this.stops.set(stop, new Schedule.Stop(old.station(), old.leave().next(button == 1 ? -1 : 1)));
            } else {
                return true;
            }
        } else {
            return super.mouseClicked(x, y, button);
        }
        PacketDistributor.sendToServer(new ScheduleMenu.Write(new Schedule(List.copyOf(this.stops))));
        this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1));
        return true;
    }

    @Override
    public boolean mouseScrolled(double x, double y, double sideways, double up) {
        if (x >= left(true)) {
            this.stopsFrom = Mth.clamp(this.stopsFrom - (int) Math.signum(up), 0, Math.max(0, this.stops.size() - LINES));
        } else {
            this.namesFrom = Mth.clamp(this.namesFrom - (int) Math.signum(up), 0, Math.max(0, this.menu.names.size() - LINES));
        }
        return true;
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int right = this.leftPos + this.imageWidth, bottom = this.topPos + this.imageHeight;
        g.fill(this.leftPos, this.topPos, right, bottom, BLACK);
        g.fill(this.leftPos + 1, this.topPos + 1, right - 1, bottom - 1, DARK);
        g.fill(this.leftPos + 1, this.topPos + 1, right - 3, bottom - 3, LIGHT);
        g.fill(this.leftPos + 3, this.topPos + 3, right - 3, bottom - 3, GREY);
        int y = this.topPos + TOP;
        for (boolean side : new boolean[] {false, true}) {
            int x = left(side), width = side ? STOPS : NAMES;
            g.fill(x - 1, y - 1, x + width + 1, y + LINES * LINE + 1, DARK);
            g.fill(x, y, x + width, y + LINES * LINE, PAPER);
            int hovered = line(mouseX, mouseY, side);
            if (hovered >= 0) {
                int row = y + (hovered - (side ? this.stopsFrom : this.namesFrom)) * LINE;
                g.fill(x, row, x + width, row + LINE, HOVER);
            }
        }
        if (this.menu.names.isEmpty()) {
            g.drawWordWrap(this.font, Component.translatable("gui.rttc.schedule.no_names"), left(false) + 3, y + 3, NAMES - 6, FAINT);
        }
        if (this.stops.isEmpty()) {
            g.drawWordWrap(this.font, Component.translatable("gui.rttc.schedule.no_stops"), left(true) + 3, y + 3, STOPS - 6, FAINT);
        }
        for (int i = 0; i < LINES; i++) {
            int text = y + i * LINE + 3, name = i + this.namesFrom, stop = i + this.stopsFrom;
            if (name < this.menu.names.size()) {
                g.drawString(this.font, this.font.plainSubstrByWidth(this.menu.names.get(name), NAMES - 6), left(false) + 3, text, INK, false);
            }
            if (stop < this.stops.size()) {
                Schedule.Stop at = this.stops.get(stop);
                int x = left(true);
                g.drawString(this.font, this.font.plainSubstrByWidth(stop + 1 + " " + at.station(), NAME - 5), x + 3, text, INK, false);
                g.drawString(this.font, at.leave().text(), x + NAME, text, FAINT, false);
                if (stop > 0) {
                    g.drawString(this.font, "↑", x + STOPS - 2 * BUTTON + 3, text, INK, false);
                }
                g.drawString(this.font, "×", x + STOPS - BUTTON + 3, text, RED, false);
            }
        }
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(this.font, this.title, MARGIN, 6, DARK, false);
        g.drawString(this.font, Component.translatable("gui.rttc.schedule.stations"), MARGIN, TOP - 11, DARK, false);
        g.drawString(this.font, Component.translatable("gui.rttc.schedule.stops"), MARGIN * 2 + NAMES, TOP - 11, DARK, false);
    }
}
