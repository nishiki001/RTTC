package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.cablecar.CableCar;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;

final class CableCarRenderer extends EntityRenderer<CableCar> {
    static final ModelResourceLocation CABIN = ModelResourceLocation.standalone(RTTC.id("block/cable_car"));

    /** How far the model is below its place, in blocks. */
    private static final double LOW = 13 / 16.0;

    CableCarRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(CableCar car, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(-yaw));
        pose.translate(0, 0.5 + LOW, 0);
        MovingPartRenderer.draw(CABIN, pose, buffers, light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
        super.render(car, yaw, partialTick, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(CableCar car) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
