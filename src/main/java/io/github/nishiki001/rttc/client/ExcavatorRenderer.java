package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.road.Excavator;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Tracks, a cab on a gantry, and what swings below that: the boom with the wheel, and the engine as its counterweight. All in blocks; the front is north. */
final class ExcavatorRenderer extends EntityRenderer<Excavator> {
    private static final ResourceLocation PAINT = RTTC.id("block/car_paint");
    private static final int WHITE = 0xFFFFFF, SEGMENTS = 16, SPOKES = 4, BUCKETS = 8;
    /** Degrees that the boom goes up when it doesn't work; and what it turns around. */
    private static final float LIFT = 12;
    private static final double PIVOT = 2.9, RIM = 2.7;
    /** From one roller in the tracks to the next. */
    private static final double ROLLERS = 0.9;

    ExcavatorRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 2.4F;
    }

    @Override
    public void render(Excavator excavator, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        int colour = excavator.colour().getTextureDiffuseColor() & WHITE;
        TextureAtlasSprite paint = Cuboids.sprite(PAINT), dark = Cuboids.vanilla("coal_block"), iron = Cuboids.vanilla("iron_block"), glass = Cuboids.vanilla("glass");
        Cuboids draw = new Cuboids(buffers, pose, light);
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(180 - yaw));
        MovingPartRenderer.wobble(excavator, partialTick, 20, pose);
        tracks(draw, pose, dark, iron, excavator.wheels(partialTick));
        draw.box(paint, colour, -1.9, 1, -2.2, 1.9, 1.5, 2.4);
        draw.box(iron, WHITE, -1.3, 1.5, -1.3, 1.3, 1.8, 1.3); // what it turns on
        cab(draw, paint, iron, glass, dark, colour);
        pose.mulPose(Axis.YP.rotationDegrees(-excavator.swing(partialTick)));
        draw.box(paint, colour, -1.3, 1.8, -0.8, 1.3, 3.9, 3); // the engine
        draw.box(dark, WHITE, -1.4, 2.1, 3, 1.4, 3.7, 4.2); // its counterweight
        draw.box(iron, WHITE, -1.35, 2.5, 0.4, 1.35, 3.3, 2.6); // the grilles
        draw.box(dark, WHITE, 0.7, 3.9, 2.2, 1, 5.2, 2.5); // the exhaust
        pose.translate(0, PIVOT, 0);
        pose.mulPose(Axis.XP.rotationDegrees(LIFT * (1 - excavator.tool(partialTick))));
        boom(draw, paint, iron, dark, colour);
        pose.translate(0, Excavator.HUB - PIVOT, -Excavator.BOOM);
        pose.mulPose(Axis.XP.rotation(-excavator.spin(partialTick)));
        wheel(draw, pose, paint, iron, dark, colour);
        pose.popPose();
        super.render(excavator, yaw, partialTick, pose, buffers, light);
    }

    private static void tracks(Cuboids draw, PoseStack pose, TextureAtlasSprite dark, TextureAtlasSprite iron, float wheels) {
        for (int side = -1; side <= 1; side += 2) {
            double in = side * 1.2, out = side * 2.4, left = Math.min(in, out), right = Math.max(in, out);
            draw.box(dark, WHITE, left, 0, -2.2, right, 0.2, 2.2);
            draw.box(dark, WHITE, left, 0.95, -2.2, right, 1.15, 2.2);
            draw.box(dark, WHITE, left, 0.15, -2.4, right, 1, -2.2);
            draw.box(dark, WHITE, left, 0.15, 2.2, right, 1, 2.4);
            for (int i = -2; i <= 2; i++) {
                pose.pushPose();
                pose.translate(0, 0.575, i * ROLLERS);
                pose.mulPose(Axis.XP.rotation(-wheels));
                draw.box(iron, WHITE, left + 0.05, -0.27, -0.27, right - 0.05, 0.27, 0.27);
                pose.popPose();
            }
        }
    }

    /** High up, over the boom. */
    private static void cab(Cuboids draw, TextureAtlasSprite paint, TextureAtlasSprite iron, TextureAtlasSprite glass, TextureAtlasSprite dark, int colour) {
        for (int side = -1; side <= 1; side += 2) {
            double x = side * 1.75;
            draw.box(iron, WHITE, x - 0.12, 1.5, -1.62, x + 0.12, 4.4, -1.38);
            draw.box(iron, WHITE, x - 0.12, 1.5, 1.38, x + 0.12, 4.4, 1.62);
            draw.box(paint, colour, side * 0.95 - 0.06, 4.6, -1.3, side * 0.95 + 0.06, 5.2, 0.6);
            draw.box(glass, WHITE, side * 0.95 - 0.03, 5.2, -1.3, side * 0.95 + 0.03, 6.2, 0.6);
            draw.box(iron, WHITE, x - 0.04, 4.6, -1.7, x + 0.04, 5.3, -1.6); // the railing
            draw.box(iron, WHITE, x - 0.04, 4.6, 1.6, x + 0.04, 5.3, 1.7);
            draw.box(iron, WHITE, x - 0.04, 5.25, -1.7, x + 0.04, 5.33, 1.7);
        }
        draw.box(iron, WHITE, -1.9, 4.4, -1.75, 1.9, 4.6, 1.75);
        draw.box(paint, colour, -0.95, 4.6, -1.36, 0.95, 4.95, -1.24);
        draw.box(iron, WHITE, -0.99, 4.95, -1.34, -0.91, 6.2, -1.26); // no glass in front: the driver has to see
        draw.box(iron, WHITE, 0.91, 4.95, -1.34, 0.99, 6.2, -1.26);
        draw.box(paint, colour, -1.1, 6.2, -1.5, 1.1, 6.35, 0.75);
        draw.box(dark, WHITE, -0.3, 4.6, 0.05, 0.3, 4.95, 0.6); // the seat
    }

    /** Around its pivot. */
    private static void boom(Cuboids draw, TextureAtlasSprite paint, TextureAtlasSprite iron, TextureAtlasSprite dark, int colour) {
        double hub = Excavator.HUB - PIVOT, end = -Excavator.BOOM;
        draw.box(paint, colour, -0.45, -0.1, -4.9, 0.45, 0.8, -0.6);
        draw.box(dark, WHITE, -0.3, 0.8, -4.9, 0.3, 0.9, -0.6); // the belt
        draw.box(paint, colour, -1.3, -0.1, -5.4, 1.3, 0.8, -4.9);
        for (int side = -1; side <= 1; side += 2) {
            double x = side * 1.15;
            draw.box(paint, colour, x - 0.15, hub - 0.3, end - 0.4, x + 0.15, hub + 0.3, -5.4);
            draw.box(iron, WHITE, x - 0.22, hub - 0.18, end - 0.18, x + 0.22, hub + 0.18, end + 0.18);
        }
    }

    /** Around its hub. */
    private static void wheel(Cuboids draw, PoseStack pose, TextureAtlasSprite paint, TextureAtlasSprite iron, TextureAtlasSprite dark, int colour) {
        draw.box(iron, WHITE, -0.95, -0.4, -0.4, 0.95, 0.4, 0.4);
        double half = RIM * Math.tan(Math.PI / SEGMENTS);
        for (int i = 0; i < SEGMENTS; i++) {
            pose.pushPose();
            pose.mulPose(Axis.XP.rotation(i * Mth.TWO_PI / SEGMENTS));
            draw.box(iron, WHITE, -0.7, RIM - 0.3, -half, 0.7, RIM, half);
            if (i % (SEGMENTS / BUCKETS) == 0) {
                draw.box(paint, colour, -0.85, RIM, -0.45, 0.85, RIM + 0.6, 0.35);
                draw.box(dark, WHITE, -0.75, RIM + 0.55, -0.35, 0.75, RIM + 0.62, 0.25); // open on the outside
                draw.box(iron, WHITE, -0.85, RIM + 0.55, -0.6, 0.85, RIM + 0.8, -0.4); // its teeth
            }
            if (i < SPOKES * 2 && i % 2 == 0) {
                draw.box(paint, colour, -0.15, 0.3 - RIM, -0.15, 0.15, RIM - 0.3, 0.15);
            }
            pose.popPose();
        }
    }

    @Override
    public ResourceLocation getTextureLocation(Excavator excavator) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
