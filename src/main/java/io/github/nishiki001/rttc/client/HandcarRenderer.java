package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.rail.Handcar;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.ModelResourceLocation;

/** The lever goes up and down. */
final class HandcarRenderer extends PaintedCartRenderer<Handcar> {
    static final ModelResourceLocation LEVER = ModelResourceLocation.standalone(RTTC.id("block/handcar_lever"));
    /** Of the pivot, from half a block above the rails; and degrees. */
    private static final float PIVOT = 8 / 16F, SWING = 17;

    HandcarRenderer(EntityRendererProvider.Context context) {
        super(context, HANDCAR);
    }

    @Override
    protected void renderMore(Handcar handcar, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        pose.pushPose();
        pose.translate(0, PIVOT, 0);
        pose.mulPose(Axis.XP.rotationDegrees(SWING * handcar.lever(partialTick)));
        MovingPartRenderer.draw(LEVER, pose, buffers, light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }
}
