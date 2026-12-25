package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.content.saucer.RadioTelescopeBlock;
import io.github.nishiki001.rttc.content.saucer.RadioTelescopeBlockEntity;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

/** The dish on top of its tower. It turns around once while it sends a record. */
final class RadioTelescopeRenderer extends MovingPartRenderer<RadioTelescopeBlockEntity> {
    private static final int WHITE = 0xFFFFFF, GREY = 0xB8BCC4, SEGMENTS = 16;
    /** The rings of the dish: how far out each begins, and how high it is there: a parabola. */
    private static final double[] RINGS = {0, 2, 4, 6, 8};
    private static final double DEPTH = 0.05, SHEET = 0.12, FOCUS = 5.2, PIVOT = 1.6;
    private static final float TILT = 42;

    RadioTelescopeRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(RadioTelescopeBlockEntity telescope, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        toFront(facing(telescope.getBlockState()), pose);
        pose.translate(0, RadioTelescopeBlock.TOP - 0.5, RadioTelescopeBlock.TO_MIDDLE);
        pose.mulPose(Axis.YP.rotationDegrees(360 * telescope.progress(partialTick)));
        int bright = LevelRenderer.getLightColor(telescope.getLevel(), telescope.getBlockPos().above(RadioTelescopeBlock.TOP + 1));
        Cuboids draw = new Cuboids(buffers, pose, bright);
        TextureAtlasSprite iron = Cuboids.vanilla("iron_block"), dark = Cuboids.vanilla("coal_block");
        draw.box(iron, GREY, -1.2, 0, -1.2, 1.2, 0.4, 1.2);
        for (int side = -1; side <= 1; side += 2) {
            draw.box(iron, GREY, side * 1.05 - 0.2, 0.4, -0.5, side * 1.05 + 0.2, PIVOT + 0.4, 0.5);
        }
        draw.box(dark, WHITE, -1.4, PIVOT - 0.2, -0.2, 1.4, PIVOT + 0.2, 0.2);
        pose.translate(0, PIVOT, 0);
        pose.mulPose(Axis.XP.rotationDegrees(-TILT));
        draw.box(iron, GREY, -0.8, -0.6, -0.8, 0.8, 0.9, 0.8);
        pose.translate(0, 0.9, 0);
        for (int i = 0; i < SEGMENTS; i++) {
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(i * 360F / SEGMENTS));
            for (int ring = 1; ring < RINGS.length; ring++) {
                double from = RINGS[ring - 1], to = RINGS[ring], y = height(from), rise = height(to) - y, half = to * Math.tan(Math.PI / SEGMENTS);
                pose.pushPose();
                pose.translate(0, y + (i % 2) * 0.015, from);
                pose.mulPose(Axis.XP.rotation((float) -Math.atan2(rise, to - from)));
                draw.box(iron, WHITE, -half, 0, 0, half, SHEET, Math.hypot(rise, to - from));
                pose.popPose();
            }
            if (i % 4 == 2) { // four legs to what listens in the middle
                double out = RINGS[3], up = FOCUS - height(out);
                pose.translate(0, height(out), out);
                pose.mulPose(Axis.XP.rotation((float) -Math.atan2(out, up)));
                draw.box(dark, WHITE, -0.08, 0, -0.08, 0.08, Math.hypot(out, up), 0.08);
            }
            pose.popPose();
        }
        draw.box(Cuboids.vanilla("red_wool"), WHITE, -0.45, FOCUS - 0.5, -0.45, 0.45, FOCUS + 0.4, 0.45);
        draw.box(iron, WHITE, -0.15, FOCUS + 0.4, -0.15, 0.15, FOCUS + 1, 0.15);
        pose.popPose();
    }

    private static double height(double out) {
        return DEPTH * Mth.square(out);
    }

    @Override
    public boolean shouldRenderOffScreen(RadioTelescopeBlockEntity telescope) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 256;
    }

    @Override
    public AABB getRenderBoundingBox(RadioTelescopeBlockEntity telescope) {
        BlockPos pos = telescope.getBlockPos();
        return new AABB(pos).inflate(11, 0, 11).expandTowards(0, 20, 0);
    }
}
