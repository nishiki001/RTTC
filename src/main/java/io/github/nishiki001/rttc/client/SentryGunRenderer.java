package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.defence.SentryGunBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.ModelResourceLocation;

/** The gun on its foot. The model looks north. */
final class SentryGunRenderer extends MovingPartRenderer<SentryGunBlockEntity> {
    static final ModelResourceLocation GUN = ModelResourceLocation.standalone(RTTC.id("block/sentry_gun_top"));

    SentryGunRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(SentryGunBlockEntity gun, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5, SentryGunBlockEntity.HEIGHT, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(-90 - gun.yaw(partialTick)));
        pose.mulPose(Axis.XP.rotationDegrees(gun.pitch(partialTick)));
        draw(GUN, pose, buffers, light, overlay);
        pose.popPose();
    }
}
