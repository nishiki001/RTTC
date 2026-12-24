package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.nishiki001.rttc.content.gauge.DisplayBoardBlockEntity;
import io.github.nishiki001.rttc.content.gauge.Flaps;
import io.github.nishiki001.rttc.content.gauge.Reading;
import io.github.nishiki001.rttc.machine.WallBoardBlock;
import io.github.nishiki001.rttc.registry.ModSounds;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;

/** A split-flap board: white letters on black flaps, which turn over when they change. A name over a list, or over a big number with a bar of white flaps. */
final class DisplayBoardRenderer implements BlockEntityRenderer<DisplayBoardBlockEntity> {
    private static final int LETTER = 0xFFF2F2EA, FLAP = 0xFF1E1F21, FALLING = 0xFF3A3C40, GAP = 0xFF060607, BACK = 0xFF111214, FRAME = 0xFF33363B;
    private static final char FULL = '\u2588';
    private static final float SPACE = 0.005F, LAYER = 0.002F, SPLIT = 0.004F;
    /** How many big letters there can be: a number that gets one more digit doesn't move the others. */
    private static final int[] BIG = {5, 7, 10, 14, 20, 29, 44, 60, 118};
    private static final int LIGHT = 12, DISTANCE = 64, NOISY = 4;
    private final Font font;

    DisplayBoardRenderer(BlockEntityRendererProvider.Context context) {
        this.font = context.getFont();
    }

    @Override
    public void render(DisplayBoardBlockEntity board, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        WallBoardBlock.Size size = board.size();
        if (size == null) {
            return;
        }
        long time = board.getLevel().getGameTime();
        int columns = DisplayBoardBlockEntity.columns(size);
        float wide = DisplayBoardBlockEntity.WIDE * DisplayBoardBlockEntity.scale(size), high = DisplayBoardBlockEntity.HIGH * DisplayBoardBlockEntity.scale(size);
        if (board.takeNews() && board.flaps.show(lines(board, columns), time) >= NOISY) {
            board.getLevel().playLocalSound(board.getBlockPos(), ModSounds.FLAPS.get(), SoundSource.BLOCKS, 0.35F, 0.95F + 0.1F * board.getLevel().random.nextFloat(), false);
        }
        int bright = LightTexture.pack(Math.max(LIGHT, LightTexture.block(light)), LightTexture.sky(light));
        pose.pushPose();
        WallBoards.toCorner(board.getBlockState(), pose);
        VertexConsumer quads = buffers.getBuffer(RenderType.textBackground());
        WallBoards.frame(quads, pose.last().pose(), size.wide(), size.high(), FRAME, light);
        WallBoards.quad(quads, pose.last().pose(), WallBoards.EDGE, WallBoards.EDGE, size.wide() - WallBoards.EDGE, size.high() - WallBoards.EDGE, 0, BACK, light);
        float left = (size.wide() - columns * wide) / 2, top = size.high() - WallBoards.EDGE, now = time + partialTick;
        List<Flaps.Row> rows = board.flaps.rows();
        if (!board.list().isEmpty()) {
            for (int i = 0; i < rows.size(); i++) {
                row(rows.get(i), left, top - i * high, wide, high, now, pose, buffers, bright);
            }
        } else {
            row(rows.get(0), left, top, wide, high, now, pose, buffers, bright);
            Flaps.Row big = rows.get(1);
            float room = size.high() - 2 * WallBoards.EDGE - 2 * high;
            float bigWide = Math.min(columns * wide / big.length(), room * 0.9F / 1.75F), bigHigh = 1.75F * bigWide;
            row(big, (size.wide() - bigWide * big.length()) / 2, (size.high() + bigHigh) / 2, bigWide, bigHigh, now, pose, buffers, bright);
            row(rows.get(2), left, WallBoards.EDGE + high, wide, high, now, pose, buffers, bright);
        }
        pose.popPose();
    }

    private static List<String> lines(DisplayBoardBlockEntity board, int columns) {
        boolean measures = board.percent() != DisplayBoardBlockEntity.NOTHING;
        String name = board.block().getName().getString();
        List<String> lines = new ArrayList<>();
        if (!board.list().isEmpty()) {
            lines.add(centred(board.big().equals("--") ? name : board.big(), columns));
            for (int i = 1; i < DisplayBoardBlockEntity.rows(board.size()); i++) {
                Reading.Line line = i <= board.list().size() ? board.list().get(i - 1) : new Reading.Line("", "");
                String right = cut(line.right(), columns / 2);
                String both = cut(line.left(), columns - right.length() - 1);
                lines.add(both + " ".repeat(columns - both.length() - right.length()) + right);
            }
            return lines;
        }
        lines.add(centred(measures ? name : "", columns));
        int letters = BIG[BIG.length - 1];
        for (int i = BIG.length - 1; i >= 0 && BIG[i] >= board.big().length(); i--) {
            letters = BIG[i];
        }
        lines.add(centred(board.big(), letters));
        int full = measures ? Mth.ceil(columns * Mth.clamp(board.percent(), 0, 100) / 100F) : 0;
        lines.add(String.valueOf(FULL).repeat(full) + " ".repeat(columns - full));
        return lines;
    }

    private static String cut(String text, int most) {
        String capitals = text.toUpperCase(Locale.ROOT);
        return capitals.length() > most ? capitals.substring(0, Math.max(0, most)) : capitals;
    }

    private static String centred(String text, int length) {
        String cut = cut(text, length);
        int before = (length - cut.length()) / 2;
        return " ".repeat(before) + cut + " ".repeat(length - before - cut.length());
    }

    private void row(Flaps.Row row, float left, float top, float wide, float high, float now, PoseStack pose, MultiBufferSource buffers, int light) {
        VertexConsumer quads = buffers.getBuffer(RenderType.textBackground());
        Matrix4f flat = pose.last().pose();
        float middle = top - high / 2;
        for (int i = 0; i < row.length(); i++) {
            float from = left + i * wide + SPACE, to = left + (i + 1) * wide - SPACE, turned = row.turned(i, now);
            boolean white = turned < 0 && row.letter(i, -1) == FULL;
            WallBoards.quad(quads, flat, from, top - high + SPACE, to, top - SPACE, LAYER, white ? LETTER : FLAP, light);
            if (turned >= 0) { // the upper half comes down, then it is the lower one
                float part = turned - (int) turned, reach = (high / 2 - SPACE) * Math.abs(1 - 2 * part);
                WallBoards.quad(quads, flat, from, part < 0.5F ? middle : middle - reach, to, part < 0.5F ? middle + reach : middle, 2 * LAYER, FALLING, light);
            }
        }
        float letter = high / 11;
        for (int i = 0; i < row.length(); i++) {
            float turned = row.turned(i, now), part = turned - (int) turned;
            char shown = turned < 0 ? row.letter(i, -1) : row.letter(i, (int) turned + (part < 0.5F ? 0 : 1));
            if (shown != ' ' && shown != FULL) {
                String text = String.valueOf(shown);
                int width = this.font.width(text);
                float size = Math.min(letter, 0.9F * wide / width), tall = turned < 0 ? 1 : Math.max(0.05F, Math.abs(1 - 2 * part));
                pose.pushPose();
                pose.translate(left + (i + 0.5F) * wide, middle, 3 * LAYER);
                pose.scale(size, -letter * tall, size);
                this.font.drawInBatch(text, -(width - 1) / 2F, -3.5F, LETTER, false, pose.last().pose(), buffers, Font.DisplayMode.NORMAL, 0, light);
                pose.popPose();
            }
        }
        float split = Math.max(SPLIT, high / 40) / 2;
        WallBoards.quad(buffers.getBuffer(RenderType.textBackground()), flat, left + SPACE, middle - split, left + row.length() * wide - SPACE, middle + split, 4 * LAYER, GAP, light);
    }

    @Override
    public AABB getRenderBoundingBox(DisplayBoardBlockEntity board) {
        return WallBoards.bounds(board, board.size());
    }

    @Override
    public int getViewDistance() {
        return DISTANCE;
    }
}
