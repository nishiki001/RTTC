package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;

/** Boxes of any size with block textures as large as on blocks, for what is too big for a model. */
final class Cuboids {
    private static final float EDGE = 1e-3F;
    private final VertexConsumer buffer;
    private final PoseStack pose;
    private final int light, alpha;

    Cuboids(MultiBufferSource buffers, PoseStack pose, int light) {
        this(buffers.getBuffer(RenderType.entityCutout(TextureAtlas.LOCATION_BLOCKS)), pose, light, 0xFF);
    }

    private Cuboids(VertexConsumer buffer, PoseStack pose, int light, int alpha) {
        this.buffer = buffer;
        this.pose = pose;
        this.light = light;
        this.alpha = alpha;
    }

    /** For liquids that something stands in: draw that first. */
    static Cuboids clear(MultiBufferSource buffers, PoseStack pose, int light, int alpha) {
        return new Cuboids(buffers.getBuffer(RenderType.entityTranslucentCull(TextureAtlas.LOCATION_BLOCKS)), pose, light, alpha);
    }

    static TextureAtlasSprite sprite(ResourceLocation texture) {
        return Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS).apply(texture);
    }

    static TextureAtlasSprite vanilla(String block) {
        return sprite(ResourceLocation.withDefaultNamespace("block/" + block));
    }

    /** From one corner to the opposite one, in blocks. */
    void box(TextureAtlasSprite sprite, int colour, double x0, double y0, double z0, double x1, double y1, double z1) {
        float a = (float) x0, b = (float) y0, c = (float) z0, w = (float) (x1 - x0), h = (float) (y1 - y0), d = (float) (z1 - z0);
        face(sprite, colour, a + w, b, c, -w, 0, 0, 0, h, 0); // north
        face(sprite, colour, a, b, c + d, w, 0, 0, 0, h, 0);
        face(sprite, colour, a, b, c, 0, 0, d, 0, h, 0); // west
        face(sprite, colour, a + w, b, c + d, 0, 0, -d, 0, h, 0);
        face(sprite, colour, a, b, c, w, 0, 0, 0, 0, d); // below
        face(sprite, colour, a, b + h, c + d, w, 0, 0, 0, 0, -d);
    }

    /** One side: from its lower left corner to the right and up, as seen from outside. */
    private void face(TextureAtlasSprite sprite, int colour, float x, float y, float z, float rx, float ry, float rz, float ux, float uy, float uz) {
        float wide = Math.abs(rx + ry + rz), high = Math.abs(ux + uy + uz);
        rx /= wide;
        ry /= wide;
        rz /= wide;
        ux /= high;
        uy /= high;
        uz /= high;
        float nx = ry * uz - rz * uy, ny = rz * ux - rx * uz, nz = rx * uy - ry * ux;
        for (float s = 0; s < wide - EDGE; s++) {
            for (float t = 0; t < high - EDGE; t++) {
                float w = Math.min(1, wide - s), h = Math.min(1, high - t);
                for (int corner = 0; corner < 4; corner++) {
                    float right = corner == 1 || corner == 2 ? w : 0, up = corner >= 2 ? h : 0;
                    this.buffer.addVertex(this.pose.last(), x + rx * (s + right) + ux * (t + up), y + ry * (s + right) + uy * (t + up), z + rz * (s + right) + uz * (t + up))
                            .setColor(this.alpha << 24 | colour).setUv(sprite.getU(right), sprite.getV(1 - up)).setOverlay(OverlayTexture.NO_OVERLAY).setLight(this.light)
                            .setNormal(this.pose.last(), nx, ny, nz);
                }
            }
        }
    }
}
