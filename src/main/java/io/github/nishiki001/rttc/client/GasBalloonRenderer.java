package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.balloon.GasBalloon;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;

/** Vanilla draws the string. */
final class GasBalloonRenderer extends EntityRenderer<GasBalloon> {
    static final ModelResourceLocation BALLOON = ModelResourceLocation.standalone(RTTC.id("block/balloon"));

    GasBalloonRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(GasBalloon balloon, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        pose.pushPose();
        pose.translate(0, 0.5, 0);
        MovingPartRenderer.draw(BALLOON, balloon.colour().getTextureDiffuseColor(), pose, buffers, light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
        super.render(balloon, yaw, partialTick, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(GasBalloon balloon) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
