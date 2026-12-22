package io.github.nishiki001.rttc.client;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.workbench.PatternGrid;
import io.github.nishiki001.rttc.content.workbench.WorkbenchBlockEntity;
import io.github.nishiki001.rttc.content.workbench.WorkbenchMenu;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/** A crafting table with ghosts of what is missing. Drawn by scripts/art/electric.py. */
public class WorkbenchScreen extends MachineScreen<WorkbenchMenu> {
    private static final ResourceLocation TEXTURE = RTTC.id("textures/gui/automatic_workbench.png");
    private static final ResourceLocation ARROW = RTTC.id("electric/arrow"), ARROW_FULL = RTTC.id("electric/arrow_full");
    private static final WidgetSprites CLEAR = new WidgetSprites(RTTC.id("workbench/clear"), RTTC.id("workbench/clear_highlighted"));
    private static final int ARROW_X = 90, ARROW_Y = 35, ARROW_W = 24, ARROW_H = 17;
    private static final int CLEAR_X = 12, CLEAR_Y = 17, CLEAR_SIZE = 12;
    private static final int GHOST = 0x80C09A62; // the colour of a slot over it

    public WorkbenchScreen(WorkbenchMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, TEXTURE);
    }

    @Override
    protected void init() {
        super.init();
        Component clear = Component.translatable("gui.rttc.workbench.clear");
        ImageButton button = new ImageButton(this.leftPos + CLEAR_X, this.topPos + CLEAR_Y, CLEAR_SIZE, CLEAR_SIZE, CLEAR,
                b -> clear(), clear);
        button.setTooltip(Tooltip.create(clear));
        addRenderableWidget(button);
    }

    private void clear() {
        if (this.menu.clickMenuButton(this.minecraft.player, WorkbenchMenu.CLEAR)) {
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, WorkbenchMenu.CLEAR);
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        if (isHovering(ARROW_X, ARROW_Y, ARROW_W, ARROW_H, mouseX, mouseY)) {
            g.renderTooltip(this.font, Component.translatable("gui.rttc.workbench." + this.menu.status().name().toLowerCase(Locale.ROOT), WorkbenchBlockEntity.POWER), mouseX, mouseY);
        }
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        super.renderBg(g, partialTick, mouseX, mouseY);
        int x = this.leftPos, y = this.topPos;
        g.blitSprite(ARROW, x + ARROW_X, y + ARROW_Y, ARROW_W, ARROW_H);
        g.blitSprite(ARROW_FULL, ARROW_W, ARROW_H, 0, 0, x + ARROW_X, y + ARROW_Y, Mth.ceil(this.menu.progress() * ARROW_W), ARROW_H);
        for (int i = 0; i < PatternGrid.SIZE; i++) {
            ItemStack missing = this.menu.missing(i);
            if (!missing.isEmpty()) {
                int slotX = x + this.menu.getSlot(i).x, slotY = y + this.menu.getSlot(i).y;
                g.renderFakeItem(missing, slotX, slotY);
                g.fill(RenderType.guiGhostRecipeOverlay(), slotX, slotY, slotX + 16, slotY + 16, GHOST);
            }
        }
    }
}
