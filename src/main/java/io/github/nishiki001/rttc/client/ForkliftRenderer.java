package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.road.Forklift;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.model.data.ModelData;

final class ForkliftRenderer extends EntityRenderer<Forklift> {
    static final ModelResourceLocation BODY = ModelResourceLocation.standalone(RTTC.id("block/forklift_body")), FORK = ModelResourceLocation.standalone(RTTC.id("block/forklift_fork"));
    /** Of the axles; how far the fork goes up; and where a block stands on it: its lower edge, and its middle ahead. */
    private static final double HEIGHT = 0.3, LIFT = 0.35, ON_FORK = 0.13, AHEAD = 1.4;
    /** To the side and to the back. */
    private static final double[][] WHEELS = {{0.5, -0.5}, {0.5, 0.55}};
    private static final float SMALLER = 0.95F;

    ForkliftRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.8F;
    }

    @Override
    public void render(Forklift forklift, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(180 - yaw));
        MovingPartRenderer.wobble(forklift, partialTick, 10, pose);
        pose.pushPose();
        pose.translate(0, 0.5, 0);
        MovingPartRenderer.draw(BODY, forklift.colour().getTextureDiffuseColor(), pose, buffers, light, OverlayTexture.NO_OVERLAY);
        pose.translate(0, LIFT * forklift.fork(partialTick), 0);
        pose.translate(0, 0, -1); // the model is that much too far back
        MovingPartRenderer.draw(FORK, pose, buffers, light, OverlayTexture.NO_OVERLAY);
        if (!forklift.carried().isAir()) {
            pose.translate(0, ON_FORK - 0.5, 1 - AHEAD);
            pose.scale(SMALLER, SMALLER, SMALLER); // or it would flicker beside others
            pose.translate(-0.5, 0, -0.5);
            Minecraft.getInstance().getBlockRenderer().renderSingleBlock(forklift.carried(), pose, buffers, light, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, null);
        }
        pose.popPose();
        for (int side = -1; side <= 1; side += 2) {
            for (double[] at : WHEELS) {
                pose.pushPose();
                pose.translate(side * at[0], HEIGHT, at[1]);
                pose.mulPose(Axis.XP.rotation(-forklift.wheels(partialTick)));
                MovingPartRenderer.draw(RoadCarRenderer.WHEEL, pose, buffers, light, OverlayTexture.NO_OVERLAY);
                pose.popPose();
            }
        }
        pose.popPose();
        super.render(forklift, yaw, partialTick, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(Forklift forklift) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
