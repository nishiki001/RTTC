package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.road.Helicopter;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

/** The body, the same rotor twice, and the rope to what it carries. */
final class HelicopterRenderer extends EntityRenderer<Helicopter> {
    static final ModelResourceLocation BODY = ModelResourceLocation.standalone(RTTC.id("block/helicopter_body")), ROTOR = ModelResourceLocation.standalone(RTTC.id("block/helicopter_rotor"));
    private static final float SCALE = 1.3F, BLADES = 1.6F, TAIL = 0.32F, ROPE = 2;
    /** In blocks before scaling, from the middle of the body's model: the mast and the tail rotor. */
    private static final double MAST_HEIGHT = 1.28, MAST_FRONT = 0.31, TAIL_SIDE = 0.16, TAIL_HEIGHT = 0.7, TAIL_BACK = 1.35;
    /** Where the rope starts, in blocks above its floor, and around what it leans. */
    private static final float HOOK = 0.3F, MIDDLE = 0.9F;

    HelicopterRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 1.4F;
    }

    @Override
    public void render(Helicopter craft, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        int colour = craft.colour().getTextureDiffuseColor();
        Entity cargo = craft.cargo();
        if (cargo != null) {
            float end = cargo.getBbHeight() - craft.rope();
            pose.pushPose();
            pose.translate(0, (HOOK + end) / 2, 0);
            pose.scale(ROPE, HOOK - end, ROPE);
            MovingPartRenderer.draw(ClawMachineRenderer.ROPE, pose, buffers, light, OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(180 - yaw));
        MovingPartRenderer.wobble(craft, partialTick, 10, pose);
        pose.scale(SCALE, SCALE, SCALE);
        pose.translate(0, MIDDLE, 0);
        pose.mulPose(Axis.XP.rotationDegrees(craft.nose(partialTick)));
        pose.mulPose(Axis.ZP.rotationDegrees(-craft.bank(partialTick)));
        pose.translate(0, 0.5 - MIDDLE, 0);
        MovingPartRenderer.draw(BODY, colour, pose, buffers, light, OverlayTexture.NO_OVERLAY);
        float rotor = craft.rotor(partialTick);
        pose.pushPose();
        pose.translate(0, MAST_HEIGHT, -MAST_FRONT);
        pose.mulPose(Axis.YP.rotation(rotor));
        pose.scale(BLADES, 1, BLADES);
        MovingPartRenderer.draw(ROTOR, pose, buffers, light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
        pose.translate(TAIL_SIDE, TAIL_HEIGHT, TAIL_BACK);
        pose.mulPose(Axis.XP.rotation(rotor * 1.7F));
        pose.mulPose(Axis.ZP.rotationDegrees(90));
        pose.scale(TAIL, TAIL, TAIL);
        MovingPartRenderer.draw(ROTOR, pose, buffers, light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
        super.render(craft, yaw, partialTick, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(Helicopter craft) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
