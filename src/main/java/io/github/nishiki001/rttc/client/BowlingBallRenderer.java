package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.games.BowlingBall;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;

final class BowlingBallRenderer extends EntityRenderer<BowlingBall> {
    static final ModelResourceLocation BALL = ModelResourceLocation.standalone(RTTC.id("block/bowling_ball"));

    BowlingBallRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(BowlingBall ball, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        pose.pushPose();
        pose.translate(0, BowlingBall.SIZE / 2, 0);
        pose.mulPose(Axis.YP.rotationDegrees(-yaw));
        pose.mulPose(Axis.XP.rotationDegrees(ball.turned(partialTick)));
        MovingPartRenderer.draw(BALL, pose, buffers, light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
        super.render(ball, yaw, partialTick, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(BowlingBall ball) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
