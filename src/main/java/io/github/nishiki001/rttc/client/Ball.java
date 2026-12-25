package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;

/** A ball of light around the origin with a picture on it, seen from inside and outside. */
final class Ball {
    private static final int AROUND = 32, UP = 16;

    private Ball() {}

    /** rows is how many of 16 to draw, from the top down. shift moves the picture down, from 0 to 1. */
    static void draw(VertexConsumer buffer, PoseStack.Pose pose, float radius, int rows, int tiles, float shift, int color) {
        for (int row = 0; row < Math.min(rows, UP); row++) {
            for (int column = 0; column < AROUND; column++) {
                corner(buffer, pose, radius, column, row, tiles, shift, color);
                corner(buffer, pose, radius, column + 1, row, tiles, shift, color);
                corner(buffer, pose, radius, column + 1, row + 1, tiles, shift, color);
                corner(buffer, pose, radius, column, row + 1, tiles, shift, color);
            }
        }
    }

    private static void corner(VertexConsumer buffer, PoseStack.Pose pose, float radius, int column, int row, int tiles, float shift, int color) {
        double around = 2 * Math.PI * column / AROUND, up = Math.PI * row / UP;
        float x = (float) (Math.sin(up) * Math.cos(around)), y = (float) Math.cos(up), z = (float) (Math.sin(up) * Math.sin(around));
        buffer.addVertex(pose, radius * x, radius * y, radius * z).setColor(color).setUv(column * tiles, row * tiles + shift)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0, 1, 0);
    }
}
