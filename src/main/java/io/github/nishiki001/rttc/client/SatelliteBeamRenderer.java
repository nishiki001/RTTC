package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.content.satellite.SatelliteBeam;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** A red line out of the sky, and then a white-hot column with paler ones around it that turn and flicker. */
final class SatelliteBeamRenderer extends EntityRenderer<SatelliteBeam> {
    private static final float HEIGHT = 384, OPENS = 6;
    private static final int LINE = 0xC0FF2010;
    /** From the inside out. */
    private static final int[] COLOURS = {0xE0FFFFFF, 0x90FFD070, 0x58FF8020, 0x30FF4010};
    private static final float[] WIDTHS = {0.3F, 0.5F, 0.72F, 1};

    SatelliteBeamRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(SatelliteBeam beam, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        VertexConsumer glow = buffers.getBuffer(RenderType.lightning());
        float age = beam.tickCount + partialTick, burning = age - SatelliteBeam.WARNING;
        float bottom = (float) (beam.bottom() - beam.getY());
        pose.pushPose();
        if (burning < 0) {
            Glow.column(bottom, HEIGHT, 0.04F + 0.02F * Mth.sin(age), LINE, pose, glow);
        } else {
            // it opens and closes quickly; the corners of a square column reach further than its sides
            float open = Mth.clamp(Math.min(burning, SatelliteBeam.BURNING - burning) / OPENS, 0, 1) * SatelliteBeam.RADIUS * 0.8F;
            for (int i = 0; i < COLOURS.length; i++) {
                float width = open * WIDTHS[i] * (1 + 0.05F * Mth.sin(age * 1.7F + i * 2));
                for (int turn = 0; turn < 2; turn++) {
                    pose.pushPose();
                    pose.mulPose(Axis.YP.rotationDegrees(age * (i % 2 == 0 ? 6 : -6) + 45 * turn));
                    Glow.column(bottom, HEIGHT, width, COLOURS[i], pose, glow);
                    pose.popPose();
                }
            }
        }
        pose.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(SatelliteBeam beam) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
