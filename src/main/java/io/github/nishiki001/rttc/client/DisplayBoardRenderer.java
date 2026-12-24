package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.content.gauge.DisplayBoardBlockEntity;
import io.github.nishiki001.rttc.content.gauge.Reading;
import io.github.nishiki001.rttc.machine.HangingBlock;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import org.joml.Matrix4f;

/** A name, and a big number with a bar or a list, in glowing green. */
final class DisplayBoardRenderer implements BlockEntityRenderer<DisplayBoardBlockEntity> {
    private static final int BRIGHT = 0xFF63F35B, DARK = 0xFF1D4A1B, DIM = 0xFF4FA84A;
    /** From the middle of the block to just in front of the glass. */
    private static final float GLASS = -0.374F;
    private static final float WIDE = 0.8F, NUMBER = 1 / 32F, NAME = 1 / 90F, BAR = 0.05F;
    /** Of the list: the top of the name, from one line to the next, and the size of the letters. */
    private static final float TITLE = 0.36F, LINE = 0.13F, LISTED = 1 / 100F;
    private final Font font;

    DisplayBoardRenderer(BlockEntityRendererProvider.Context context) {
        this.font = context.getFont();
    }

    @Override
    public void render(DisplayBoardBlockEntity board, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        int percent = board.percent();
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(-board.getBlockState().getValue(HangingBlock.FACING).toYRot()));
        pose.translate(0, 0, GLASS);
        if (!board.list().isEmpty()) {
            write(board.big().equals("--") ? board.block().getName().getString() : board.big(), TITLE, NAME, DIM, pose, buffers);
            for (int i = 0; i < board.list().size(); i++) {
                Reading.Line line = board.list().get(i);
                float top = TITLE - (i + 1) * LINE, right = Math.min(this.font.width(line.right()) * LISTED, WIDE / 2);
                write(line.left(), -WIDE / 2, WIDE - right - LINE / 3, top, LISTED, BRIGHT, pose, buffers);
                write(line.right(), WIDE / 2 - right, right, top, LISTED, BRIGHT, pose, buffers);
            }
            pose.popPose();
            return;
        }
        write(board.big(), 0.13F, NUMBER, BRIGHT, pose, buffers);
        if (percent != DisplayBoardBlockEntity.NOTHING) {
            write(board.block().getName().getString(), 0.34F, NAME, DIM, pose, buffers);
            VertexConsumer quads = buffers.getBuffer(RenderType.textBackground());
            float left = -WIDE / 2, end = left + WIDE * percent / 100;
            bar(quads, pose.last().pose(), left, end, BRIGHT);
            bar(quads, pose.last().pose(), end, WIDE / 2, DARK);
        }
        pose.popPose();
    }

    /** In the middle, and smaller if it is too wide. */
    private void write(String text, float top, float size, int colour, PoseStack pose, MultiBufferSource buffers) {
        float wide = Math.min(WIDE, this.font.width(text) * size);
        write(text, -wide / 2, wide, top, size, colour, pose, buffers);
    }

    /** From left on, and smaller if it is wider than most. */
    private void write(String text, float left, float most, float top, float size, int colour, PoseStack pose, MultiBufferSource buffers) {
        float scale = Math.min(size, most / Math.max(1, this.font.width(text)));
        pose.pushPose();
        pose.translate(left, top, 0);
        pose.scale(scale, -scale, scale);
        this.font.drawInBatch(text, 0, 0, colour, false, pose.last().pose(), buffers, Font.DisplayMode.POLYGON_OFFSET, 0, LightTexture.FULL_BRIGHT);
        pose.popPose();
    }

    private static void bar(VertexConsumer quads, Matrix4f pose, float left, float right, int colour) {
        if (right > left) {
            float bottom = -0.3F;
            quads.addVertex(pose, left, bottom, 0).setColor(colour).setLight(LightTexture.FULL_BRIGHT);
            quads.addVertex(pose, right, bottom, 0).setColor(colour).setLight(LightTexture.FULL_BRIGHT);
            quads.addVertex(pose, right, bottom + BAR, 0).setColor(colour).setLight(LightTexture.FULL_BRIGHT);
            quads.addVertex(pose, left, bottom + BAR, 0).setColor(colour).setLight(LightTexture.FULL_BRIGHT);
        }
    }
}
