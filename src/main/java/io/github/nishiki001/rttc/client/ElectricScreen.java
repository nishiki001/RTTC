package io.github.nishiki001.rttc.client;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.electric.ElectricMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

/** The gauge shows how much of the power that it wants arrives. Drawn by scripts/art/electric.py. */
public class ElectricScreen extends AbstractContainerScreen<ElectricMenu> {
    private static final ResourceLocation TEXTURE = RTTC.id("textures/gui/electric_machine.png");
    private static final ResourceLocation GAUGE = RTTC.id("electric/gauge"), ARROW = RTTC.id("electric/arrow"), ARROW_FULL = RTTC.id("electric/arrow_full");
    private static final int GAUGE_X = 25, GAUGE_Y = 20, GAUGE_W = 12, GAUGE_H = 48;
    private static final int ARROW_X = 80, ARROW_Y = 35, ARROW_W = 24, ARROW_H = 17;

    public ElectricScreen(ElectricMenu menu, Inventory inventory, Component title) {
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
        if (isHovering(GAUGE_X, GAUGE_Y, GAUGE_W, GAUGE_H, mouseX, mouseY)) {
            g.renderTooltip(this.font, !this.menu.isWorking() ? Component.translatable("gui.rttc.electric.idle", this.menu.power())
                    : this.menu.received() == 0 ? Component.translatable("gui.rttc.electric.no_power", this.menu.power())
                    : Component.translatable("gui.rttc.electric.power", this.menu.received(), this.menu.power(), this.menu.loss()), mouseX, mouseY);
        }
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos, y = this.topPos;
        g.blit(TEXTURE, x, y, 0, 0, this.imageWidth, this.imageHeight);
        int power = Mth.clamp(Mth.positiveCeilDiv(this.menu.received() * GAUGE_H, Math.max(1, this.menu.power())), 0, GAUGE_H);
        g.blitSprite(GAUGE, GAUGE_W, GAUGE_H, 0, GAUGE_H - power, x + GAUGE_X, y + GAUGE_Y + GAUGE_H - power, GAUGE_W, power);
        g.blitSprite(ARROW, x + ARROW_X, y + ARROW_Y, ARROW_W, ARROW_H);
        g.blitSprite(ARROW_FULL, ARROW_W, ARROW_H, 0, 0, x + ARROW_X, y + ARROW_Y, Mth.ceil(this.menu.progress() * ARROW_W), ARROW_H);
    }
}
