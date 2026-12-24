package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.road.Mower;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;

final class MowerRenderer extends EntityRenderer<Mower> {
    static final ModelResourceLocation BODY = ModelResourceLocation.standalone(RTTC.id("block/mower_body")), DECK = ModelResourceLocation.standalone(RTTC.id("block/mower_deck"));
    private static final double HEIGHT = 0.3, LIFT = 0.12;
    /** To the side and to the back. */
    private static final double[][] WHEELS = {{0.46, -0.65}, {0.56, 0.62}};

    MowerRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.8F;
    }

    @Override
    public void render(Mower mower, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(180 - yaw));
        MovingPartRenderer.wobble(mower, partialTick, 10, pose);
        int colour = mower.colour().getTextureDiffuseColor();
        pose.pushPose();
        pose.translate(0, 0.5, 0);
        MovingPartRenderer.draw(BODY, colour, pose, buffers, light, OverlayTexture.NO_OVERLAY);
        pose.translate(0, LIFT * (1 - mower.tool(partialTick)), 0);
        MovingPartRenderer.draw(DECK, colour, pose, buffers, light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
        for (int side = -1; side <= 1; side += 2) {
            for (double[] at : WHEELS) {
                pose.pushPose();
                pose.translate(side * at[0], HEIGHT, at[1]);
                pose.mulPose(Axis.XP.rotation(-mower.wheels(partialTick)));
                MovingPartRenderer.draw(RoadCarRenderer.WHEEL, pose, buffers, light, OverlayTexture.NO_OVERLAY);
                pose.popPose();
            }
        }
        pose.popPose();
        super.render(mower, yaw, partialTick, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(Mower mower) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
