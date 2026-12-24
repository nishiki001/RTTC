package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.games.GolfBall;
import io.github.nishiki001.rttc.content.games.GolfBallItem;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.component.DyedItemColor;

final class GolfBallRenderer extends EntityRenderer<GolfBall> {
    static final ModelResourceLocation BALL = ModelResourceLocation.standalone(RTTC.id("block/golf_ball"));

    GolfBallRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.1F;
    }

    @Override
    public void render(GolfBall ball, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        pose.pushPose();
        pose.translate(0, GolfBall.SIZE / 2, 0);
        MovingPartRenderer.draw(BALL, DyedItemColor.getOrDefault(ball.item(), GolfBallItem.WHITE), pose, buffers, light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
        super.render(ball, yaw, partialTick, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(GolfBall ball) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
