package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.snow.Sledge;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;

final class SledgeRenderer extends EntityRenderer<Sledge> {
    static final ModelResourceLocation MODEL = ModelResourceLocation.standalone(RTTC.id("block/sledge"));

    SledgeRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.6F;
    }

    @Override
    public void render(Sledge sledge, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(180 - yaw));
        MovingPartRenderer.wobble(sledge, partialTick, 10, pose);
        pose.mulPose(Axis.XP.rotationDegrees(sledge.tilt(partialTick)));
        pose.translate(0, 0.5, 0);
        MovingPartRenderer.draw(MODEL, sledge.colour().getTextureDiffuseColor(), pose, buffers, light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
        super.render(sledge, yaw, partialTick, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(Sledge sledge) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
