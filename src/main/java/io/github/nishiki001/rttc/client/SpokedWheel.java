package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.resources.model.ModelResourceLocation;

/** The wheel of a {@link io.github.nishiki001.rttc.kinetic.SpokedWheelBlock}, out of a piece of its rim and a spoke. */
record SpokedWheel(ModelResourceLocation rim, ModelResourceLocation spoke) {
    /** Pieces of the rim. */
    static final int AROUND = 16;
    private static final ModelResourceLocation AXLE = WaterTurbineRenderer.WHEEL.get(2);
    private static final int SPOKES = 8;
    /** From the axle to the middle of these parts. */
    private static final float RIM_OUT = 4.5F, SPOKE_OUT = 2.45F, LONGER = 1.3F;

    /** pose is at its hub, with the axle along z. */
    void draw(float angle, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        for (int i = 0; i < AROUND; i++) {
            turned(this.rim, angle + 360F * i / AROUND, RIM_OUT, 1, i % 2 == 0 ? 1 : 0.997F, pose, buffers, light, overlay);
        }
        for (int i = 0; i < SPOKES; i++) {
            turned(this.spoke, angle + 360F * i / SPOKES, SPOKE_OUT, LONGER, i % 2 == 0 ? 0.99F : 0.985F, pose, buffers, light, overlay);
        }
        turned(AXLE, angle, 0, 1, 1, pose, buffers, light, overlay);
        turned(AXLE, angle + 45, 0, 1, 0.999F, pose, buffers, light, overlay);
    }

    /** wide is a little different for neighbours, or they would flicker where they overlap. */
    private static void turned(ModelResourceLocation model, float angle, float out, float longer, float wide, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        pose.mulPose(Axis.ZP.rotationDegrees(angle));
        pose.translate(out, 0, 0);
        pose.scale(longer, 1, wide);
        MovingPartRenderer.draw(model, pose, buffers, light, overlay);
        pose.popPose();
    }
}
