package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.rail.TunnelBore;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.ModelResourceLocation;

/** A machine as big as its tunnel, with a wheel of teeth in front, which turns while it digs. */
final class TunnelBoreRenderer extends PaintedCartRenderer<TunnelBore> {
    static final ModelResourceLocation HEAD = ModelResourceLocation.standalone(RTTC.id("block/tunnel_bore_head"));
    private static final float DEGREES_PER_TICK = 9;

    TunnelBoreRenderer(EntityRendererProvider.Context context) {
        super(context, BORE);
    }

    @Override
    protected void renderMore(TunnelBore bore, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        pose.translate(0, 1, -0.75); // the middle of the tunnel
        if (bore.isDigging()) {
            pose.mulPose(Axis.ZP.rotationDegrees((bore.level().getGameTime() % 360 + partialTick) * DEGREES_PER_TICK));
        }
        MovingPartRenderer.draw(HEAD, pose, buffers, light, OverlayTexture.NO_OVERLAY);
    }
}
