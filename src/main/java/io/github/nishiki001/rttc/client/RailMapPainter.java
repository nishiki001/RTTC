package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.nishiki001.rttc.content.rail.RailChart;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import org.joml.Matrix4f;

/** A {@link RailChart} like the map of an underground, on the wall and on the screen. Up is north, and the corner in the northwest is at 0, 0. */
final class RailMapPainter {
    static final int BLACK = 0xFF0B0B0E, WHITE = 0xFFF4F4F0, GREY = 0xFF9A9CA4;
    private static final int PORTAL = 0xFFB65CFF;
    /** The colours of the lines, by dye, as far from each other as 16 can be on black. */
    private static final int[] LINES = {0xFFF0F0F0, 0xFFF58220, 0xFFE0409A, 0xFF3FB4E8, 0xFFFFD326, 0xFF7AC143, 0xFFF7A6C1, 0xFF7E8288, 0xFFB9BCC0, 0xFF00A6A0, 0xFF9B5BD0, 0xFF2F6BE0, 0xFFA8693A, 0xFF1F8F4A, 0xFFE4322B, 0xFF5A5C66};
    private static final int MOST_LINES = 4;
    private static final float ROUND = 0.62F;

    private final VertexConsumer quads;
    private final Matrix4f pose;
    /** The side of a cell, the thickness of a line, and from one layer to the next. */
    private final float cell, thick, layer;

    RailMapPainter(VertexConsumer quads, Matrix4f pose, float cell, float thick, float layer) {
        this.quads = quads;
        this.pose = pose;
        this.cell = cell;
        this.thick = thick;
        this.layer = layer;
    }

    static int line(int dye) {
        return LINES[dye & 15];
    }

    void draw(RailChart chart, List<RailChart.Moving> trains) {
        for (RailChart.Segment line : chart.lines()) {
            line(line);
        }
        for (RailChart.Dot portal : chart.portals()) {
            float x = portal.x() * this.cell, y = -portal.z() * this.cell, half = 1.5F * this.thick;
            quad(x, y - half, x + half, y, x, y + half, x - half, y, 2 * this.layer, PORTAL);
        }
        for (RailChart.Station station : chart.stations()) {
            dot(station.x(), station.z(), 1.35F * this.thick, 3 * this.layer, WHITE);
            dot(station.x(), station.z(), 0.75F * this.thick, 4 * this.layer, BLACK);
        }
        for (RailChart.Moving train : trains) {
            dot(train.x(), train.z(), 1.75F * this.thick, 5 * this.layer, WHITE);
            dot(train.x(), train.z(), 1.2F * this.thick, 6 * this.layer, line(train.dye()));
        }
    }

    /** Several lines on the same tracks are side by side. */
    private void line(RailChart.Segment line) {
        int count = Math.min(MOST_LINES, Math.max(1, Integer.bitCount(line.lines())));
        float length = (float) Math.sqrt(line.dx() * line.dx() + line.dz() * line.dz()), wide = count == 1 ? this.thick : 1.5F * this.thick / count;
        float alongX = line.dx() / length, alongY = -line.dz() / length;
        // the way is always one from northeast over east to southwest, and this is its left
        float sideX = -alongY, sideY = alongX, more = 0.2F * this.thick * count; // so that a bend has no gap
        float x = (line.x() + 0.5F) * this.cell - alongX * more, y = -(line.z() + 0.5F) * this.cell - alongY * more;
        float reach = line.length() * length * this.cell + 2 * more, side = -wide * count / 2;
        int lines = line.lines();
        for (int i = 0; i < count; i++) {
            int colour = lines == 0 ? GREY : line(Integer.numberOfTrailingZeros(lines));
            lines &= lines - 1;
            float left = side + i * wide, right = left + wide;
            quad(x + sideX * left, y + sideY * left, x + alongX * reach + sideX * left, y + alongY * reach + sideY * left,
                    x + alongX * reach + sideX * right, y + alongY * reach + sideY * right, x + sideX * right, y + sideY * right, this.layer, colour);
        }
    }

    /** As round as two boxes can be. */
    private void dot(float x, float z, float half, float layer, int colour) {
        float middleX = x * this.cell, middleY = -z * this.cell, less = ROUND * half;
        box(middleX, middleY, half, less, layer, colour);
        box(middleX, middleY, less, half, layer, colour);
        float most = 0.82F * half;
        box(middleX, middleY, most, most, layer, colour);
    }

    private void box(float x, float y, float wide, float high, float layer, int colour) {
        quad(x - wide, y - high, x + wide, y - high, x + wide, y + high, x - wide, y + high, layer, colour);
    }

    /** Counterclockwise. */
    private void quad(float x1, float y1, float x2, float y2, float x3, float y3, float x4, float y4, float layer, int colour) {
        vertex(x1, y1, layer, colour);
        vertex(x2, y2, layer, colour);
        vertex(x3, y3, layer, colour);
        vertex(x4, y4, layer, colour);
    }

    private void vertex(float x, float y, float layer, int colour) {
        this.quads.addVertex(this.pose, x, y, layer).setColor(colour).setLight(LightTexture.FULL_BRIGHT);
    }

    /** Where a name is already. */
    private record Taken(float left, float bottom, float right, float top) {
        boolean hits(Taken other) {
            return this.left < other.right && other.left < this.right && this.bottom < other.top && other.bottom < this.top;
        }
    }

    interface Writer {
        /** From the top left corner. */
        void write(String text, float left, float top);
    }

    /** Above their stations, between left and right. One that would cover another is left out. size is that of one pixel of the font. */
    void names(RailChart chart, Font font, float size, float left, float right, Writer writer) {
        List<Taken> taken = new ArrayList<>();
        float tall = font.lineHeight * size;
        for (RailChart.Station station : chart.stations()) {
            float length = font.width(station.name()) * size, x = station.x() * this.cell, bottom = -station.z() * this.cell + 1.7F * this.thick;
            float from = Math.max(left, Math.min(right - length, x - length / 2));
            Taken place = new Taken(from, bottom, from + length, bottom + tall);
            if (taken.stream().noneMatch(place::hits)) {
                taken.add(place);
                writer.write(station.name(), from, bottom + tall);
            }
        }
    }

    static void write(Font font, String text, float left, float top, float layer, float size, int colour, PoseStack pose, MultiBufferSource buffers) {
        pose.pushPose();
        pose.translate(left, top, layer);
        pose.scale(size, -size, size);
        font.drawInBatch(text, 0, 0, colour, false, pose.last().pose(), buffers, Font.DisplayMode.POLYGON_OFFSET, 0, LightTexture.FULL_BRIGHT);
        pose.popPose();
    }
}
