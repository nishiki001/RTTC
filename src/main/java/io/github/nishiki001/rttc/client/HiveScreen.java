package io.github.nishiki001.rttc.client;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.bees.GrandApiaryBlockEntity;
import io.github.nishiki001.rttc.content.bees.HiveMenu;
import io.github.nishiki001.rttc.content.bees.HiveReport;
import io.github.nishiki001.rttc.content.bees.HiveTier;
import javax.annotation.Nullable;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

/** One texture for all hives but the grand apiary; the slots that a hive has are drawn on it. By scripts/art/bees.py. */
public class HiveScreen extends MachineScreen<HiveMenu> {
    private static final ResourceLocation TEXTURE = RTTC.id("textures/gui/hive.png"), WIDE = RTTC.id("textures/gui/grand_apiary.png");
    private static final int HEIGHT = 192, WIDE_W = 230, WIDE_H = 239, TEXT = 0xFF4A3010, TEXT_X = 10, WORK_Y = 77, WIDE_WORK_Y = 122, LINE = 11, SPRITES_X = 180, SLOT = 18;
    /** A cell of a comb, larger than its slot, so that the rows reach into each other. */
    private static final int CELL_U = 200, CELL_H = 22, CELL_LEFT = 2, CELL_ABOVE = 3;
    /** Next to each swarm, and filled from below. */
    private static final int BAR_LEFT = 7, BAR_W = 4, BAR_H = 14, BAR_U = SPRITES_X + 1, BAR_V = 60;
    /** The sliders for warmth and air, whose scales are in the texture. */
    private static final int SCALE_X = 70, SCALE_W = 100, SCALE_H = 8, VALUE_X = 178, HANDLE_W = 7, HANDLE_H = 13, HANDLE_V = 80, PLACES = 3;
    private static final int[] SCALE_Y = {89, 107};
    private static final int SWITCH_X = 144, SWITCH_Y = 3, SWITCH_W = 80, SWITCH_H = 13;

    private final boolean wide;
    @Nullable
    private Button climate;
    /** The slider that the mouse holds, or -1, and where it was last. */
    private int held = -1, place;

    public HiveScreen(HiveMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, menu.tier == HiveTier.GRAND_APIARY ? WIDE : TEXTURE);
        this.wide = menu.tier == HiveTier.GRAND_APIARY;
        this.imageWidth = this.wide ? WIDE_W : this.imageWidth;
        this.imageHeight = this.wide ? WIDE_H : HEIGHT;
        this.inventoryLabelX = this.wide ? HiveMenu.WIDE_INVENTORY_X : this.inventoryLabelX;
        this.inventoryLabelY = (this.wide ? HiveMenu.WIDE_INVENTORY_Y : HiveMenu.INVENTORY_Y) - LINE;
    }

    @Override
    protected void init() {
        super.init();
        if (this.wide) {
            this.titleLabelX = TEXT_X; // the button is beside it
            this.climate = addRenderableWidget(Button.builder(Component.empty(), b -> press(0)).bounds(this.leftPos + SWITCH_X, this.topPos + SWITCH_Y, SWITCH_W, SWITCH_H).build());
        }
    }

    private void press(int button) {
        this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, button);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        if (this.climate != null) {
            this.climate.setMessage(Component.translatable("gui.rttc.grand_apiary." + (this.menu.report.controlled() ? "on" : "off")));
            this.climate.setTooltip(Tooltip.create(Component.translatable("gui.rttc.grand_apiary.tooltip", GrandApiaryBlockEntity.WATTS, this.menu.report.stored())));
        }
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        double x = mouseX - this.leftPos, y = mouseY - this.topPos;
        for (int i = 0; this.wide && button == 0 && i < SCALE_Y.length; i++) {
            if (x >= SCALE_X && x < SCALE_X + SCALE_W && y >= SCALE_Y[i] - 3 && y < SCALE_Y[i] + SCALE_H + 3) {
                this.held = i;
                this.place = -1;
                drag(mouseX);
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (this.held < 0) {
            return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
        }
        drag(mouseX);
        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        this.held = -1;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    /** It tells the server only when the handle goes to another place. */
    private void drag(double mouseX) {
        int next = Mth.clamp((int) ((mouseX - this.leftPos - SCALE_X) * PLACES / SCALE_W), 0, PLACES - 1);
        if (next != this.place) {
            this.place = next;
            press(1 + this.held * PLACES + next);
        }
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        super.renderBg(g, partialTick, mouseX, mouseY);
        for (int i = 0; i < this.menu.tier.inputs() + this.menu.tier.outputs; i++) {
            Slot slot = this.menu.slots.get(i);
            if (i >= this.menu.tier.inputs()) {
                g.blit(TEXTURE, this.leftPos + slot.x - CELL_LEFT, this.topPos + slot.y - CELL_ABOVE, CELL_U, 0, HiveMenu.CELL, CELL_H);
                continue;
            }
            int kind = i < this.menu.tier.swarms ? 1 : 2; // with a bee or a frame in it, to show what goes there
            g.blit(TEXTURE, this.leftPos + slot.x - 1, this.topPos + slot.y - 1, SPRITES_X, slot.hasItem() ? 0 : kind * SLOT, SLOT, SLOT);
        }
        for (int i = 0; i < this.menu.tier.swarms; i++) {
            int x = this.leftPos + this.menu.slots.get(i).x - BAR_LEFT, y = this.topPos + this.menu.slots.get(i).y + 1, full = Mth.ceil(this.menu.report.progress(i) * BAR_H / 100F);
            g.fill(x - 1, y - 1, x + BAR_W + 1, y + BAR_H + 1, TEXT);
            g.blit(TEXTURE, x, y + BAR_H - full, BAR_U, BAR_V + BAR_H - full, BAR_W, full);
        }
        if (this.wide && this.menu.report.controlled()) {
            for (int i = 0; i < SCALE_Y.length; i++) {
                int x = SCALE_X + (2 * place(i) + 1) * SCALE_W / (2 * PLACES) - HANDLE_W / 2;
                g.blit(TEXTURE, this.leftPos + x, this.topPos + SCALE_Y[i] + (SCALE_H - HANDLE_H) / 2, SPRITES_X, HANDLE_V, HANDLE_W, HANDLE_H);
            }
        }
    }

    private int place(int slider) {
        return slider == 0 ? this.menu.report.temperature().ordinal() : this.menu.report.humidity().ordinal();
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, TEXT, false);
        g.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, TEXT, false);
        HiveReport report = this.menu.report;
        int workY = this.wide ? WIDE_WORK_Y : WORK_Y;
        g.drawString(this.font, report.work(), TEXT_X, workY, TEXT, false);
        Component young = report.young();
        if (young != null) {
            g.drawString(this.font, young, TEXT_X, workY + LINE, TEXT, false);
        }
        for (int i = 0; this.wide && i < SCALE_Y.length; i++) {
            String key = "gui.rttc.grand_apiary." + (i == 0 ? "temperature" : "humidity");
            g.drawString(this.font, Component.translatable(key), TEXT_X, SCALE_Y[i], TEXT, false);
            if (report.controlled()) {
                g.drawString(this.font, Component.translatable(key + "." + place(i)), VALUE_X, SCALE_Y[i], TEXT, false);
            }
        }
    }
}
