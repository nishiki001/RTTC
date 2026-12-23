package io.github.nishiki001.rttc.client;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.cultivator.CultivatorBlockEntity;
import io.github.nishiki001.rttc.content.cultivator.CultivatorMenu;
import io.github.nishiki001.rttc.content.cultivator.Field;
import io.github.nishiki001.rttc.content.cultivator.Plan;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** The field from above, with the tower in its middle and the front at the bottom. */
public class CultivatorScreen extends MachineScreen<CultivatorMenu> {
    private static final ResourceLocation TEXTURE = RTTC.id("textures/gui/cultivator.png");
    private static final ResourceLocation ENERGY = RTTC.id("electric/tall_energy"), WATER = RTTC.id("electric/water");
    private static final int GAUGE_Y = 19, GAUGE_W = 12, GAUGE_H = 88, ENERGY_X = 11, WATER_X = 28;
    private static final int TILE = 11, TILES = 4, QUARTER = TILE * TILES, TOWER = CultivatorMenu.FIELD_SIZE / 2 - TILE;
    private static final int TEXT_Y = 132, TEXT = 0x3A2A10, BAD = 0xA01010, PROBLEM = 0xFFE02020, FADED = 0x90606468;
    /** Whether fruit trees are picked or cut: a button between the slot and the middle of the field. */
    private static final ResourceLocation PICK = RTTC.id("cultivator/pick"), CUT = RTTC.id("cultivator/cut");
    private static final int BUTTON = 12;
    private static final int FED_X = 147, FED_Y = 75, FED_W = 16;

    public CultivatorScreen(CultivatorMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, TEXTURE);
        this.imageHeight = CultivatorMenu.HEIGHT;
        this.inventoryLabelY = this.imageHeight; // no room, and nobody needs it
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        if (isHovering(ENERGY_X, GAUGE_Y, GAUGE_W, GAUGE_H, mouseX, mouseY)) {
            g.renderTooltip(this.font, Component.translatable("gui.rttc.cultivator.energy", Math.round(100 * this.menu.energy())), mouseX, mouseY);
        } else if (isHovering(WATER_X, GAUGE_Y, GAUGE_W, GAUGE_H, mouseX, mouseY)) {
            g.renderTooltip(this.font, Component.translatable("gui.rttc.reactor.water", Math.round(100 * this.menu.water())), mouseX, mouseY);
        } else if (buttonAt(mouseX, mouseY) >= 0) {
            g.renderTooltip(this.font, Component.translatable("gui.rttc.cultivator." + (this.menu.isForWood(buttonAt(mouseX, mouseY)) ? "cut" : "pick")), mouseX, mouseY);
        } else if (this.hoveredSlot == null || !this.hoveredSlot.hasItem()) {
            for (int i = 0; i < Field.QUARTERS; i++) {
                if (isHovering(CultivatorMenu.FIELD_X + i % 2 * QUARTER, CultivatorMenu.FIELD_Y + i / 2 * QUARTER, QUARTER, QUARTER, mouseX, mouseY)) {
                    g.renderTooltip(this.font, tooltip(i), mouseX, mouseY);
                }
            }
        }
    }

    private int buttonX(int quarter) {
        return this.menu.slots.get(quarter).x + 2;
    }

    private int buttonY(int quarter) {
        return this.menu.slots.get(quarter).y + (quarter < 2 ? 18 : -14);
    }

    /** The quarter whose button is there, or -1. */
    private int buttonAt(double mouseX, double mouseY) {
        for (int i = 0; i < Field.QUARTERS; i++) {
            if (Plan.canChoose(this.menu.plan(i)) && isHovering(buttonX(i), buttonY(i), BUTTON, BUTTON, mouseX, mouseY)) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int quarter = buttonAt(mouseX, mouseY);
        if (quarter < 0) {
            return super.mouseClicked(mouseX, mouseY, button);
        }
        this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, quarter);
        this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1));
        return true;
    }

    private Component tooltip(int quarter) {
        Item item = this.menu.plan(quarter);
        Plan plan = this.menu.kind(quarter);
        return plan == null ? Component.translatable("gui.rttc.cultivator.nothing")
                : this.menu.isFull(quarter) ? Component.translatable("gui.rttc.cultivator.full")
                : this.menu.lacksSeeds(quarter) ? Component.translatable("gui.rttc.cultivator.needs", item.getDescription())
                : Component.translatable("gui.rttc.cultivator." + plan.name().toLowerCase(Locale.ROOT), item.getDescription());
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        super.renderBg(g, partialTick, mouseX, mouseY);
        gauge(g, ENERGY, ENERGY_X, GAUGE_Y, GAUGE_W, GAUGE_H, this.menu.energy());
        gauge(g, WATER, WATER_X, GAUGE_Y, GAUGE_W, GAUGE_H, this.menu.water());
        int x = this.leftPos + CultivatorMenu.FIELD_X, y = this.topPos + CultivatorMenu.FIELD_Y;
        for (int i = 0; i < Field.QUARTERS; i++) {
            Plan plan = this.menu.kind(i);
            boolean grass = plan != Plan.CROPS && plan != Plan.STEMS && plan != null;
            tiles(g, x + i % 2 * QUARTER, y + i / 2 * QUARTER, TILES, ResourceLocation.withDefaultNamespace(plan == null ? "block/dirt" : grass ? "block/grass_block_top" : "block/farmland_moist"), grass);
        }
        tiles(g, x + TOWER, y + TOWER, 2, RTTC.id("block/waxed_adobe_bricks"), false);
        for (int i = 0; i < Field.QUARTERS; i++) {
            int left = this.leftPos + this.menu.slots.get(i).x, top = this.topPos + this.menu.slots.get(i).y;
            g.blit(TEXTURE, left - 1, top - 1, 176, 0, 18, 18);
            Item item = this.menu.plan(i);
            if (item != Items.AIR && !this.menu.slots.get(i).hasItem()) {
                g.renderFakeItem(new ItemStack(item), left, top);
                g.fill(RenderType.guiGhostRecipeOverlay(), left, top, left + 16, top + 16, FADED);
            }
            if (Plan.canChoose(item)) {
                g.blitSprite(this.menu.isForWood(i) ? CUT : PICK, this.leftPos + buttonX(i), this.topPos + buttonY(i), BUTTON, BUTTON);
                if (buttonAt(mouseX, mouseY) == i) {
                    g.renderOutline(this.leftPos + buttonX(i), this.topPos + buttonY(i), BUTTON, BUTTON, 0xFFFFFFFF);
                }
            }
            if (this.menu.isFull(i) || this.menu.lacksSeeds(i)) {
                g.renderOutline(left - 1, top - 1, 18, 18, PROBLEM);
            }
        }
        g.fill(this.leftPos + FED_X, this.topPos + FED_Y, this.leftPos + FED_X + Math.round(FED_W * this.menu.fertilizer()), this.topPos + FED_Y + 3, 0xFF5CA83C);
    }

    private void tiles(GuiGraphics g, int x, int y, int count, ResourceLocation texture, boolean grass) {
        TextureAtlasSprite sprite = this.minecraft.getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(texture);
        for (int i = 0; i < count * count; i++) {
            g.blit(x + i % count * TILE, y + i / count * TILE, 0, TILE, TILE, sprite, grass ? 0.45F : 0.9F, grass ? 0.72F : 0.9F, grass ? 0.3F : 0.9F, 1);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        super.renderLabels(g, mouseX, mouseY);
        CultivatorBlockEntity.State state = this.menu.state();
        Component text = Component.translatable("gui.rttc.cultivator.state." + state.name().toLowerCase(Locale.ROOT), this.menu.width(), this.menu.width());
        g.drawString(this.font, text, (this.imageWidth - this.font.width(text)) / 2, TEXT_Y, state == CultivatorBlockEntity.State.RUNNING ? TEXT : BAD, false);
    }
}
