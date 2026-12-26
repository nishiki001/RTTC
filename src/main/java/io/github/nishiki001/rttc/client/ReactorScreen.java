package io.github.nishiki001.rttc.client;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.nuclear.ReactorBlockEntity;
import io.github.nishiki001.rttc.content.nuclear.ReactorCore;
import io.github.nishiki001.rttc.content.nuclear.ReactorMenu;
import io.github.nishiki001.rttc.content.nuclear.SteamTurbineBlockEntity;
import io.github.nishiki001.rttc.content.steam.BoilerBlockEntity;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/** Rods that get too hot are red, the others green, already while one is still planning. Drawn by scripts/art/electric.py and reactor_steam.py. */
public class ReactorScreen extends MachineScreen<ReactorMenu> {
    private static final ResourceLocation HEAT = RTTC.id("electric/heat"), WATER = RTTC.id("electric/water"), STEAM = RTTC.id("electric/steam");
    private static final int GAUGE_Y = ReactorMenu.CORE_Y + 1, GAUGE_W = 12, HEAT_X = 11;
    private static final int LINE = 9, TITLE = 0x404040, TEXT = 0x20242C, BAD = 0xA01010;
    private static final int GOOD_ROD = 0x6040D040, HOT_ROD = 0x90F02010;
    private static final int STEAM_PER_TURBINE = SteamTurbineBlockEntity.USERS * BoilerBlockEntity.MB * 20;

    private final int gaugeHeight, waterX, steamX;

    public ReactorScreen(ReactorMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, RTTC.id("textures/gui/reactor_" + menu.width + ".png"));
        this.imageWidth = menu.imageWidth;
        this.imageHeight = menu.imageHeight;
        this.gaugeHeight = 18 * menu.width - 2;
        this.waterX = menu.imageWidth - 39;
        this.steamX = menu.imageWidth - 23;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        if (isHovering(HEAT_X, GAUGE_Y, GAUGE_W, this.gaugeHeight, mouseX, mouseY)) {
            g.renderTooltip(this.font, Component.translatable("gui.rttc.reactor.heat", ReactorBlockEntity.degrees(this.menu.heat()), ReactorBlockEntity.degrees(ReactorBlockEntity.MAX_HEAT)), mouseX, mouseY);
        } else if (isHovering(this.waterX, GAUGE_Y, GAUGE_W, this.gaugeHeight, mouseX, mouseY)) {
            g.renderTooltip(this.font, Component.translatable("gui.rttc.reactor.water", this.menu.water(), ReactorBlockEntity.CAPACITY), mouseX, mouseY);
        } else if (isHovering(this.steamX, GAUGE_Y, GAUGE_W, this.gaugeHeight, mouseX, mouseY)) {
            g.renderTooltip(this.font, Component.translatable("gui.rttc.reactor.steam_tank", this.menu.steam(), ReactorBlockEntity.CAPACITY), mouseX, mouseY);
        }
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        super.renderBg(g, partialTick, mouseX, mouseY);
        int x = this.leftPos, y = this.topPos;
        gauge(g, HEAT, HEAT_X, GAUGE_Y, GAUGE_W, this.gaugeHeight, (float) this.menu.heat() / ReactorBlockEntity.MAX_HEAT);
        gauge(g, WATER, this.waterX, GAUGE_Y, GAUGE_W, this.gaugeHeight, (float) this.menu.water() / ReactorBlockEntity.CAPACITY);
        gauge(g, STEAM, this.steamX, GAUGE_Y, GAUGE_W, this.gaugeHeight, (float) this.menu.steam() / ReactorBlockEntity.CAPACITY);
        ReactorCore core = this.menu.core();
        for (int row = 0; row < this.menu.width; row++) {
            for (int column = 0; column < this.menu.width; column++) {
                int place = ReactorCore.place(this.menu.width, row, column);
                if (core.part(place) == ReactorCore.Part.FUEL_ROD) {
                    int left = x + this.menu.coreX + column * 18, top = y + ReactorMenu.CORE_Y + row * 18;
                    g.fill(left, top, left + 16, top + 16, core.excess(place) > 0 ? HOT_ROD : GOOD_ROD);
                }
            }
        }
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, TITLE, false); // no room for the word "Inventory"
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
        g.drawString(this.font, text, (this.imageWidth - this.font.width(text)) / 2, ReactorMenu.CORE_Y + 18 * this.menu.width + 4 + number * LINE, color, false);
    }
}
