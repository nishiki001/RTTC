package io.github.nishiki001.rttc.client;

import io.github.nishiki001.rttc.content.storage.MetalChestMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/** Put together from pieces of vanilla's chest screen, so that it follows the resource pack. */
public class MetalChestScreen extends AbstractContainerScreen<MetalChestMenu> {
    private static final ResourceLocation CHEST = ResourceLocation.withDefaultNamespace("textures/gui/container/generic_54.png");
    private static final int SLOT = MetalChestMenu.SLOT, BORDER = 7, TOP = 17, WIDE = 9 * SLOT;
    private static final int INVENTORY_V = 126, INVENTORY_HEIGHT = 96, PLAIN_U = 5;

    public MetalChestScreen(MetalChestMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 2 * BORDER + menu.metal.columns * SLOT;
        this.imageHeight = TOP + menu.metal.rows * SLOT + INVENTORY_HEIGHT + 1;
        this.inventoryLabelX = 8 + (this.imageWidth - 2 * BORDER - WIDE) / 2;
        this.inventoryLabelY = this.imageHeight - 94;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int y = this.topPos;
        strip(g, y, 0, TOP);
        y += TOP;
        for (int row = 0; row < this.menu.metal.rows; row++) {
            strip(g, y, TOP, SLOT);
            y += SLOT;
        }
        int side = (this.imageWidth - 2 * BORDER - WIDE) / 2;
        g.blit(CHEST, this.leftPos, y, 0, INVENTORY_V, BORDER, INVENTORY_HEIGHT);
        if (side > 0) { // plain, next to the player's nine slots
            g.blit(CHEST, this.leftPos + BORDER, y, side, INVENTORY_HEIGHT, PLAIN_U, INVENTORY_V, 1, INVENTORY_HEIGHT, 256, 256);
            g.blit(CHEST, this.leftPos + BORDER + side + WIDE, y, side, INVENTORY_HEIGHT, PLAIN_U, INVENTORY_V, 1, INVENTORY_HEIGHT, 256, 256);
        }
        g.blit(CHEST, this.leftPos + BORDER + side, y, BORDER, INVENTORY_V, WIDE, INVENTORY_HEIGHT);
        g.blit(CHEST, this.leftPos + this.imageWidth - BORDER, y, BORDER + WIDE, INVENTORY_V, BORDER, INVENTORY_HEIGHT);
    }

    /** A piece of the upper half over the whole width. */
    private void strip(GuiGraphics g, int y, int v, int height) {
        int width = this.imageWidth - 2 * BORDER;
        g.blit(CHEST, this.leftPos, y, 0, v, BORDER, height);
        for (int x = 0; x < width; x += WIDE) {
            g.blit(CHEST, this.leftPos + BORDER + x, y, BORDER, v, Math.min(WIDE, width - x), height);
        }
        g.blit(CHEST, this.leftPos + this.imageWidth - BORDER, y, BORDER + WIDE, v, BORDER, height);
    }
}
