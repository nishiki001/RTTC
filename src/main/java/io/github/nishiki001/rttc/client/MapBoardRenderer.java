package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.nishiki001.rttc.content.rail.MapBoardBlockEntity;
import io.github.nishiki001.rttc.content.rail.RailChart;
import io.github.nishiki001.rttc.machine.WallBoardBlock;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import org.apache.commons.lang3.text.WordUtils;
import org.joml.Matrix4f;

/** The rail map on the wall, always as large as fits. */
final class MapBoardRenderer implements BlockEntityRenderer<MapBoardBlockEntity> {
    private static final int FRAME = 0xFF33363B;
    private static final float LAYER = 0.002F, MARGIN = 0.18F, TITLE = 0.2F, BIG = 1 / 75F, SMALL = 1 / 110F;
    /** Of a cell at most, and of a line. */
    private static final float LARGEST = 1 / 12F, THIN = 0.022F, THICK = 0.04F;
    private static final int DISTANCE = 64;
    private final Font font;

    MapBoardRenderer(BlockEntityRendererProvider.Context context) {
        this.font = context.getFont();
    }

    static String name(RailChart chart) {
        ResourceLocation id = chart.dimension().location();
        return Component.translatableWithFallback(id.toLanguageKey("dimension"), WordUtils.capitalizeFully(id.getPath().replace('_', ' '))).getString();
    }

    @Override
    public void render(MapBoardBlockEntity board, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        WallBoardBlock.Size size = board.size();
        if (size == null) {
            return;
        }
        RailChart chart = board.chart();
        float wide = size.wide(), high = size.high();
        pose.pushPose();
        WallBoards.toCorner(board.getBlockState(), pose);
        VertexConsumer quads = buffers.getBuffer(RenderType.textBackground());
        Matrix4f flat = pose.last().pose();
        WallBoards.quad(quads, flat, WallBoards.EDGE, WallBoards.EDGE, wide - WallBoards.EDGE, high - WallBoards.EDGE, 0, RailMapPainter.BLACK, LightTexture.FULL_BRIGHT);
        WallBoards.frame(quads, flat, wide, high, FRAME, light);
        RailMapPainter.write(this.font, name(chart), MARGIN - 0.04F, high - WallBoards.EDGE - 0.05F, LAYER, BIG, RailMapPainter.WHITE, pose, buffers);
        if (chart.wide() == 0) {
            RailMapPainter.write(this.font, Component.translatable("message.rttc.map_board.empty").getString(), MARGIN, high - TITLE - MARGIN, LAYER, SMALL, RailMapPainter.GREY, pose, buffers);
            pose.popPose();
            return;
        }
        float cell = Math.min(LARGEST, Math.min((wide - 2 * MARGIN) / chart.wide(), (high - 2 * MARGIN - TITLE) / chart.high()));
        float left = (wide - cell * chart.wide()) / 2, top = (high - TITLE + cell * chart.high()) / 2;
        pose.translate(left, top, 0);
        RailMapPainter painter = new RailMapPainter(buffers.getBuffer(RenderType.textBackground()), pose.last().pose(), cell, Mth.clamp(0.7F * cell, THIN, THICK), LAYER);
        painter.draw(chart, board.trains());
        float edge = WallBoards.EDGE + 0.02F;
        painter.names(chart, this.font, SMALL, edge - left, wide - edge - left, (text, x, y) -> RailMapPainter.write(this.font, text, x, y, 7 * LAYER, SMALL, RailMapPainter.WHITE, pose, buffers));
        pose.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(MapBoardBlockEntity board) {
        return WallBoards.bounds(board, board.size());
    }

    @Override
    public int getViewDistance() {
        return DISTANCE;
    }
}
