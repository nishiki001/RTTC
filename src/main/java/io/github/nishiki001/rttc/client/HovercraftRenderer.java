package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.road.Hovercraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;

final class HovercraftRenderer extends EntityRenderer<Hovercraft> {
    static final ModelResourceLocation BODY = ModelResourceLocation.standalone(RTTC.id("block/hovercraft_body"));
    private static final double FAN_HEIGHT = 1.19, FAN_BACK = 1;
    private static final float FAN_SCALE = 0.85F;

    HovercraftRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 1;
    }

    @Override
    public void render(Hovercraft craft, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(180 - yaw));
        MovingPartRenderer.wobble(craft, partialTick, 10, pose);
        pose.pushPose();
        pose.translate(0, 0.5, 0);
        MovingPartRenderer.draw(BODY, craft.colour().getTextureDiffuseColor(), pose, buffers, light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
        pose.translate(0, FAN_HEIGHT, FAN_BACK);
        pose.mulPose(Axis.ZP.rotation(craft.fan(partialTick)));
        pose.scale(FAN_SCALE, FAN_SCALE, FAN_SCALE);
        MovingPartRenderer.draw(AirshipRenderer.PROPELLER, pose, buffers, light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
        super.render(craft, yaw, partialTick, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(Hovercraft craft) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
