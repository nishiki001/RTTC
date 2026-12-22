package io.github.nishiki001.rttc.client;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.electric.AccumulatorBlockEntity;
import io.github.nishiki001.rttc.content.electric.AccumulatorMenu;
import io.github.nishiki001.rttc.electric.EnergyItem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

/** From left to right: a battery that is emptied, what is stored, and something that is charged. Drawn by scripts/art/electric.py. */
public class AccumulatorScreen extends AbstractContainerScreen<AccumulatorMenu> {
    private static final ResourceLocation TEXTURE = RTTC.id("textures/gui/accumulator.png");
    private static final ResourceLocation CHARGE = RTTC.id("electric/charge"), ARROW = RTTC.id("electric/arrow"), ARROW_FULL = RTTC.id("electric/arrow_full");
    private static final int CHARGE_X = 76, CHARGE_Y = 20, CHARGE_W = 24, CHARGE_H = 48;
    private static final int IN_X = 47, OUT_X = 105, ARROW_Y = 35, ARROW_W = 24, ARROW_H = 17;

    public AccumulatorScreen(AccumulatorMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected void init() {
        super.init();
        this.titleLabelX = (this.imageWidth - this.font.width(this.title)) / 2;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
        if (isHovering(CHARGE_X, CHARGE_Y, CHARGE_W, CHARGE_H, mouseX, mouseY)) {
            g.renderTooltip(this.font, EnergyItem.describe(this.menu.energy(), AccumulatorBlockEntity.CAPACITY), mouseX, mouseY);
        }
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos, y = this.topPos;
        g.blit(TEXTURE, x, y, 0, 0, this.imageWidth, this.imageHeight);
        int full = Mth.ceil((float) this.menu.energy() * CHARGE_H / AccumulatorBlockEntity.CAPACITY);
        g.blitSprite(CHARGE, CHARGE_W, CHARGE_H, 0, CHARGE_H - full, x + CHARGE_X, y + CHARGE_Y + CHARGE_H - full, CHARGE_W, full);
        g.blitSprite(this.menu.isEmptying() ? ARROW_FULL : ARROW, x + IN_X, y + ARROW_Y, ARROW_W, ARROW_H);
        g.blitSprite(this.menu.isCharging() ? ARROW_FULL : ARROW, x + OUT_X, y + ARROW_Y, ARROW_W, ARROW_H);
    }
}
