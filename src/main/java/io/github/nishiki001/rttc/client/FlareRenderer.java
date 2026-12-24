package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.flare.Flare;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** A light that flickers, and doesn't get smaller far away than one can still see. */
final class FlareRenderer extends EntityRenderer<Flare> {
    private static final ResourceLocation TEXTURE = RTTC.id("textures/entity/flare.png");
    private static final float CLIMBING = 0.4F, BURNING = 2.2F, FAR = 0.045F;

    FlareRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(Flare flare, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        float flicker = 1 + 0.12F * Mth.sin((flare.tickCount + partialTick) * 1.7F) + 0.08F * Mth.sin((flare.tickCount + partialTick) * 2.9F);
        float distance = (float) Math.sqrt(this.entityRenderDispatcher.distanceToSqr(flare));
        float size = flicker * Math.max(flare.isBurning() ? BURNING : CLIMBING, flare.isBurning() ? distance * FAR : 0);
        pose.pushPose();
        pose.mulPose(this.entityRenderDispatcher.cameraOrientation());
        VertexConsumer buffer = buffers.getBuffer(RenderType.entityTranslucentEmissive(TEXTURE));
        square(pose.last(), buffer, size, 0, 0xFF000000 | flare.colour());
        square(pose.last(), buffer, size * 0.4F, 0.02F, 0xFFFFFFFF);
        pose.popPose();
        super.render(flare, yaw, partialTick, pose, buffers, light);
    }

    private static void square(PoseStack.Pose pose, VertexConsumer buffer, float half, float near, int colour) {
        for (int corner = 0; corner < 4; corner++) {
            float right = corner == 1 || corner == 2 ? 1 : 0, up = corner >= 2 ? 1 : 0;
            buffer.addVertex(pose, (right * 2 - 1) * half, (up * 2 - 1) * half, near).setColor(colour).setUv(right, 1 - up).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT)
                    .setNormal(pose, 0, 1, 0);
        }
    }

    @Override
    public ResourceLocation getTextureLocation(Flare flare) {
        return TEXTURE;
    }
}
