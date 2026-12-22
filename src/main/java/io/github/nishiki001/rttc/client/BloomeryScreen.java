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

/**
 * Ore, a channel of molten iron, ingots; a chamber of charcoal over its slot; and the flame icon you click with something
 * that makes fire. Drawn by scripts/art/bloomery_gui.py; the moving parts are animated sprites, like the furnace's.
 */
public class BloomeryScreen extends AbstractContainerScreen<BloomeryMenu> {
    private static final ResourceLocation TEXTURE = RTTC.id("textures/gui/bloomery.png");
    private static final ResourceLocation FUEL = RTTC.id("bloomery/fuel"), FUEL_LIT = RTTC.id("bloomery/fuel_lit");
    private static final ResourceLocation CHANNEL = RTTC.id("bloomery/channel"), PROGRESS = RTTC.id("bloomery/progress");
    private static final ResourceLocation FLAME_COLD = RTTC.id("bloomery/flame_cold"), FLAME_READY = RTTC.id("bloomery/flame_ready"),
            FLAME_LIT = RTTC.id("bloomery/flame_lit");
    private static final int FUEL_X = 21, FUEL_Y = 21, FUEL_W = 22, FUEL_H = 58;
    public static final int ARROW_X = 87, ARROW_Y = 35, ARROW_W = 52, ARROW_H = 25;
    private static final int FLAME_X = 101, FLAME_Y = 70, FLAME_SIZE = 24;

    public BloomeryScreen(BloomeryMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 200;
        this.imageHeight = 208;
        this.inventoryLabelX = 20;
        this.inventoryLabelY = 115;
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
        } else if (isHovering(FUEL_X, FUEL_Y, FUEL_W, FUEL_H, mouseX, mouseY)) {
            int charcoal = Mth.positiveCeilDiv(this.menu.fuel(), BloomeryBlockEntity.TICKS_PER_CHARCOAL);
            g.renderTooltip(this.font, Component.translatable("gui.rttc.bloomery.fuel", charcoal, BloomeryBlockEntity.MAX_CHARCOAL), mouseX, mouseY);
        }
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos, y = this.topPos;
        g.blit(TEXTURE, x, y, 0, 0, this.imageWidth, this.imageHeight);
        int fuel = Mth.positiveCeilDiv(this.menu.fuel() * FUEL_H, BloomeryBlockEntity.MAX_FUEL);
        g.blitSprite(this.menu.lit() ? FUEL_LIT : FUEL, FUEL_W, FUEL_H, 0, FUEL_H - fuel, x + FUEL_X, y + FUEL_Y + FUEL_H - fuel, FUEL_W, fuel);
        drawArrow(g, x + ARROW_X, y + ARROW_Y, this.menu.progress() / (float) BloomeryBlockEntity.TICKS_PER_ORE);
        ResourceLocation flame = this.menu.lit() ? FLAME_LIT : this.menu.problem() == null ? FLAME_READY : FLAME_COLD;
        g.blitSprite(flame, x + FLAME_X, y + FLAME_Y, FLAME_SIZE, FLAME_SIZE);
    }

    /** The channel with molten iron in it, {@code progress} from 0 to 1. Also used by the JEI page. */
    public static void drawArrow(GuiGraphics g, int x, int y, float progress) {
        g.blitSprite(CHANNEL, x, y, ARROW_W, ARROW_H);
        g.blitSprite(PROGRESS, ARROW_W, ARROW_H, 0, 0, x, y, Mth.ceil(progress * ARROW_W), ARROW_H);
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
