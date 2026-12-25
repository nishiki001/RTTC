package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.road.Caravan;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;

/** All in blocks; the front is north. White with a stripe of paint, a door on the right, and light in the windows while somebody sleeps in it. */
final class CaravanRenderer extends EntityRenderer<Caravan> {
    private static final ResourceLocation PAINT = RTTC.id("block/car_paint");
    private static final int WHITE = 0xFFFFFF;
    private static final double SIDE = 0.95, HALF = Caravan.HALF, OUT = 0.03;

    CaravanRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 1.3F;
    }

    @Override
    public void render(Caravan caravan, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        int colour = caravan.colour().getTextureDiffuseColor() & WHITE;
        TextureAtlasSprite paint = Cuboids.sprite(PAINT), white = Cuboids.vanilla("white_wool"), dark = Cuboids.vanilla("coal_block"), iron = Cuboids.vanilla("iron_block");
        boolean lit = caravan.isOccupied();
        TextureAtlasSprite pane = Cuboids.vanilla(lit ? "glowstone" : "light_blue_wool");
        Cuboids draw = new Cuboids(buffers, pose, light), window = lit ? new Cuboids(buffers, pose, LightTexture.FULL_BRIGHT) : draw;
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(180 - yaw));
        MovingPartRenderer.wobble(caravan, partialTick, 10, pose);
        draw.box(dark, WHITE, -SIDE + 0.1, 0.3, -HALF + 0.05, SIDE - 0.1, 0.42, HALF - 0.05);
        draw.box(white, WHITE, -SIDE, 0.42, -HALF, SIDE, 2.15, HALF);
        draw.box(white, WHITE, -SIDE + 0.12, 2.15, -HALF + 0.15, SIDE - 0.12, 2.3, HALF - 0.15); // the roof
        draw.box(iron, WHITE, -0.25, 2.3, 0.2, 0.25, 2.38, 0.7);
        draw.box(paint, colour, -SIDE - OUT, 0.8, -HALF - OUT, SIDE + OUT, 1.1, HALF + OUT); // the stripe
        for (int side = -1; side <= 1; side += 2) {
            double wall = side * SIDE;
            window(draw, window, iron, pane, wall, 1.25, side < 0 ? 0.35 : 0.45, 1.85, side < 0 ? 1.2 : 1.25);
            if (side < 0) {
                window(draw, window, iron, pane, wall, 1.25, -1.2, 1.85, -0.35);
            }
            draw.box(iron, WHITE, wall - 0.05, 0.42, -0.42, wall + 0.05, 0.75, 0.42); // over the wheel
        }
        draw.box(Cuboids.vanilla("oak_planks"), WHITE, SIDE, 0.5, -1.15, SIDE + 0.05, 1.95, -0.5); // the door
        window.box(pane, WHITE, SIDE, 1.35, -1, SIDE + 0.07, 1.75, -0.65);
        draw.box(dark, WHITE, SIDE, 1.1, -0.65, SIDE + 0.09, 1.16, -0.55);
        draw.box(iron, WHITE, SIDE - 0.05, 0.3, -1.1, SIDE + 0.3, 0.36, -0.55); // a step
        draw.box(iron, WHITE, -0.6, 1.25, -HALF - 0.04, 0.6, 1.9, -HALF); // to the front
        window.box(pane, WHITE, -0.52, 1.33, -HALF - 0.06, 0.52, 1.82, -HALF);
        draw.box(Cuboids.vanilla("spruce_planks"), WHITE, -0.6, 1.15, HALF, 0.6, 1.9, HALF + 0.05); // the cupboard
        draw.box(dark, WHITE, -0.02, 1.15, HALF, 0.02, 1.9, HALF + 0.07);
        for (int side = -1; side <= 1; side += 2) {
            draw.box(Cuboids.vanilla("red_wool"), WHITE, side * 0.78 - 0.08, 0.5, HALF, side * 0.78 + 0.08, 0.72, HALF + 0.05);
            pose.pushPose();
            pose.translate(side * 0.84, 0, 0);
            BicycleRenderer.wheel(draw, pose, 0, caravan.wheels(partialTick), 0.36, 0.12, 0.14, dark, iron);
            pose.popPose();
        }
        draw.box(dark, WHITE, -0.06, 0.34, -2.4, 0.06, 0.44, -HALF + 0.1); // the bar
        draw.box(iron, WHITE, -0.2, 0.44, -2.05, 0.2, 0.95, -HALF - 0.05); // a bottle of gas
        pose.popPose();
        super.render(caravan, yaw, partialTick, pose, buffers, light);
    }

    private static void window(Cuboids draw, Cuboids window, TextureAtlasSprite iron, TextureAtlasSprite pane, double wall, double y0, double z0, double y1, double z1) {
        draw.box(iron, WHITE, wall - 0.04, y0 - 0.08, z0 - 0.08, wall + 0.04, y1 + 0.08, z1 + 0.08);
        window.box(pane, WHITE, wall - 0.06, y0, z0, wall + 0.06, y1, z1);
    }

    @Override
    public ResourceLocation getTextureLocation(Caravan caravan) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
