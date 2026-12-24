package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.road.Walker;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** A cab on two legs that bend at the knee, with an arm on each side. All in blocks; the front is north. */
final class WalkerRenderer extends EntityRenderer<Walker> {
    private static final ResourceLocation PAINT = RTTC.id("block/car_paint");
    private static final int WHITE = 0xFFFFFF;
    /** Of a leg: from the hip to the knee, and from there to the ground. */
    private static final double THIGH = 0.85, SHIN = Walker.HIP - THIGH, LEG = 0.5;
    /** Degrees: of a thigh at the end of a step, of a knee when its foot comes forward, and of an arm; and how far the body bobs. */
    private static final float SWING = 32, KNEE = 45, ARM = 12, ROLL = 2;
    private static final double BOB = 0.12, SHOULDER = 2.6, FIST = 1.7;

    WalkerRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 1.1F;
    }

    @Override
    public void render(Walker walker, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        int colour = walker.colour().getTextureDiffuseColor() & WHITE;
        TextureAtlasSprite paint = Cuboids.sprite(PAINT), dark = Cuboids.vanilla("coal_block"), iron = Cuboids.vanilla("iron_block");
        Cuboids draw = new Cuboids(buffers, pose, light);
        float step = walker.step(partialTick), punch = walker.punch(partialTick);
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(180 - yaw));
        MovingPartRenderer.wobble(walker, partialTick, 15, pose);
        pose.translate(0, -BOB * Math.abs(step), 0);
        for (int side = -1; side <= 1; side += 2) {
            leg(draw, pose, side, step * side, paint, dark, iron, colour);
        }
        pose.mulPose(Axis.ZP.rotationDegrees(ROLL * step));
        body(draw, paint, dark, iron, colour);
        for (int side = -1; side <= 1; side += 2) {
            pose.pushPose();
            pose.translate(side * 1.1, SHOULDER, 0.1);
            pose.mulPose(Axis.XP.rotationDegrees(-ARM * step * side));
            arm(draw, side, side > 0 ? punch : 0, paint, dark, iron, colour);
            pose.popPose();
        }
        pose.popPose();
        super.render(walker, yaw, partialTick, pose, buffers, light);
    }

    /** ahead: from -1 behind to 1 in front. */
    private static void leg(Cuboids draw, PoseStack pose, int side, float ahead, TextureAtlasSprite paint, TextureAtlasSprite dark, TextureAtlasSprite iron, int colour) {
        pose.pushPose();
        pose.translate(side * LEG, Walker.HIP, 0);
        float thigh = SWING * ahead, knee = Math.abs(ahead) * KNEE * (ahead > 0 ? 0.6F : 1);
        pose.mulPose(Axis.XP.rotationDegrees(thigh));
        draw.box(paint, colour, -0.22, -THIGH, -0.25, 0.22, 0.15, 0.25);
        pose.translate(0, -THIGH, 0);
        pose.mulPose(Axis.XP.rotationDegrees(-knee));
        draw.box(iron, WHITE, -0.27, -0.18, -0.2, 0.27, 0.18, 0.2);
        draw.box(dark, WHITE, -0.15, -SHIN + 0.2, -0.15, 0.15, 0, 0.15);
        pose.translate(0, -SHIN + 0.2, 0);
        pose.mulPose(Axis.XP.rotationDegrees(knee - thigh)); // the foot stays level
        draw.box(paint, colour, -0.34, -0.2, -0.6, 0.34, 0.05, 0.35);
        draw.box(iron, WHITE, -0.34, -0.2, -0.75, -0.1, -0.02, -0.6); // toes
        draw.box(iron, WHITE, 0.1, -0.2, -0.75, 0.34, -0.02, -0.6);
        pose.popPose();
    }

    private static void body(Cuboids draw, TextureAtlasSprite paint, TextureAtlasSprite dark, TextureAtlasSprite iron, int colour) {
        draw.box(iron, WHITE, -0.7, Walker.HIP - 0.2, -0.3, 0.7, Walker.HIP + 0.1, 0.3); // hips
        draw.box(paint, colour, -0.85, 1.9, -0.8, 0.85, 2.05, 0.85); // the floor
        draw.box(paint, colour, -0.85, 2.05, -0.8, 0.85, 2.6, -0.65);
        draw.box(iron, WHITE, -0.45, 2.1, -0.85, 0.45, 2.45, -0.8); // the grille
        for (int side = -1; side <= 1; side += 2) {
            double x = side * 0.78;
            draw.box(paint, colour, x - 0.07, 2.05, -0.65, x + 0.07, 2.75, 0.7);
            draw.box(iron, WHITE, x - 0.05, 2.6, -0.78, x + 0.05, 3.65, -0.68); // the frame around the driver
            draw.box(iron, WHITE, x - 0.05, 2.75, 0.55, x + 0.05, 3.65, 0.65);
            draw.box(Cuboids.vanilla("glowstone"), WHITE, side * 0.62 - 0.12, 2.18, -0.88, side * 0.62 + 0.12, 2.42, -0.8);
            draw.box(dark, WHITE, side * 0.5 - 0.1, 2.5, 1.25, side * 0.5 + 0.1, 3.9, 1.45); // exhausts
        }
        draw.box(paint, colour, -0.85, 3.65, -0.85, 0.85, 3.8, 0.8); // the roof
        draw.box(paint, colour, -0.85, 2.05, 0.65, 0.85, 3.2, 0.8);
        draw.box(dark, WHITE, -0.7, 2, 0.8, 0.7, 3, 1.3); // the engine
        draw.box(dark, WHITE, -0.35, 2.05, 0, 0.35, 2.25, 0.5); // the seat
    }

    /** Around its shoulder; out is how far the fist is out, from 0 to 1. */
    private static void arm(Cuboids draw, int side, float out, TextureAtlasSprite paint, TextureAtlasSprite dark, TextureAtlasSprite iron, int colour) {
        double from = -0.7 - out * FIST;
        draw.box(iron, WHITE, Math.min(0, -side * 0.3), -0.1, -0.1, Math.max(0, -side * 0.3), 0.1, 0.1);
        draw.box(paint, colour, -0.2, -0.55, -0.7, 0.2, 0.25, 0.5);
        draw.box(dark, WHITE, -0.1, -0.35, from, 0.1, -0.1, -0.6); // the rod
        draw.box(iron, WHITE, -0.27, -0.5, from - 0.45, 0.27, 0.05, from);
        for (int finger = 0; finger < 3; finger++) {
            draw.box(dark, WHITE, -0.24 + finger * 0.17, -0.42, from - 0.5, -0.1 + finger * 0.17, -0.05, from - 0.45);
        }
    }

    @Override
    public ResourceLocation getTextureLocation(Walker walker) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
