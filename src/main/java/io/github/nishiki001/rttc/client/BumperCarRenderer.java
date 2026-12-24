package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.party.BumperCar;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;

final class BumperCarRenderer extends EntityRenderer<BumperCar> {
    static final ModelResourceLocation BODY = ModelResourceLocation.standalone(RTTC.id("block/bumper_car"));

    BumperCarRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.8F;
    }

    @Override
    public void render(BumperCar car, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(180 - yaw));
        MovingPartRenderer.wobble(car, partialTick, 10, pose);
        pose.translate(0, 0.5, 0);
        MovingPartRenderer.draw(BODY, car.colour().getTextureDiffuseColor(), pose, buffers, light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
        super.render(car, yaw, partialTick, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(BumperCar car) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
