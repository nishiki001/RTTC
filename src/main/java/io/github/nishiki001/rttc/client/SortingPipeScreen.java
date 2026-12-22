package io.github.nishiki001.rttc.client;

import io.github.nishiki001.rttc.content.pipe.SortingPipeMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/** Vanilla's double chest, with the colour of a side next to its row. The same colours are on the pipe's arms. */
public class SortingPipeScreen extends AbstractContainerScreen<SortingPipeMenu> {
    private static final ResourceLocation CHEST = ResourceLocation.withDefaultNamespace("textures/gui/container/generic_54.png");
    /** In the order of {@link Direction}, as in scripts/art/steam.py. */
    private static final int[] COLORS = {0xFF3C3C40, 0xFFE8E8E8, 0xFF3C64D2, 0xFFC83232, 0xFF3CA03C, 0xFFE6C832};
    private static final int BAR_X = 2, BAR_WIDTH = 5, FIRST_ROW = 18;

    public SortingPipeScreen(SortingPipeMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageHeight = 222;
        this.inventoryLabelY = this.imageHeight - 94;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
        int row = Math.floorDiv(mouseY - this.topPos - FIRST_ROW, SortingPipeMenu.SLOT), x = mouseX - this.leftPos;
        if (row >= 0 && row < SortingPipeMenu.ROWS && x >= BAR_X && x < BAR_X + BAR_WIDTH) {
            g.renderTooltip(this.font, Component.translatable("gui.rttc.side." + Direction.values()[row].getSerializedName()), mouseX, mouseY);
        }
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        g.blit(CHEST, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);
        for (int row = 0; row < SortingPipeMenu.ROWS; row++) {
            int x = this.leftPos + BAR_X, y = this.topPos + FIRST_ROW + row * SortingPipeMenu.SLOT;
            g.fill(x, y, x + BAR_WIDTH, y + 16, 0xFF373737);
            g.fill(x + 1, y + 1, x + BAR_WIDTH - 1, y + 15, COLORS[row]);
        }
    }
}
