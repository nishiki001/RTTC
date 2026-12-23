package io.github.nishiki001.rttc.client;

import io.github.nishiki001.rttc.content.wood.ParquetPattern;
import io.github.nishiki001.rttc.content.wood.WoodworkingMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/** Vanilla's stonecutter with a second slot. All patterns fit without scrolling. */
final class WoodworkingScreen extends AbstractContainerScreen<WoodworkingMenu> {
    private static final ResourceLocation BACKGROUND = ResourceLocation.withDefaultNamespace("textures/gui/container/stonecutter.png");
    private static final ResourceLocation BUTTON = sprite("recipe"), CHOSEN = sprite("recipe_selected"), HOVERED = sprite("recipe_highlighted"), SCROLLER = sprite("scroller_disabled");
    private static final int GREY = 0xFFC6C6C6, COLUMNS = 4, WIDTH = 16, HEIGHT = 18, X = 52, Y = 15;
    /** Vanilla's own input slot in the picture. */
    private static final int SLOT_X = 19, SLOT_Y = 32, SLOT = 18;

    WoodworkingScreen(WoodworkingMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.titleLabelY--;
    }

    private static ResourceLocation sprite(String name) {
        return ResourceLocation.withDefaultNamespace("container/stonecutter/" + name);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
        int hovered = patternAt(mouseX, mouseY);
        ItemStack preview = hovered < 0 ? ItemStack.EMPTY : this.menu.preview(ParquetPattern.values()[hovered]);
        if (!preview.isEmpty()) {
            graphics.renderTooltip(this.font, preview, mouseX, mouseY);
        }
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int left = this.leftPos, top = this.topPos;
        graphics.blit(BACKGROUND, left, top, 0, 0, this.imageWidth, this.imageHeight);
        graphics.fill(left + SLOT_X, top + SLOT_Y, left + SLOT_X + SLOT, top + SLOT_Y + SLOT, GREY);
        graphics.blit(BACKGROUND, left + WoodworkingMenu.INPUT_X - 1, top + WoodworkingMenu.FIRST_Y - 1, SLOT_X, SLOT_Y, SLOT, SLOT);
        graphics.blit(BACKGROUND, left + WoodworkingMenu.INPUT_X - 1, top + WoodworkingMenu.SECOND_Y - 1, SLOT_X, SLOT_Y, SLOT, SLOT);
        graphics.blitSprite(SCROLLER, left + 119, top + 15, 12, 15);
        ParquetPattern[] patterns = ParquetPattern.values();
        int hovered = patternAt(mouseX, mouseY);
        for (int i = 0; i < patterns.length; i++) {
            ItemStack preview = this.menu.preview(patterns[i]);
            if (preview.isEmpty()) {
                return; // for none of them there is anything to see
            }
            int x = left + X + i % COLUMNS * WIDTH, y = top + Y + i / COLUMNS * HEIGHT;
            graphics.blitSprite(i == this.menu.pattern() ? CHOSEN : i == hovered ? HOVERED : BUTTON, x, y, WIDTH, HEIGHT);
            graphics.renderItem(preview, x, y + 1);
        }
    }

    /** Or -1. */
    private int patternAt(double mouseX, double mouseY) {
        double x = mouseX - this.leftPos - X, y = mouseY - this.topPos - Y;
        if (x < 0 || y < 0 || x >= COLUMNS * WIDTH) {
            return -1;
        }
        int pattern = (int) x / WIDTH + (int) y / HEIGHT * COLUMNS;
        return pattern < ParquetPattern.values().length ? pattern : -1;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int pattern = patternAt(mouseX, mouseY);
        if (pattern >= 0 && !this.menu.preview(ParquetPattern.values()[pattern]).isEmpty() && this.menu.clickMenuButton(this.minecraft.player, pattern)) {
            this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_STONECUTTER_SELECT_RECIPE, 1));
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, pattern);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }
}
