package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.road.Bicycle;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** All in blocks; the front is north. It leans into its turns. */
final class BicycleRenderer extends EntityRenderer<Bicycle> {
    private static final ResourceLocation PAINT = RTTC.id("block/car_paint");
    private static final int WHITE = 0xFFFFFF, SEGMENTS = 12, SPOKES = 3;
    private static final double AXLE = 0.62, TUBE = 0.045;
    /** Turns of the wheels for one of the pedals, and how far it leans for each degree that it steers. */
    private static final float GEAR = 2.2F, LEAN = 0.5F;

    BicycleRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.5F;
    }

    @Override
    public void render(Bicycle bicycle, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        int colour = bicycle.colour().getTextureDiffuseColor() & WHITE;
        TextureAtlasSprite paint = Cuboids.sprite(PAINT), dark = Cuboids.vanilla("coal_block"), iron = Cuboids.vanilla("iron_block"), leather = Cuboids.vanilla("brown_wool");
        Cuboids draw = new Cuboids(buffers, pose, light);
        float wheels = bicycle.wheels(partialTick), steer = bicycle.steer(partialTick);
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(180 - yaw));
        MovingPartRenderer.wobble(bicycle, partialTick, 10, pose);
        if (bicycle.isVehicle()) {
            pose.mulPose(Axis.ZP.rotationDegrees(steer * LEAN));
        } // else it stands on its own; it has always done that
        double r = Bicycle.RADIUS;
        wheel(draw, pose, AXLE, wheels, r, 0.035, 0.07, dark, iron);
        tube(draw, pose, paint, colour, r, AXLE, 0.4, 0.12); // from the back axle to the pedals
        tube(draw, pose, paint, colour, 0.4, 0.12, 0.92, 0.28); // up to the saddle
        tube(draw, pose, paint, colour, r, AXLE, 0.85, 0.26);
        tube(draw, pose, paint, colour, 0.4, 0.12, 0.82, -0.42); // to the front
        tube(draw, pose, paint, colour, 0.85, 0.26, 0.92, -0.4);
        draw.box(leather, WHITE, -0.13, 0.95, 0.08, 0.13, 1.04, 0.42);
        draw.box(iron, WHITE, -0.12, 0.88, 0.48, 0.12, 0.92, 1); // the carrier
        tube(draw, pose, iron, WHITE, r, AXLE + 0.02, 0.88, 0.9);
        pose.pushPose(); // the pedals
        pose.translate(0, 0.4, 0.12);
        pose.mulPose(Axis.XP.rotation(-wheels / GEAR));
        draw.box(iron, WHITE, -0.08, -0.1, -0.1, -0.05, 0.1, 0.1);
        for (int side = -1; side <= 1; side += 2) {
            draw.box(iron, WHITE, side * 0.1 - 0.02, Math.min(0, side * 0.2), -0.025, side * 0.1 + 0.02, Math.max(0, side * 0.2), 0.025);
            draw.box(dark, WHITE, side * 0.17 - 0.07, side * 0.2 - 0.025, -0.06, side * 0.17 + 0.07, side * 0.2 + 0.025, 0.06);
        }
        pose.popPose();
        pose.translate(0, 0, -AXLE + 0.12); // what the handlebar turns
        pose.mulPose(Axis.YP.rotationDegrees(steer));
        pose.translate(0, 0, AXLE - 0.12);
        wheel(draw, pose, -AXLE, wheels, r, 0.035, 0.07, dark, iron);
        for (int side = -1; side <= 1; side += 2) {
            pose.pushPose();
            pose.translate(side * 0.09, 0, 0);
            tube(draw, pose, paint, colour, r, -AXLE, 1.15, -0.4);
            pose.popPose();
        }
        draw.box(iron, WHITE, -0.38, 1.12, -0.42, 0.38, 1.17, -0.37);
        draw.box(dark, WHITE, -0.4, 1.1, -0.44, -0.25, 1.19, -0.3);
        draw.box(dark, WHITE, 0.25, 1.1, -0.44, 0.4, 1.19, -0.3);
        draw.box(Cuboids.vanilla("gold_block"), WHITE, -0.2, 1.17, -0.44, -0.1, 1.25, -0.34); // the bell
        draw.box(Cuboids.vanilla("glowstone"), WHITE, -0.07, 0.92, -0.62, 0.07, 1.06, -0.52);
        pose.popPose();
        super.render(bicycle, yaw, partialTick, pose, buffers, light);
    }

    /** One that rolls along: r and side are half of its size, and tyre is how thick that is. */
    static void wheel(Cuboids draw, PoseStack pose, double at, float turned, double r, double side, double tyre, TextureAtlasSprite dark, TextureAtlasSprite iron) {
        double half = r * Math.tan(Math.PI / SEGMENTS);
        pose.pushPose();
        pose.translate(0, r, at);
        pose.mulPose(Axis.XP.rotation(-turned));
        draw.box(iron, WHITE, -side - 0.055, -0.04, -0.04, side + 0.055, 0.04, 0.04);
        for (int i = 0; i < SEGMENTS; i++) {
            pose.pushPose();
            pose.mulPose(Axis.XP.rotation(i * Mth.TWO_PI / SEGMENTS));
            draw.box(dark, WHITE, -side, r - tyre, -half, side, r, half);
            if (i < SPOKES * 2 && i % 2 == 0) {
                draw.box(iron, WHITE, -0.01, tyre - r, -0.01, 0.01, r - tyre, 0.01);
            }
            pose.popPose();
        }
        pose.popPose();
    }

    /** Between two places in the middle plane, each with its height first. */
    static void tube(Cuboids draw, PoseStack pose, TextureAtlasSprite sprite, int colour, double y0, double z0, double y1, double z1) {
        double length = Math.hypot(y1 - y0, z1 - z0);
        pose.pushPose();
        pose.translate(0, y0, z0);
        pose.mulPose(Axis.XP.rotation((float) Math.atan2(z1 - z0, y1 - y0)));
        draw.box(sprite, colour, -TUBE, 0, -TUBE, TUBE, length, TUBE);
        pose.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(Bicycle bicycle) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
