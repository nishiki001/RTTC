package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.road.Biplane;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;

/** The body, both wings of one side twice, and the propeller. */
final class BiplaneRenderer extends EntityRenderer<Biplane> {
    static final ModelResourceLocation BODY = ModelResourceLocation.standalone(RTTC.id("block/biplane_body")), WINGS = ModelResourceLocation.standalone(RTTC.id("block/biplane_wings"));
    private static final float SCALE = 1.2F, PROPELLER = 0.8F;
    /** In blocks before scaling: around what it leans, the middle of the wings' model, and the propeller. */
    private static final double MIDDLE = 0.7, WING_SIDE = 1.125, WING_FRONT = 0.7, PROPELLER_HEIGHT = 0.72, PROPELLER_FRONT = 1.56;

    BiplaneRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 1.4F;
    }

    @Override
    public void render(Biplane plane, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        int colour = plane.colour().getTextureDiffuseColor();
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(180 - yaw));
        MovingPartRenderer.wobble(plane, partialTick, 10, pose);
        pose.scale(SCALE, SCALE, SCALE);
        pose.translate(0, MIDDLE, 0);
        pose.mulPose(Axis.XP.rotationDegrees(plane.nose(partialTick)));
        pose.mulPose(Axis.ZP.rotationDegrees(-plane.bank(partialTick)));
        pose.translate(0, 0.5 - MIDDLE, 0);
        MovingPartRenderer.draw(BODY, colour, pose, buffers, light, OverlayTexture.NO_OVERLAY);
        for (int side = 0; side < 2; side++) {
            pose.pushPose();
            pose.translate(0, 0, -WING_FRONT);
            pose.mulPose(Axis.YP.rotationDegrees(side * 180));
            pose.translate(WING_SIDE, 0, 0);
            MovingPartRenderer.draw(WINGS, colour, pose, buffers, light, OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }
        pose.translate(0, PROPELLER_HEIGHT - 0.5, -PROPELLER_FRONT);
        pose.mulPose(Axis.ZP.rotation(plane.propeller(partialTick)));
        pose.scale(PROPELLER, PROPELLER, PROPELLER);
        MovingPartRenderer.draw(AirshipRenderer.PROPELLER, pose, buffers, light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
        super.render(plane, yaw, partialTick, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(Biplane plane) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
