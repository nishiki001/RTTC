package io.github.nishiki001.rttc.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** The screen of an electric machine: its title in the middle, and gauges that fill from the bottom. */
public abstract class MachineScreen<T extends AbstractContainerMenu> extends AbstractContainerScreen<T> {
    private final ResourceLocation texture;

    protected MachineScreen(T menu, Inventory inventory, Component title, ResourceLocation texture) {
        super(menu, inventory, title);
        this.texture = texture;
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
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        g.blit(this.texture, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);
    }

    /** level goes from 0 to 1. The sprite is as big as the full gauge. */
    protected final void gauge(GuiGraphics g, ResourceLocation sprite, int x, int y, int width, int height, float level) {
        int full = Mth.clamp(Mth.ceil(level * height), 0, height);
        g.blitSprite(sprite, width, height, 0, height - full, this.leftPos + x, this.topPos + y + height - full, width, full);
    }
}
