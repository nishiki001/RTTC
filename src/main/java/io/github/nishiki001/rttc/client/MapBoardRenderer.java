package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.content.rail.MapBoardBlock;
import io.github.nishiki001.rttc.content.rail.MapBoardBlockEntity;
import io.github.nishiki001.rttc.machine.HangingBlock;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.phys.AABB;
import org.apache.commons.lang3.text.WordUtils;
import org.joml.Matrix4f;

/** The lines in dark green, stations with their names, portals in purple, and a dot in the colour of its locomotive for every train. North is up. */
final class MapBoardRenderer implements BlockEntityRenderer<MapBoardBlockEntity> {
    private static final int LINE = 0xFF2F8A2B, BRIGHT = 0xFF63F35B, DIM = 0xFF4FA84A, PORTAL = 0xFFB04CFF, TRAIN = 0xFFE8FFE0, FRAME = 0xFF6E7A88;
    /** From the middle of the block to just in front of the board, and from one layer to the next. */
    private static final float GLASS = -0.374F, LAYER = 0.002F;
    private static final float EDGE = 0.06F, MARGIN = 0.16F, TITLE = 0.2F, BIG = 1 / 75F, SMALL = 1 / 110F;
    /** Half a side of what is on the map, and the largest that a cell gets. */
    private static final float STATION = 0.035F, DOT = 0.045F, INNER = 0.03F, LARGEST = 1 / 12F;
    private static final int DISTANCE = 64;
    private final Font font;

    /** Where a name is already. */
    private record Taken(float left, float bottom, float right, float top) {
        boolean hits(Taken other) {
            return this.left < other.right && other.left < this.right && this.bottom < other.top && other.bottom < this.top;
        }
    }

    MapBoardRenderer(BlockEntityRendererProvider.Context context) {
        this.font = context.getFont();
    }

    @Override
    public void render(MapBoardBlockEntity board, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        MapBoardBlock.Size size = board.size();
        if (size == null) {
            return;
        }
        MapBoardBlockEntity.Chart chart = board.chart();
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(-board.getBlockState().getValue(HangingBlock.FACING).toYRot()));
        pose.translate(-0.5, -0.5, GLASS); // the corner at the bottom left
        float wide = size.wide(), high = size.high();
        VertexConsumer quads = buffers.getBuffer(RenderType.textBackground());
        Matrix4f flat = pose.last().pose();
        quad(quads, flat, 0, 0, wide, EDGE, 0, FRAME);
        quad(quads, flat, 0, high - EDGE, wide, high, 0, FRAME);
        quad(quads, flat, 0, EDGE, EDGE, high - EDGE, 0, FRAME);
        quad(quads, flat, wide - EDGE, EDGE, wide, high - EDGE, 0, FRAME);
        ResourceLocation id = chart.dimension().location();
        String name = Component.translatableWithFallback(id.toLanguageKey("dimension"), WordUtils.capitalizeFully(id.getPath().replace('_', ' '))).getString();
        write(name, MARGIN, high - EDGE - 0.05F, BIG, DIM, pose, buffers);
        if (chart.wide() == 0) {
            write(Component.translatable("message.rttc.map_board.empty").getString(), MARGIN, high - TITLE - MARGIN, SMALL, BRIGHT, pose, buffers);
            pose.popPose();
            return;
        }
        float cell = Math.min(LARGEST, Math.min((wide - 2 * MARGIN) / chart.wide(), (high - 2 * MARGIN - TITLE) / chart.high()));
        float left = (wide - cell * chart.wide()) / 2, top = (high - TITLE + cell * chart.high()) / 2;
        quads = buffers.getBuffer(RenderType.textBackground()); // writing has taken the buffer
        for (MapBoardBlockEntity.Line line : chart.lines()) {
            quad(quads, flat, left + line.x() * cell, top - (line.z() + 1) * cell, left + (line.x() + line.length()) * cell, top - line.z() * cell, LAYER, LINE);
        }
        for (MapBoardBlockEntity.Dot portal : chart.portals()) {
            square(quads, flat, left + portal.x() * cell, top - portal.z() * cell, STATION, 2 * LAYER, PORTAL);
        }
        for (MapBoardBlockEntity.Station station : chart.stations()) {
            square(quads, flat, left + station.x() * cell, top - station.z() * cell, STATION, 3 * LAYER, BRIGHT);
        }
        for (MapBoardBlockEntity.Dot train : board.trains()) {
            float x = left + train.x() * cell, y = top - train.z() * cell;
            square(quads, flat, x, y, DOT, 4 * LAYER, TRAIN);
            if (train.color() > 0) {
                square(quads, flat, x, y, INNER, 5 * LAYER, FastColor.ARGB32.opaque(DyeColor.byId(train.color() - 1).getTextureDiffuseColor()));
            }
        }
        names(chart, left, top, cell, wide, pose, buffers);
        pose.popPose();
    }

    /** Beside their stations, on the side where there is room. One that would cover another is left out. */
    private void names(MapBoardBlockEntity.Chart chart, float left, float top, float cell, float wide, PoseStack pose, MultiBufferSource buffers) {
        List<Taken> taken = new ArrayList<>();
        float tall = this.font.lineHeight * SMALL;
        for (MapBoardBlockEntity.Station station : chart.stations()) {
            float x = left + station.x() * cell, y = top - station.z() * cell + STATION + tall;
            float length = this.font.width(station.name()) * SMALL;
            float from = Math.max(EDGE + 0.02F, Math.min(wide - EDGE - 0.02F - length, x - length / 2));
            Taken place = new Taken(from, y - tall, from + length, y);
            if (taken.stream().noneMatch(place::hits)) {
                taken.add(place);
                pose.pushPose();
                pose.translate(0, 0, 3 * LAYER);
                write(station.name(), from, y, SMALL, BRIGHT, pose, buffers);
                pose.popPose();
            }
        }
    }

    private void write(String text, float left, float top, float size, int colour, PoseStack pose, MultiBufferSource buffers) {
        pose.pushPose();
        pose.translate(left, top, 0);
        pose.scale(size, -size, size);
        this.font.drawInBatch(text, 0, 0, colour, false, pose.last().pose(), buffers, Font.DisplayMode.POLYGON_OFFSET, 0, LightTexture.FULL_BRIGHT);
        pose.popPose();
    }

    private static void square(VertexConsumer quads, Matrix4f pose, float x, float y, float half, float layer, int colour) {
        quad(quads, pose, x - half, y - half, x + half, y + half, layer, colour);
    }

    private static void quad(VertexConsumer quads, Matrix4f pose, float left, float bottom, float right, float top, float layer, int colour) {
        quads.addVertex(pose, left, bottom, layer).setColor(colour).setLight(LightTexture.FULL_BRIGHT);
        quads.addVertex(pose, right, bottom, layer).setColor(colour).setLight(LightTexture.FULL_BRIGHT);
        quads.addVertex(pose, right, top, layer).setColor(colour).setLight(LightTexture.FULL_BRIGHT);
        quads.addVertex(pose, left, top, layer).setColor(colour).setLight(LightTexture.FULL_BRIGHT);
    }

    @Override
    public AABB getRenderBoundingBox(MapBoardBlockEntity board) {
        AABB one = new AABB(board.getBlockPos());
        MapBoardBlock.Size size = board.size();
        return size == null ? one : one.minmax(new AABB(board.getBlockPos().relative(MapBoardBlock.right(board.getBlockState()), size.wide() - 1).above(size.high() - 1)));
    }

    @Override
    public int getViewDistance() {
        return DISTANCE;
    }
}
