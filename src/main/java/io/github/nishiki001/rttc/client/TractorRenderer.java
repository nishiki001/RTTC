package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.road.Tractor;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;

/** All in blocks; the front is north. The plough hangs behind it, and comes down to work. */
final class TractorRenderer extends EntityRenderer<Tractor> {
    private static final ResourceLocation PAINT = RTTC.id("block/car_paint");
    private static final int WHITE = 0xFFFFFF, SHARES = 5;
    private static final double SMALL = 0.38, LIFT = 0.45, BACK = 0.55, FRONT = -1.05;

    TractorRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 1.1F;
    }

    @Override
    public void render(Tractor tractor, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        int colour = tractor.colour().getTextureDiffuseColor() & WHITE;
        TextureAtlasSprite paint = Cuboids.sprite(PAINT), dark = Cuboids.vanilla("coal_block"), iron = Cuboids.vanilla("iron_block"), rim = Cuboids.vanilla("yellow_wool");
        Cuboids draw = new Cuboids(buffers, pose, light);
        float wheels = tractor.wheels(partialTick);
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(180 - yaw));
        MovingPartRenderer.wobble(tractor, partialTick, 10, pose);
        draw.box(paint, colour, -0.32, 0.75, -1.5, 0.32, 1.35, -0.1); // the bonnet
        draw.box(dark, WHITE, -0.25, 0.45, -1.45, 0.25, 0.75, 0.8);
        draw.box(iron, WHITE, -0.24, 0.8, -1.54, 0.24, 1.25, -1.5); // the grille
        for (int side = -1; side <= 1; side += 2) {
            draw.box(Cuboids.vanilla("glowstone"), WHITE, side * 0.4 - 0.08, 1.05, -1.4, side * 0.4 + 0.08, 1.21, -1.28);
            draw.box(paint, colour, Math.min(side * 0.42, side * 0.88), 1.36, 0, Math.max(side * 0.42, side * 0.88), 1.42, 1.1); // mudguards
            draw.box(paint, colour, side * 0.45 - 0.03, 0.75, 0, side * 0.45 + 0.03, 1.36, 1.1);
        }
        draw.box(dark, WHITE, -0.42, 0.7, -0.1, 0.42, 0.76, 1.1); // the floor
        draw.box(iron, WHITE, -0.25, 1.35, -0.8, -0.15, 2.05, -0.7); // the exhaust, on the left
        draw.box(dark, WHITE, -0.27, 1.5, -0.82, -0.13, 1.85, -0.68);
        draw.box(dark, WHITE, -0.03, 1.2, -0.1, 0.03, 1.5, -0.04); // the steering wheel
        draw.box(dark, WHITE, -0.22, 1.5, -0.2, 0.22, 1.55, 0.16);
        draw.box(Cuboids.vanilla("brown_wool"), WHITE, -0.25, 0.76, 0.3, 0.25, 0.97, 0.75);
        draw.box(Cuboids.vanilla("brown_wool"), WHITE, -0.25, 0.97, 0.68, 0.25, 1.4, 0.78);
        double r = Tractor.RADIUS, turn = r / SMALL;
        for (int side = -1; side <= 1; side += 2) {
            pose.pushPose();
            pose.translate(side * 0.66, 0, 0);
            BicycleRenderer.wheel(draw, pose, BACK, wheels, r, 0.17, 0.22, dark, rim);
            pose.popPose();
            pose.pushPose();
            pose.translate(side * 0.5, 0, FRONT);
            pose.mulPose(Axis.YP.rotationDegrees(tractor.steer(partialTick)));
            BicycleRenderer.wheel(draw, pose, 0, (float) (wheels * turn), SMALL, 0.1, 0.14, dark, rim);
            pose.popPose();
        }
        draw.box(dark, WHITE, -0.5, SMALL - 0.05, FRONT - 0.05, 0.5, SMALL + 0.05, FRONT + 0.05);
        pose.translate(0, LIFT * (1 - tractor.tool(partialTick)), 0); // the plough with its box of seeds
        draw.box(iron, WHITE, -0.3, 0.45, 0.9, -0.2, 0.55, 1.6);
        draw.box(iron, WHITE, 0.2, 0.45, 0.9, 0.3, 0.55, 1.6);
        draw.box(paint, colour, -2.4, 0.42, 1.5, 2.4, 0.58, 1.7);
        draw.box(Cuboids.vanilla("oak_planks"), WHITE, -2.3, 0.6, 1.4, 2.3, 0.95, 1.8);
        for (int i = 0; i < SHARES; i++) {
            double x = i - (SHARES - 1) / 2.0;
            draw.box(dark, WHITE, x - 0.05, 0.1, 1.55, x + 0.05, 0.42, 1.65);
            draw.box(iron, WHITE, x - 0.25, -0.04, 1.35, x + 0.25, 0.14, 1.75);
        }
        pose.popPose();
        super.render(tractor, yaw, partialTick, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(Tractor tractor) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
