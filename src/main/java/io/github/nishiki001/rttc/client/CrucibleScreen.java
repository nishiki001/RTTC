package io.github.nishiki001.rttc.client;

import io.github.nishiki001.rttc.content.steam.SteamCrucibleBlockEntity;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.bronze.CrucibleBlockEntity;
import io.github.nishiki001.rttc.content.bronze.CrucibleMenu;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/** A hearth with a thermometer, which has a notch where metal melts. */
public class CrucibleScreen extends HearthScreen<CrucibleMenu> {
    private static final ResourceLocation HEAT = RTTC.id("hearth/heat");
    private static final int HEAT_X = 181, HEAT_Y = 21, HEAT_W = 8, HEAT_H = 58;

    public CrucibleScreen(CrucibleMenu menu, Inventory inventory, Component title) {
        this(menu, inventory, title, "crucible", CrucibleBlockEntity.TICKS_PER_ALLOY, false);
    }

    public static CrucibleScreen steam(CrucibleMenu menu, Inventory inventory, Component title) {
        return new CrucibleScreen(menu, inventory, title, "steam_crucible", SteamCrucibleBlockEntity.TICKS_WITH_STEAM, true);
    }

    private CrucibleScreen(CrucibleMenu menu, Inventory inventory, Component title, String texture, int ticks, boolean steam) {
        super(menu, inventory, title, RTTC.id("textures/gui/" + texture + ".png"), ticks, Component.translatable("gui.rttc.crucible.no_input"), steam);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        super.renderBg(g, partialTick, mouseX, mouseY);
        int filled = (this.menu.heat() - CrucibleBlockEntity.COLD) * HEAT_H / (CrucibleBlockEntity.MAX_HEAT - CrucibleBlockEntity.COLD);
        drawBar(g, HEAT, HEAT_X, HEAT_Y, HEAT_W, HEAT_H, Math.max(0, filled));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        if (isHovering(HEAT_X, HEAT_Y, HEAT_W, HEAT_H, mouseX, mouseY)) {
            Component heat = Component.translatable("gui.rttc.crucible.heat", this.menu.heat());
            g.renderComponentTooltip(this.font, this.menu.heat() >= CrucibleBlockEntity.MELTING ? List.of(heat) : List.of(heat,
                    Component.translatable("gui.rttc.crucible.too_cold", CrucibleBlockEntity.MELTING).withStyle(ChatFormatting.GRAY),
                    (this.steam ? Component.translatable("gui.rttc.crucible.steam")
                            : Component.translatable("gui.rttc.crucible.bellows", CrucibleBlockEntity.BELLOWS_SPEED)).withStyle(ChatFormatting.GRAY)), mouseX, mouseY);
        }
    }
}
