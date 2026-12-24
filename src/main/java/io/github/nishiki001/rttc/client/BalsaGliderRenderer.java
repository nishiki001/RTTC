package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.games.BalsaGlider;
import io.github.nishiki001.rttc.content.games.BalsaGliderItem;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** It leans into its turns. */
final class BalsaGliderRenderer extends EntityRenderer<BalsaGlider> {
    static final ModelResourceLocation GLIDER = ModelResourceLocation.standalone(RTTC.id("block/balsa_glider"));
    private static final float LEAN = 20;

    BalsaGliderRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.25F;
    }

    @Override
    public void render(BalsaGlider glider, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        pose.pushPose();
        pose.translate(0, 0.1, 0);
        pose.mulPose(Axis.YP.rotationDegrees(180 - yaw));
        pose.mulPose(Axis.XP.rotationDegrees(-Mth.rotLerp(partialTick, glider.xRotO, glider.getXRot())));
        pose.mulPose(Axis.ZP.rotationDegrees(-LEAN * Mth.wrapDegrees(glider.getYRot() - glider.yRotO)));
        MovingPartRenderer.draw(GLIDER, BalsaGliderItem.colour(glider.item()), pose, buffers, light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
        super.render(glider, yaw, partialTick, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(BalsaGlider glider) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
