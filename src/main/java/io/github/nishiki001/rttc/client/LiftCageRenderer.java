package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.lift.LiftCage;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;

/** The cage, and the rope up to its winch. */
final class LiftCageRenderer extends EntityRenderer<LiftCage> {
    static final ModelResourceLocation CAGE = ModelResourceLocation.standalone(RTTC.id("block/lift_cage"));
    /** One block long. */
    static final ModelResourceLocation ROPE = ModelResourceLocation.standalone(RTTC.id("block/lift_rope"));

    LiftCageRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(LiftCage cage, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        pose.pushPose();
        pose.translate(0, 0.5, 0);
        MovingPartRenderer.draw(CAGE, pose, buffers, light, OverlayTexture.NO_OVERLAY);
        pose.translate(0, LiftCage.HEIGHT, 0);
        for (double left = cage.winch().getY() - cage.getPosition(partialTick).y - LiftCage.HEIGHT; left > 0; left--) {
            if (left < 1) { // 0 is the middle of the piece
                pose.translate(0, (left - 1) / 2, 0);
                pose.scale(1, (float) left, 1);
            }
            MovingPartRenderer.draw(ROPE, pose, buffers, light, OverlayTexture.NO_OVERLAY);
            pose.translate(0, 1, 0);
        }
        pose.popPose();
        super.render(cage, yaw, partialTick, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(LiftCage cage) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
