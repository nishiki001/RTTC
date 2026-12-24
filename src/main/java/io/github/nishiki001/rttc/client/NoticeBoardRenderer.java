package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.nishiki001.rttc.content.notice.NoticeBoardBlockEntity;
import io.github.nishiki001.rttc.machine.WallBoardBlock;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FastColor;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.phys.AABB;

/** Chalk on a dark board, with the letters as large as they fit. */
final class NoticeBoardRenderer implements BlockEntityRenderer<NoticeBoardBlockEntity> {
    private static final int FRAME = 0xFF7A5630, GREY = 0xFF6A6A6A;
    private static final float MARGIN = 0.14F, LARGEST = 1 / 14F, SMALLEST = 1 / 130F, SMALLER = 0.92F;
    private static final int DISTANCE = 64;
    private final Font font;

    NoticeBoardRenderer(BlockEntityRendererProvider.Context context) {
        this.font = context.getFont();
    }

    @Override
    public void render(NoticeBoardBlockEntity board, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        WallBoardBlock.Size size = board.size();
        if (size == null) {
            return;
        }
        if (board.layout == null) {
            board.layout = lay(board.text(), size.wide() - 2 * MARGIN, size.high() - 2 * MARGIN);
        }
        NoticeBoardBlockEntity.Layout layout = board.layout;
        int colour = board.colour() == DyeColor.BLACK ? GREY : FastColor.ARGB32.opaque(board.colour().getTextureDiffuseColor());
        pose.pushPose();
        WallBoards.toCorner(board.getBlockState(), pose);
        WallBoards.frame(buffers.getBuffer(RenderType.textBackground()), pose.last().pose(), size.wide(), size.high(), FRAME, light);
        pose.translate((size.wide() - layout.wide()) / 2, (size.high() + (layout.lines().size() * this.font.lineHeight - 1) * layout.scale()) / 2, 0);
        pose.scale(layout.scale(), -layout.scale(), layout.scale());
        for (int i = 0; i < layout.lines().size(); i++) {
            this.font.drawInBatch(layout.lines().get(i), 0, i * this.font.lineHeight, colour, false, pose.last().pose(), buffers, Font.DisplayMode.POLYGON_OFFSET, 0, light);
        }
        pose.popPose();
    }

    /** Tries smaller and smaller letters until everything fits and no word is torn. */
    private NoticeBoardBlockEntity.Layout lay(Component text, float wide, float high) {
        int longest = 1;
        for (String word : text.getString().split("\\s+")) {
            longest = Math.max(longest, this.font.width(word));
        }
        float scale = Math.clamp(wide / longest, SMALLEST, LARGEST);
        List<FormattedCharSequence> lines = this.font.split(text, (int) (wide / scale));
        while (lines.size() * this.font.lineHeight * scale > high && scale > SMALLEST) {
            scale = Math.max(SMALLEST, scale * SMALLER);
            lines = this.font.split(text, (int) (wide / scale));
        }
        lines = lines.subList(0, Math.min(lines.size(), Math.max(1, (int) (high / scale / this.font.lineHeight))));
        return new NoticeBoardBlockEntity.Layout(scale, lines.stream().mapToInt(this.font::width).max().orElse(0) * scale, lines);
    }

    @Override
    public AABB getRenderBoundingBox(NoticeBoardBlockEntity board) {
        return WallBoards.bounds(board, board.size());
    }

    @Override
    public int getViewDistance() {
        return DISTANCE;
    }
}
