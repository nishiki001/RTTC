package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.content.saucer.Saucer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** A turning disc with lamps around its edge, somebody green under the glass, and the beam. */
final class SaucerRenderer extends EntityRenderer<Saucer> {
    private static final int WHITE = 0xFFFFFF, GREY = 0xA8ACB8, SEGMENTS = 12, BEAM = 0x2040E070, CORE = 0x2860FF90;
    private static final int[] LAMPS = {0xFF4040, 0xFFE040, 0x40FF60, 0x40A0FF};
    private static final double EDGE = 3.5, NECK = 1.3, TOP = 0.75, BOTTOM = 0.6, SHEET = 0.12;
    /** From where it comes and to where it goes, and how fast it turns. */
    private static final float SKY = 90, AWAY = 160, SPIN = 3, OPENS = 10, DOME = 1.9F;

    SaucerRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(Saucer saucer, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        float age = saucer.age(partialTick), remaining = saucer.remaining(partialTick);
        pose.pushPose();
        float coming = 1 - Mth.clamp(age / Saucer.ARRIVES, 0, 1), going = Mth.clamp(-remaining / Saucer.LEAVES, 0, 1);
        coming *= coming;
        going *= going * going;
        pose.translate(SKY * coming * 0.6F, SKY * coming + AWAY * 0.6F * going + 0.15F * Mth.sin(age * 0.08F), -AWAY * going);
        pose.mulPose(Axis.ZP.rotationDegrees(3 * Mth.sin(age * 0.05F) - 12 * coming));
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(age * SPIN));
        Cuboids draw = new Cuboids(buffers, pose, light), bright = new Cuboids(buffers, pose, LightTexture.FULL_BRIGHT);
        TextureAtlasSprite iron = Cuboids.vanilla("iron_block"), lamp = Cuboids.vanilla("white_wool");
        for (int i = 0; i < SEGMENTS; i++) {
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(i * 360F / SEGMENTS));
            sheet(draw, pose, iron, WHITE, 1, i);
            sheet(draw, pose, iron, GREY, -1, i);
            int colour = LAMPS[(i + (int) (age / 5)) % LAMPS.length];
            bright.box(lamp, colour, -0.2, -0.14, EDGE - 0.12, 0.2, 0.18, EDGE + 0.12);
            pose.popPose();
        }
        draw.box(iron, GREY, -NECK, -BOTTOM - 0.05, -NECK, NECK, -BOTTOM + 0.15, NECK);
        bright.box(lamp, 0x90FFB0, -0.8, -BOTTOM - 0.12, -0.8, 0.8, -BOTTOM, 0.8);
        pose.popPose();
        // the pilot looks around, but doesn't turn with the disc
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(35 * Mth.sin(age * 0.03F)));
        TextureAtlasSprite skin = Cuboids.vanilla("lime_wool"), eye = Cuboids.vanilla("coal_block");
        draw.box(skin, WHITE, -0.22, TOP, -0.15, 0.22, TOP + 0.4, 0.15);
        draw.box(skin, WHITE, -0.35, TOP + 0.4, -0.3, 0.35, TOP + 1, 0.3);
        for (int side = -1; side <= 1; side += 2) {
            draw.box(eye, WHITE, side * 0.18 - 0.11, TOP + 0.55, -0.33, side * 0.18 + 0.11, TOP + 0.83, -0.3);
            draw.box(skin, WHITE, side * 0.2 - 0.03, TOP + 1, -0.03, side * 0.2 + 0.03, TOP + 1.2, 0.03);
        }
        pose.popPose();
        pose.translate(0, TOP - 0.1, 0);
        pose.scale(DOME, DOME * 0.75F, DOME); // one pane for each side
        draw.box(Cuboids.vanilla("glass"), WHITE, -0.5, 0, -0.5, 0.5, 1, 0.5);
        pose.popPose();
        float open = Mth.clamp(Math.min(age - Saucer.ARRIVES, remaining) / OPENS, 0, 1);
        if (open > 0) {
            for (int i = 0; i < 2; i++) {
                pose.pushPose();
                pose.mulPose(Axis.YP.rotationDegrees(age * (i == 0 ? 2 : -3)));
                Glow.column(-Saucer.HOVER, (float) -BOTTOM, open * Saucer.RADIUS * (i == 0 ? 0.8F : 0.5F), i == 0 ? BEAM : CORE, pose, buffers.getBuffer(Glow.CLEAR));
                pose.popPose();
            }
        }
    }

    /** One piece of the upper or the lower side, from the neck out to the edge. */
    private static void sheet(Cuboids draw, PoseStack pose, TextureAtlasSprite iron, int colour, int up, int i) {
        double rise = up > 0 ? TOP : BOTTOM, out = EDGE - NECK * 0.6, half = EDGE * Math.tan(Math.PI / SEGMENTS);
        pose.pushPose();
        pose.translate(0, up * (rise + (i % 2) * 0.015), NECK * 0.6);
        pose.mulPose(Axis.XP.rotation((float) (up * Math.atan2(rise, out))));
        draw.box(iron, colour, -half, up > 0 ? -SHEET : 0, 0, half, up > 0 ? 0 : SHEET, Math.hypot(rise, out));
        pose.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(Saucer saucer) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
