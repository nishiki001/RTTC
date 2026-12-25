package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.road.MonsterTruck;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;

/** All in blocks; the front is north. A pickup high up on four huge wheels, with flames on its doors. */
final class MonsterTruckRenderer extends EntityRenderer<MonsterTruck> {
    private static final ResourceLocation PAINT = RTTC.id("block/car_paint");
    private static final int WHITE = 0xFFFFFF, LUGS = 12, SIDES = 4;
    private static final double RADIUS = MonsterTruck.RADIUS, AXLE = 1.15, TRACK = 1.1, TYRE = 0.34, WIDE = 0.95;
    /** Flames: from where to where, and how high. */
    private static final double[][] FLAMES = {{-1.7, -0.9, 0.42}, {-0.9, -0.5, 0.3}, {-0.5, 0.1, 0.36}, {0.1, 0.4, 0.2}, {0.4, 0.9, 0.26}, {0.9, 1.2, 0.1}};

    MonsterTruckRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 1.6F;
    }

    @Override
    public void render(MonsterTruck truck, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        int colour = truck.colour().getTextureDiffuseColor() & WHITE;
        TextureAtlasSprite paint = Cuboids.sprite(PAINT), dark = Cuboids.vanilla("coal_block"), iron = Cuboids.vanilla("iron_block"), glass = Cuboids.vanilla("light_blue_wool"), seat = Cuboids.vanilla("brown_wool");
        Cuboids draw = new Cuboids(buffers, pose, light);
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(180 - yaw));
        MovingPartRenderer.wobble(truck, partialTick, 10, pose);
        for (int end = -1; end <= 1; end += 2) {
            draw.box(iron, 0x808080, -TRACK, RADIUS - 0.08, end * AXLE - 0.08, TRACK, RADIUS + 0.08, end * AXLE + 0.08);
            for (int side = -1; side <= 1; side += 2) {
                draw.box(Cuboids.vanilla("yellow_wool"), WHITE, side * 0.55 - 0.07, RADIUS, end * AXLE - 0.07, side * 0.55 + 0.07, 1.4, end * AXLE + 0.07); // a spring
                pose.pushPose();
                pose.translate(side * TRACK, RADIUS, end * AXLE);
                if (end < 0) {
                    pose.mulPose(Axis.YP.rotationDegrees(truck.steer(partialTick)));
                }
                pose.mulPose(Axis.XP.rotation(-truck.wheels(partialTick)));
                wheel(draw, pose, dark, iron);
                pose.popPose();
            }
        }
        draw.box(dark, WHITE, -0.6, 1.25, -1.6, 0.6, 1.4, 1.6);
        draw.box(paint, colour, -WIDE, 1.4, -1.75, WIDE, 1.95, -0.55); // the bonnet
        draw.box(dark, WHITE, -0.3, 1.95, -1.35, 0.3, 2.15, -0.8); // the engine looks out of it
        draw.box(iron, WHITE, -0.2, 2.15, -1.3, 0.2, 2.25, -0.85);
        draw.box(paint, colour, -WIDE, 1.4, -0.55, WIDE, 1.5, 1.75); // the floor
        for (int side = -1; side <= 1; side += 2) {
            double x = side * (WIDE - 0.05);
            draw.box(paint, colour, x - 0.05, 1.5, -0.55, x + 0.05, 1.95, 1.75);
            draw.box(paint, colour, x - 0.05, 1.95, 0.4, x + 0.05, 2.65, 0.52);
            draw.box(paint, colour, x - 0.05, 1.95, -0.55, x + 0.05, 2.65, -0.45);
            draw.box(iron, WHITE, side * 0.75 - 0.07, 1.5, 0.55, side * 0.75 + 0.07, 3.05, 0.69); // it is loud
            draw.box(seat, WHITE, side * 0.4 - 0.25, 1.5, -0.1, side * 0.4 + 0.25, 1.65, 0.35);
            draw.box(seat, WHITE, side * 0.4 - 0.25, 1.65, 0.27, side * 0.4 + 0.25, 2.2, 0.37);
            draw.box(Cuboids.vanilla("glowstone"), WHITE, side * 0.65 - 0.16, 1.6, -1.79, side * 0.65 + 0.16, 1.85, -1.7);
            draw.box(Cuboids.vanilla("red_wool"), WHITE, side * 0.75 - 0.1, 1.6, 1.7, side * 0.75 + 0.1, 1.8, 1.79);
            double out = side * (WIDE + 0.01);
            for (double[] flame : FLAMES) {
                draw.box(Cuboids.vanilla("orange_wool"), WHITE, out - 0.012, 1.45, flame[0], out + 0.012, 1.45 + flame[2], flame[1]);
                draw.box(Cuboids.vanilla("yellow_wool"), WHITE, out - 0.02, 1.45, flame[0], out + 0.02, 1.45 + flame[2] / 2, flame[1] - 0.08);
            }
        }
        draw.box(paint, colour, -WIDE, 2.65, -0.55, WIDE, 2.73, 0.52); // the roof
        draw.box(glass, WHITE, -WIDE + 0.1, 1.95, 0.44, WIDE - 0.1, 2.65, 0.48); // only behind: the driver wants to see
        draw.box(paint, colour, -WIDE, 1.5, 0.4, WIDE, 1.95, 0.52);
        draw.box(paint, colour, -WIDE, 1.5, 1.65, WIDE, 1.95, 1.75);
        for (int i = 0; i < 4; i++) {
            double x = -0.6 + i * 0.4;
            draw.box(dark, WHITE, x - 0.12, 2.73, -0.4, x + 0.12, 2.95, -0.25);
            draw.box(Cuboids.vanilla("glowstone"), WHITE, x - 0.09, 2.76, -0.43, x + 0.09, 2.92, -0.4);
        }
        draw.box(iron, WHITE, -WIDE, 1.3, -1.9, WIDE, 1.5, -1.75);
        draw.box(iron, WHITE, -WIDE, 1.3, 1.75, WIDE, 1.5, 1.88);
        pose.popPose();
        super.render(truck, yaw, partialTick, pose, buffers, light);
    }

    /** Boxes across each other: nearly round. Each is a little narrower than the last, so that their sides don't flicker. */
    private static void wheel(Cuboids draw, PoseStack pose, TextureAtlasSprite dark, TextureAtlasSprite iron) {
        double round = RADIUS - 0.06, half = round * Math.tan(Math.PI / SIDES / 2);
        for (int i = 0; i < SIDES; i++) {
            double wide = TYRE - i * 0.004;
            pose.pushPose();
            pose.mulPose(Axis.XP.rotationDegrees(180F / SIDES * i));
            draw.box(dark, WHITE, -wide, -round, -half, wide, round, half);
            pose.popPose();
        }
        for (int i = 0; i < LUGS; i++) {
            pose.pushPose();
            pose.mulPose(Axis.XP.rotationDegrees(360F / LUGS * i));
            double x = i % 2 == 0 ? -TYRE - 0.02 : 0.02; // left and right in turn
            draw.box(dark, 0xB0B0B0, x, RADIUS - 0.14, -0.07, x + TYRE, RADIUS, 0.07);
            pose.popPose();
        }
        draw.box(iron, WHITE, -TYRE - 0.03, -0.32, -0.32, TYRE + 0.03, 0.32, 0.32);
        draw.box(dark, WHITE, -TYRE - 0.05, -0.1, -0.1, TYRE + 0.05, 0.1, 0.1);
    }

    @Override
    public ResourceLocation getTextureLocation(MonsterTruck truck) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
