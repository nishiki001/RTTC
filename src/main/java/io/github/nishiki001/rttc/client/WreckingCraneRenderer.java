package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.road.WreckingCrane;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** All in blocks; the front is north. Tracks, a cab on the left, a boom of beams, and the ball on its rope. */
final class WreckingCraneRenderer extends EntityRenderer<WreckingCrane> {
    private static final ResourceLocation PAINT = RTTC.id("block/car_paint");
    private static final int WHITE = 0xFFFFFF, STEEL = 0x70747C, LINKS = 9;
    /** Halves of the boxes that the ball is made of; each also lies in the two other ways. */
    private static final double[][] BALL = {{1, 0.4, 0.4}, {0.86, 0.72, 0.32}, {0.86, 0.32, 0.72}, {0.72, 0.72, 0.62}};
    /** Where the boom begins. */
    private static final double FOOT_UP = 1.3, FOOT_AHEAD = 0.9, WIDE = 0.4, TRACK = 3.2;

    WreckingCraneRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 1.8F;
    }

    @Override
    public void render(WreckingCrane crane, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        int colour = crane.colour().getTextureDiffuseColor() & WHITE;
        TextureAtlasSprite paint = Cuboids.sprite(PAINT), dark = Cuboids.vanilla("coal_block"), iron = Cuboids.vanilla("iron_block");
        Cuboids draw = new Cuboids(buffers, pose, light);
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(180 - yaw));
        MovingPartRenderer.wobble(crane, partialTick, 10, pose);
        double rolled = Mth.positiveModulo(crane.wheels(partialTick) * 0.3, TRACK / LINKS);
        for (int side = -1; side <= 1; side += 2) {
            double x = side * 0.95;
            draw.box(dark, WHITE, x - 0.28, 0.06, -1.6, x + 0.28, 0.74, 1.6);
            draw.box(iron, 0x909090, x - 0.3, 0.25, -1.3, x + 0.3, 0.55, 1.3);
            for (int i = 0; i < LINKS; i++) { // so that one sees the tracks roll
                double z = -TRACK / 2 + i * TRACK / LINKS;
                draw.box(iron, 0x606060, x - 0.3, 0.74, z + rolled, x + 0.3, 0.79, z + rolled + 0.12);
                draw.box(iron, 0x606060, x - 0.3, 0, z + TRACK / LINKS - rolled, x + 0.3, 0.06, z + TRACK / LINKS - rolled + 0.12);
            }
        }
        draw.box(dark, WHITE, -0.7, 0.5, -1.1, 0.7, 0.9, 1.1);
        draw.box(paint, colour, -1.15, 0.9, -1.1, 1.15, 1.1, 1.9);
        draw.box(paint, colour, 0, 1.1, -0.2, 1.15, 2.3, 1.7); // the engine
        draw.box(iron, 0x909090, -1.15, 1.1, 1.3, 1.15, 2, 1.95); // a weight at the back
        draw.box(dark, WHITE, 0.6, 2.3, 1.1, 0.8, 2.85, 1.3);
        for (double x : new double[] {-1.13, -0.12}) { // the cab
            for (double z : new double[] {-0.95, 0.65}) {
                draw.box(paint, colour, x, 1.1, z, x + 0.1, 2.7, z + 0.1);
            }
        }
        draw.box(paint, colour, -1.18, 2.7, -1, 0.03, 2.8, 0.8);
        draw.box(Cuboids.vanilla("brown_wool"), WHITE, -0.8, 1.1, 0, -0.3, 1.25, 0.5);
        draw.box(Cuboids.vanilla("brown_wool"), WHITE, -0.8, 1.25, 0.45, -0.3, 1.8, 0.55);
        double up = WreckingCrane.UP - FOOT_UP, ahead = WreckingCrane.AHEAD - FOOT_AHEAD, length = Math.hypot(up, ahead);
        pose.pushPose(); // the boom
        pose.translate(0.45, FOOT_UP, -FOOT_AHEAD);
        pose.mulPose(Axis.YP.rotation((float) Math.atan2(0.45, ahead))); // its foot is beside the cab, and its tip in the middle
        pose.mulPose(Axis.XP.rotation((float) -Math.atan2(ahead, up)));
        for (int i = 0; i < 4; i++) {
            double x = i % 2 == 0 ? -WIDE : WIDE - 0.1, z = i < 2 ? -WIDE : WIDE - 0.1;
            draw.box(paint, colour, x, 0, z, x + 0.1, length, z + 0.1);
        }
        for (double y = 0; y < length; y += 1) {
            for (double at : new double[] {-WIDE, WIDE - 0.1}) {
                draw.box(paint, colour, -WIDE, y, at, WIDE, y + 0.08, at + 0.1);
                draw.box(paint, colour, at, y + 0.5, -WIDE, at + 0.1, y + 0.58, WIDE);
            }
        }
        draw.box(dark, WHITE, -0.3, length - 0.2, -0.3, 0.3, length + 0.2, 0.3);
        pose.popPose();
        float rope = crane.rope(partialTick);
        pose.translate(0, WreckingCrane.UP, -WreckingCrane.AHEAD);
        pose.mulPose(Axis.XP.rotationDegrees(crane.angle(partialTick)));
        draw.box(dark, WHITE, -0.05, -rope, -0.05, 0.05, 0, 0.05);
        pose.translate(0, -rope, 0);
        draw.box(dark, WHITE, -0.12, 0, -0.12, 0.12, WreckingCrane.BALL + 0.2, 0.12);
        for (double[] slab : BALL) { // long boxes across each other are round enough
            double a = slab[0] * WreckingCrane.BALL, b = slab[1] * WreckingCrane.BALL, c = slab[2] * WreckingCrane.BALL;
            draw.box(iron, STEEL, -a, -b, -c, a, b, c);
            draw.box(iron, STEEL, -c, -a, -b, c, a, b);
            draw.box(iron, STEEL, -b, -c, -a, b, c, a);
        }
        pose.popPose();
        super.render(crane, yaw, partialTick, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(WreckingCrane crane) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
