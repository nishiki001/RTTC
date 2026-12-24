package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.nishiki001.rttc.content.rail.MapMenu;
import io.github.nishiki001.rttc.content.rail.RailChart;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlainTextButton;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.Level;

/** The whole window is the map: drag to move it, turn the wheel to come closer to where the mouse is. */
final class RailMapScreen extends AbstractContainerScreen<MapMenu> {
    private static final int MARGIN = 40, BAR = 60;
    private static final float CLOSER = 1.25F, LARGEST = 24, THIN = 2, THICK = 5;
    /** Round numbers for the bar that shows how far things are, in blocks. */
    private static final int[] LENGTHS = {10, 20, 50, 100, 200, 500, 1000, 2000, 5000, 10000};
    /** Pixels for a cell, and which place on the map is in the middle. Not set until there is a map of this dimension. */
    private float cell, middleX, middleZ;
    private ResourceKey<Level> shown;
    private PlainTextButton page;

    RailMapScreen(MapMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected void init() {
        this.imageWidth = this.width;
        this.imageHeight = this.height;
        super.init();
        this.page = null;
        this.shown = null; // the window may have another size
    }

    /** Smallest that is useful: all of it. */
    private float fit(RailChart chart) {
        return Math.min(LARGEST, Math.min((this.width - 2F * MARGIN) / chart.wide(), (this.height - 2F * MARGIN) / chart.high()));
    }

    private void prepare(RailChart chart) {
        if (chart.wide() > 0 && !chart.dimension().equals(this.shown)) {
            this.shown = chart.dimension();
            this.cell = Math.min(LARGEST / 3, fit(chart));
            this.middleX = chart.wide() / 2F;
            this.middleZ = chart.high() / 2F;
            if (this.page != null) {
                removeWidget(this.page);
            }
            Component name = Component.literal(MapBoardRenderer.name(chart) + " \u00bb");
            this.page = addRenderableWidget(new PlainTextButton(8, 8, this.font.width(name), 10, name, button -> this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, MapMenu.TURN), this.font));
        }
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.fill(0, 0, this.width, this.height, RailMapPainter.BLACK);
        RailChart chart = this.menu.chart();
        prepare(chart);
        if (chart.wide() == 0) {
            return;
        }
        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(this.width / 2F - this.middleX * this.cell, this.height / 2F - this.middleZ * this.cell, 0);
        pose.pushPose();
        pose.scale(1, -1, 1);
        RailMapPainter painter = new RailMapPainter(graphics.bufferSource().getBuffer(RenderType.gui()), pose.last().pose(), this.cell, Mth.clamp(0.6F * this.cell, THIN, THICK), 0.1F);
        painter.draw(chart, this.menu.trains());
        graphics.flush();
        pose.popPose();
        painter.names(chart, this.font, 1, -Float.MAX_VALUE, Float.MAX_VALUE, (text, x, y) -> graphics.drawString(this.font, text, Math.round(x), Math.round(-y), RailMapPainter.WHITE, false));
        pose.popPose();
        scale(graphics, chart);
    }

    /** How long so many blocks are, at the bottom left. */
    private void scale(GuiGraphics graphics, RailChart chart) {
        float block = this.cell / chart.grain();
        int blocks = LENGTHS[0];
        for (int length : LENGTHS) {
            blocks = length * block <= BAR ? length : blocks;
        }
        int y = this.height - 10, right = 8 + Math.round(blocks * block);
        graphics.fill(8, y, right, y + 1, RailMapPainter.GREY);
        graphics.fill(8, y - 3, 9, y, RailMapPainter.GREY);
        graphics.fill(right - 1, y - 3, right, y, RailMapPainter.GREY);
        graphics.drawString(this.font, Component.translatable("gui.rttc.rail_map.blocks", blocks), right + 5, y - 6, RailMapPainter.GREY, false);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        if (this.menu.chart().wide() == 0) {
            graphics.drawCenteredString(this.font, Component.translatable("message.rttc.map_board.empty"), this.width / 2, this.height / 2, RailMapPainter.GREY);
            return;
        }
        Component hint = Component.translatable("gui.rttc.rail_map.hint");
        graphics.drawString(this.font, hint, this.width - 8 - this.font.width(hint), this.height - 16, RailMapPainter.GREY, false);
    }

    @Override
    protected void renderTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        for (RailChart.Moving train : this.menu.trains()) {
            float x = this.width / 2F + (train.x() - this.middleX) * this.cell, y = this.height / 2F + (train.z() - this.middleZ) * this.cell;
            if (!train.to().isEmpty() && Math.abs(mouseX - x) < 2 * THICK && Math.abs(mouseY - y) < 2 * THICK) {
                graphics.renderTooltip(this.font, Component.translatable("gui.rttc.rail_map.to", train.to()), mouseX, mouseY);
                return;
            }
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (this.cell > 0) {
            RailChart chart = this.menu.chart();
            this.middleX = Mth.clamp(this.middleX - (float) dragX / this.cell, 0, chart.wide());
            this.middleZ = Mth.clamp(this.middleZ - (float) dragY / this.cell, 0, chart.high());
        }
        return true;
    }

    /** What is under the mouse stays there. */
    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        RailChart chart = this.menu.chart();
        if (chart.wide() > 0 && this.cell > 0 && scrollY != 0) {
            float before = this.cell, fit = fit(chart);
            this.cell = Mth.clamp(scrollY > 0 ? this.cell * CLOSER : this.cell / CLOSER, Math.min(fit, LARGEST / 3), LARGEST);
            float stays = 1 / before - 1 / this.cell;
            this.middleX = Mth.clamp(this.middleX + (float) (mouseX - this.width / 2F) * stays, 0, chart.wide());
            this.middleZ = Mth.clamp(this.middleZ + (float) (mouseY - this.height / 2F) * stays, 0, chart.high());
        }
        return true;
    }
}
