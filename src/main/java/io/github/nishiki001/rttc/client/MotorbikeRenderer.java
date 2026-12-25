package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.road.Motorbike;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;

/** All in blocks; the front is north. It leans into its turns, and on its stand when nobody sits on it. */
final class MotorbikeRenderer extends EntityRenderer<Motorbike> {
    private static final ResourceLocation PAINT = RTTC.id("block/car_paint");
    private static final int WHITE = 0xFFFFFF;
    private static final double AXLE = 0.72, HEAD = 0.42;
    private static final float LEAN = 0.9F, STAND = 9;

    MotorbikeRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.6F;
    }

    @Override
    public void render(Motorbike bike, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        int colour = bike.colour().getTextureDiffuseColor() & WHITE;
        TextureAtlasSprite paint = Cuboids.sprite(PAINT), dark = Cuboids.vanilla("coal_block"), iron = Cuboids.vanilla("iron_block"), leather = Cuboids.vanilla("brown_wool");
        Cuboids draw = new Cuboids(buffers, pose, light);
        float wheels = bike.wheels(partialTick), steer = bike.steer(partialTick);
        double r = Motorbike.RADIUS;
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(180 - yaw));
        MovingPartRenderer.wobble(bike, partialTick, 10, pose);
        pose.mulPose(Axis.ZP.rotationDegrees(bike.isVehicle() ? steer * LEAN : STAND));
        BicycleRenderer.wheel(draw, pose, AXLE, wheels, r, 0.09, 0.14, dark, iron);
        draw.box(paint, colour, -0.12, 0.78, 0.45, 0.12, 0.84, 1.08); // over the back wheel
        draw.box(paint, colour, -0.12, 0.5, 1.02, 0.12, 0.8, 1.08);
        draw.box(Cuboids.vanilla("redstone_block"), WHITE, -0.07, 0.66, 1.08, 0.07, 0.76, 1.12);
        for (int side = -1; side <= 1; side += 2) {
            pose.pushPose();
            pose.translate(side * 0.14, 0, 0);
            BicycleRenderer.tube(draw, pose, dark, WHITE, r, AXLE, 0.42, 0.15);
            BicycleRenderer.tube(draw, pose, iron, WHITE, r, AXLE, 0.8, 0.55); // a spring
            pose.popPose();
        }
        BicycleRenderer.tube(draw, pose, dark, WHITE, 0.3, -0.2, 0.95, -HEAD);
        BicycleRenderer.tube(draw, pose, dark, WHITE, 0.72, 0.5, 0.92, -HEAD);
        draw.box(dark, WHITE, -0.17, 0.2, -0.25, 0.17, 0.42, 0.25); // the engine, and its cylinder with fins
        for (int i = 0; i < 4; i++) {
            draw.box(iron, WHITE, -0.13, 0.43 + i * 0.07, -0.16, 0.13, 0.47 + i * 0.07, 0.12);
        }
        draw.box(dark, WHITE, -0.09, 0.42, -0.12, 0.09, 0.72, 0.08);
        draw.box(iron, WHITE, 0.17, 0.24, -0.05, 0.23, 0.31, 0.5); // the exhaust, on the right
        draw.box(iron, WHITE, 0.16, 0.26, 0.5, 0.27, 0.37, 1.0);
        draw.box(paint, colour, -0.16, 0.74, -0.36, 0.16, 0.96, 0.1); // the fuel tank
        draw.box(iron, WHITE, -0.04, 0.96, -0.16, 0.04, 0.99, -0.08);
        draw.box(leather, WHITE, -0.16, 0.78, 0.1, 0.16, 0.9, 0.86);
        for (int side = -1; side <= 1; side += 2) {
            draw.box(dark, WHITE, side * 0.27 - 0.1, 0.24, -0.06, side * 0.27 + 0.1, 0.28, 0.04); // for the feet
        }
        pose.translate(0, 0, -HEAD); // what the handlebar turns
        pose.mulPose(Axis.YP.rotationDegrees(steer * 0.6F));
        pose.translate(0, 0, HEAD);
        BicycleRenderer.wheel(draw, pose, -AXLE, wheels, r, 0.08, 0.13, dark, iron);
        draw.box(paint, colour, -0.11, 0.78, -1.0, 0.11, 0.83, -0.5);
        for (int side = -1; side <= 1; side += 2) {
            pose.pushPose();
            pose.translate(side * 0.13, 0, 0);
            BicycleRenderer.tube(draw, pose, iron, WHITE, r, -AXLE, 1.1, -HEAD);
            pose.popPose();
            draw.box(iron, WHITE, side < 0 ? -0.42 : 0.02, 1.1, -0.42, side < 0 ? -0.02 : 0.42, 1.14, -0.37);
            draw.box(dark, WHITE, side < 0 ? -0.46 : 0.28, 1.09, -0.42, side < 0 ? -0.28 : 0.46, 1.15, -0.26);
        }
        draw.box(dark, WHITE, -0.12, 0.88, -0.66, 0.12, 1.1, -0.48);
        draw.box(Cuboids.vanilla("glowstone"), WHITE, -0.09, 0.91, -0.69, 0.09, 1.07, -0.66);
        pose.popPose();
        super.render(bike, yaw, partialTick, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(Motorbike bike) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
