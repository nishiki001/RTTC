package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.games.PogoStickItem;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.ModelResourceLocation;

/** The pogo stick under its rider: its foot is in while it stands and out in the air. */
final class PogoStickLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    static final ModelResourceLocation STICK = ModelResourceLocation.standalone(RTTC.id("block/pogo_stick")), FOOT = ModelResourceLocation.standalone(RTTC.id("block/pogo_stick_foot"));
    /** From the neck down to the middle of the model, how far in front of the player it is, and how far the foot comes out, in blocks. */
    private static final float DOWN = 1, AHEAD = 0.3F, OUT = 0.3F;

    PogoStickLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, float limbSwing, float limbSwingAmount, float partialTick, float age, float headYaw, float headPitch) {
        if (!PogoStickItem.rides(player)) {
            return;
        }
        pose.pushPose();
        pose.mulPose(Axis.ZP.rotationDegrees(180)); // players are drawn upside down
        pose.translate(0, -DOWN, -AHEAD);
        MovingPartRenderer.draw(STICK, pose, buffers, light, OverlayTexture.NO_OVERLAY);
        pose.translate(0, player.onGround() ? 0 : -OUT, 0);
        MovingPartRenderer.draw(FOOT, pose, buffers, light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }
}
