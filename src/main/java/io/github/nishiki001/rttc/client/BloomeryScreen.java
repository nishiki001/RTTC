package io.github.nishiki001.rttc.client;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.stoneage.BloomeryBlockEntity;
import io.github.nishiki001.rttc.content.stoneage.BloomeryMenu;
import io.github.nishiki001.rttc.content.stoneage.FireStarterItem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

/** Ore, arrow, iron; a fuel bar over the charcoal slot; and the flame icon you click with something that makes fire. */
public class BloomeryScreen extends AbstractContainerScreen<BloomeryMenu> {
    private static final ResourceLocation TEXTURE = RTTC.id("textures/gui/bloomery.png");
    private static final int BAR_X = 28, BAR_Y = 17, BAR_W = 12, BAR_H = 32;
    private static final int ARROW_X = 89, ARROW_Y = 27, ARROW_W = 24, ARROW_H = 17;
    private static final int FLAME_X = 92, FLAME_Y = 50, FLAME_SIZE = 18;
    private static final int SPRITES_X = 176;

    public BloomeryScreen(BloomeryMenu menu, Inventory inventory, Component title) {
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
        if (isHovering(FLAME_X, FLAME_Y, FLAME_SIZE, FLAME_SIZE, mouseX, mouseY)) {
            String problem = this.menu.problem();
            g.renderTooltip(this.font, Component.translatable("gui.rttc.bloomery." + (problem == null ? "ignite" : problem)), mouseX, mouseY);
        } else if (isHovering(BAR_X, BAR_Y, BAR_W, BAR_H, mouseX, mouseY)) {
            int charcoal = Mth.positiveCeilDiv(this.menu.fuel(), BloomeryBlockEntity.TICKS_PER_CHARCOAL);
            g.renderTooltip(this.font, Component.translatable("gui.rttc.bloomery.fuel", charcoal, BloomeryBlockEntity.MAX_CHARCOAL), mouseX, mouseY);
        }
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos, y = this.topPos;
        g.blit(TEXTURE, x, y, 0, 0, this.imageWidth, this.imageHeight);
        int bar = Mth.positiveCeilDiv(this.menu.fuel() * BAR_H, BloomeryBlockEntity.MAX_FUEL);
        g.blit(TEXTURE, x + BAR_X, y + BAR_Y + BAR_H - bar, SPRITES_X, BAR_H - bar, BAR_W, bar);
        int arrow = this.menu.progress() * ARROW_W / BloomeryBlockEntity.TICKS_PER_ORE;
        g.blit(TEXTURE, x + ARROW_X, y + ARROW_Y, SPRITES_X, 32, arrow, ARROW_H);
        int flame = this.menu.lit() ? 2 : this.menu.problem() == null ? 1 : 0; // cold, ready, burning
        g.blit(TEXTURE, x + FLAME_X, y + FLAME_Y, SPRITES_X + flame * FLAME_SIZE, 49, FLAME_SIZE, FLAME_SIZE);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (isHovering(FLAME_X, FLAME_Y, FLAME_SIZE, FLAME_SIZE, mouseX, mouseY)) {
            if (FireStarterItem.isLighter(this.menu.getCarried())) {
                this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, BloomeryMenu.IGNITE);
            }
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }
}
