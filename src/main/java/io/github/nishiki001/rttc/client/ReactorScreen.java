package io.github.nishiki001.rttc.client;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.nuclear.ReactorBlockEntity;
import io.github.nishiki001.rttc.content.nuclear.ReactorCore;
import io.github.nishiki001.rttc.content.nuclear.ReactorMenu;
import io.github.nishiki001.rttc.content.nuclear.SteamTurbineBlockEntity;
import io.github.nishiki001.rttc.content.steam.BoilerBlockEntity;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

/** Rods that get too hot are red, the others green, already while one is still planning. Drawn by scripts/art/electric.py. */
public class ReactorScreen extends AbstractContainerScreen<ReactorMenu> {
    private static final ResourceLocation TEXTURE = RTTC.id("textures/gui/reactor.png");
    private static final ResourceLocation HEAT = RTTC.id("electric/heat"), WATER = RTTC.id("electric/water");
    private static final int GAUGE_Y = 19, GAUGE_W = 12, GAUGE_H = 88, HEAT_X = 11, WATER_X = 153;
    private static final int TEXT_Y = 112, LINE = 10, TEXT = 0x20242C, BAD = 0xA01010;
    private static final int GOOD_ROD = 0x6040D040, HOT_ROD = 0x90F02010;
    private static final int STEAM_PER_TURBINE = SteamTurbineBlockEntity.USERS * BoilerBlockEntity.MB * 20;

    public ReactorScreen(ReactorMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageHeight = ReactorMenu.HEIGHT;
        this.inventoryLabelY = this.imageHeight - 94;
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
        if (isHovering(HEAT_X, GAUGE_Y, GAUGE_W, GAUGE_H, mouseX, mouseY)) {
            g.renderTooltip(this.font, Component.translatable("gui.rttc.reactor.heat", 100 * this.menu.heat() / ReactorBlockEntity.MAX_HEAT), mouseX, mouseY);
        } else if (isHovering(WATER_X, GAUGE_Y, GAUGE_W, GAUGE_H, mouseX, mouseY)) {
            g.renderTooltip(this.font, Component.translatable("gui.rttc.reactor.water", Math.round(100 * this.menu.water())), mouseX, mouseY);
        }
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos, y = this.topPos;
        g.blit(TEXTURE, x, y, 0, 0, this.imageWidth, this.imageHeight);
        gauge(g, HEAT, HEAT_X, (float) this.menu.heat() / ReactorBlockEntity.MAX_HEAT);
        gauge(g, WATER, WATER_X, this.menu.water());
        ReactorCore core = this.menu.core();
        for (int i = 0; i < ReactorCore.SIZE; i++) {
            if (core.part(i) == ReactorCore.Part.FUEL_ROD) {
                int left = x + ReactorMenu.CORE_X + i % ReactorCore.WIDTH * 18, top = y + ReactorMenu.CORE_Y + i / ReactorCore.WIDTH * 18;
                g.fill(left, top, left + 16, top + 16, core.excess(i) > 0 ? HOT_ROD : GOOD_ROD);
            }
        }
    }

    private void gauge(GuiGraphics g, ResourceLocation sprite, int x, float level) {
        int full = Mth.clamp(Mth.ceil(level * GAUGE_H), 0, GAUGE_H);
        g.blitSprite(sprite, GAUGE_W, GAUGE_H, 0, GAUGE_H - full, this.leftPos + x, this.topPos + GAUGE_Y + GAUGE_H - full, GAUGE_W, full);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        super.renderLabels(g, mouseX, mouseY);
        ReactorCore core = this.menu.core();
        ReactorBlockEntity.State state = this.menu.state();
        boolean bad = state == ReactorBlockEntity.State.NO_WATER || state == ReactorBlockEntity.State.INCOMPLETE;
        int steam = core.cooled() * ReactorBlockEntity.STEAM;
        line(g, 0, Component.translatable("gui.rttc.reactor.steam", steam, String.format(Locale.ROOT, "%.1f", (float) steam / STEAM_PER_TURBINE)), TEXT);
        if (core.excess() > 0 && !bad) {
            line(g, 1, Component.translatable("gui.rttc.reactor.too_hot", core.excess()), BAD);
        } else {
            line(g, 1, Component.translatable("gui.rttc.reactor." + state.name().toLowerCase(Locale.ROOT)), bad ? BAD : TEXT);
        }
    }

    private void line(GuiGraphics g, int number, Component text, int color) {
        g.drawString(this.font, text, (this.imageWidth - this.font.width(text)) / 2, TEXT_Y + number * LINE, color, false);
    }
}
