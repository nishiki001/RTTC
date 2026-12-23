package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.gear.HangGliderItem;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.ModelResourceLocation;

/** The wing above a player who glides. */
final class HangGliderLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    static final ModelResourceLocation WING = ModelResourceLocation.standalone(RTTC.id("block/hang_glider"));
    /** Above the neck, in blocks. */
    private static final float ABOVE = 0.95F;

    HangGliderLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, float limbSwing, float limbSwingAmount, float partialTick, float age, float headYaw, float headPitch) {
        if (!HangGliderItem.glides(player)) {
            return;
        }
        pose.pushPose();
        pose.mulPose(Axis.ZP.rotationDegrees(180)); // players are drawn upside down
        pose.translate(0, ABOVE, 0);
        MovingPartRenderer.draw(WING, pose, buffers, light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }
}
