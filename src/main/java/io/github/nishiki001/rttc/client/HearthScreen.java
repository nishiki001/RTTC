package io.github.nishiki001.rttc.client;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.stoneage.FireStarterItem;
import io.github.nishiki001.rttc.hearth.HearthBlockEntity;
import io.github.nishiki001.rttc.hearth.HearthMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

/**
 * Inputs, a channel of molten metal, the result; a chamber of charcoal over its slot; and the flame icon you click with something
 * that makes fire. Drawn by scripts/art/hearth_gui.py; the moving parts are animated sprites, like the furnace's.
 */
public abstract class HearthScreen<M extends HearthMenu> extends AbstractContainerScreen<M> {
    private static final ResourceLocation FUEL = RTTC.id("hearth/fuel"), FUEL_LIT = RTTC.id("hearth/fuel_lit");
    private static final ResourceLocation CHANNEL = RTTC.id("hearth/channel"), PROGRESS = RTTC.id("hearth/progress");
    private static final ResourceLocation FLAME_COLD = RTTC.id("hearth/flame_cold"), FLAME_READY = RTTC.id("hearth/flame_ready"),
            FLAME_LIT = RTTC.id("hearth/flame_lit");
    private static final int FUEL_X = 21, FUEL_Y = 21, FUEL_W = 22, FUEL_H = 58;
    public static final int ARROW_X = 87, ARROW_Y = 35, ARROW_W = 52, ARROW_H = 25;
    /** Charcoal and steam that blend on their way to the fire. */
    private static final ResourceLocation MIX_CHANNEL = RTTC.id("hearth/mix_channel"), MIX = RTTC.id("hearth/mix");
    private static final int MIX_X = 50, MIX_Y = 76, MIX_W = 46, MIX_H = 13;
    private static final int FLAME_X = 101, FLAME_Y = 70, FLAME_SIZE = 24;

    private final ResourceLocation texture;
    private final int ticks;
    private final Component noInput;
    protected final boolean steam;

    /** ticks for one result; noInput says what to put in; steam is for those that run on it. */
    protected HearthScreen(M menu, Inventory inventory, Component title, ResourceLocation texture, int ticks, Component noInput, boolean steam) {
        super(menu, inventory, title);
        this.texture = texture;
        this.ticks = ticks;
        this.noInput = noInput;
        this.steam = steam;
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
            g.renderTooltip(this.font, switch (this.menu.problem()) {
                case NONE -> Component.translatable("gui.rttc.hearth.ignite");
                case ALREADY_LIT -> Component.translatable("gui.rttc.hearth.already_lit");
                case NO_INPUT -> this.noInput;
                case NO_FUEL -> Component.translatable("gui.rttc.hearth.no_fuel", fuelName());
                case OUTPUT_FULL -> Component.translatable("gui.rttc.hearth.output_full");
            }, mouseX, mouseY);
        } else if (isHovering(FUEL_X, FUEL_Y, FUEL_W, FUEL_H, mouseX, mouseY)) {
            int pieces = Mth.positiveCeilDiv(this.menu.fuel(), HearthBlockEntity.TICKS_PER_FUEL);
            g.renderTooltip(this.font, Component.translatable("gui.rttc.hearth.fuel", fuelName(), pieces, HearthBlockEntity.MAX_FUEL_ITEMS), mouseX, mouseY);
        } else if (this.steam && isHovering(MIX_X, MIX_Y, MIX_W, MIX_H, mouseX, mouseY)) {
            g.renderTooltip(this.font, Component.translatable(!this.menu.steam() ? "gui.rttc.hearth.no_steam"
                    : this.menu.lit() ? "gui.rttc.hearth.steam" : "gui.rttc.hearth.steam_ready"), mouseX, mouseY);
        }
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos, y = this.topPos;
        g.blit(this.texture, x, y, 0, 0, this.imageWidth, this.imageHeight);
        int fuel = Mth.positiveCeilDiv(this.menu.fuel() * FUEL_H, HearthBlockEntity.MAX_FUEL);
        drawBar(g, this.menu.lit() ? FUEL_LIT : FUEL, FUEL_X, FUEL_Y, FUEL_W, FUEL_H, fuel);
        drawArrow(g, x + ARROW_X, y + ARROW_Y, this.menu.progress() / (float) this.ticks);
        if (this.steam) {
            g.blitSprite(this.menu.lit() && this.menu.steam() ? MIX : MIX_CHANNEL, x + MIX_X, y + MIX_Y, MIX_W, MIX_H);
        }
        ResourceLocation flame = this.menu.lit() ? FLAME_LIT : this.menu.problem() == HearthBlockEntity.Problem.NONE ? FLAME_READY : FLAME_COLD;
        g.blitSprite(flame, x + FLAME_X, y + FLAME_Y, FLAME_SIZE, FLAME_SIZE);
    }

    private Component fuelName() {
        return this.menu.fuelKind().item().getDescription();
    }

    /** The lowest {@code filled} pixels of an upright bar. */
    protected void drawBar(GuiGraphics g, ResourceLocation sprite, int x, int y, int width, int height, int filled) {
        g.blitSprite(sprite, width, height, 0, height - filled, this.leftPos + x, this.topPos + y + height - filled, width, filled);
    }

    /** The channel with molten metal in it, {@code progress} from 0 to 1. Also used by the JEI pages. */
    public static void drawArrow(GuiGraphics g, int x, int y, float progress) {
        g.blitSprite(CHANNEL, x, y, ARROW_W, ARROW_H);
        g.blitSprite(PROGRESS, ARROW_W, ARROW_H, 0, 0, x, y, Mth.ceil(progress * ARROW_W), ARROW_H);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (isHovering(FLAME_X, FLAME_Y, FLAME_SIZE, FLAME_SIZE, mouseX, mouseY)) {
            if (FireStarterItem.isLighter(this.menu.getCarried())) {
                this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, HearthMenu.IGNITE);
            }
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }
}
