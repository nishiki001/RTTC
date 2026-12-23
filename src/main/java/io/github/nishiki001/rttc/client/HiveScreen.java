package io.github.nishiki001.rttc.client;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.bees.BeeClimate;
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

/** One texture for all hives; the slots that a hive has are drawn on it. By scripts/art/bees.py. */
public class HiveScreen extends MachineScreen<HiveMenu> {
    private static final ResourceLocation TEXTURE = RTTC.id("textures/gui/hive.png");
    private static final int HEIGHT = 192, TEXT = 0xFF4A3010, TEXT_X = 10, WORK_Y = 77, YOUNG_Y = 88, SPRITES_X = 180, SLOT = 18;
    /** A cell of a comb, higher than its slot, so that the rows reach into each other. */
    private static final int CELL_U = 200, CELL_H = 24, CELL_ABOVE = 4;
    /** Next to each swarm, and filled from below. */
    private static final int BAR_LEFT = 7, BAR_W = 4, BAR_H = 14, BAR_U = SPRITES_X + 1, BAR_V = 60;

    private static final int CLIMATE_X = 88, CLIMATE_Y = 3, CLIMATE_W = 82, CLIMATE_H = 13;
    /** Only a grand apiary has it. */
    @Nullable
    private Button climate;

    public HiveScreen(HiveMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, TEXTURE);
        this.imageHeight = HEIGHT;
        this.inventoryLabelY = HiveMenu.INVENTORY_Y - 11;
    }

    @Override
    protected void init() {
        super.init();
        if (this.menu.tier == HiveTier.GRAND_APIARY) {
            this.titleLabelX = TEXT_X; // the button is beside it
            this.climate = addRenderableWidget(Button.builder(Component.empty(), b -> this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, 0))
                    .bounds(this.leftPos + CLIMATE_X, this.topPos + CLIMATE_Y, CLIMATE_W, CLIMATE_H).build());
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        if (this.climate != null) {
            BeeClimate setting = this.menu.report.setting();
            String key = "gui.rttc.grand_apiary.climate.";
            this.climate.setMessage(Component.translatable(key + (setting == null ? "outside" : setting.ordinal())));
            this.climate.setTooltip(Tooltip.create(Component.translatable(key + "tooltip", GrandApiaryBlockEntity.WATTS, this.menu.report.stored())));
        }
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        super.renderBg(g, partialTick, mouseX, mouseY);
        for (int i = 0; i < this.menu.tier.inputs() + this.menu.tier.outputs; i++) {
            Slot slot = this.menu.slots.get(i);
            if (i >= this.menu.tier.inputs()) {
                g.blit(TEXTURE, this.leftPos + slot.x - 1, this.topPos + slot.y - CELL_ABOVE, CELL_U, 0, SLOT, CELL_H);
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
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, TEXT, false);
        g.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, TEXT, false);
        HiveReport report = this.menu.report;
        g.drawString(this.font, report.work(), TEXT_X, WORK_Y, TEXT, false);
        Component young = report.young();
        if (young != null) {
            g.drawString(this.font, young, TEXT_X, YOUNG_Y, TEXT, false);
        }
    }
}
