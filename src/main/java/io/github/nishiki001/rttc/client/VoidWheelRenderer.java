package io.github.nishiki001.rttc.client;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.voidwheel.VoidWheelBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

/** The wheel, and the buckets on their chain: over the wheel, far down, and back. */
final class VoidWheelRenderer extends MovingPartRenderer<VoidWheelBlockEntity> {
    static final ModelResourceLocation RIM = part("rim"), SPOKE = part("spoke"), LOAD = part("load");
    private static final ModelResourceLocation AXLE = WaterTurbineRenderer.WHEEL.get(2);
    private static final int SPOKES = 8, DISTANCE = 192;
    /** From the axle to the middle of these parts. */
    private static final float RIM_OUT = 4.5F, SPOKE_OUT = 2.45F, LONGER = 1.3F;
    private static final int AROUND = 16;
    /** Around the rim, and as far down as the wheel's block entity says. */
    private static final BucketChain CHAIN = new BucketChain(5, AROUND, Math.round((VoidWheelBlockEntity.DEEP - 5) / (2 * Mth.PI * 5 / AROUND)));

    private static ModelResourceLocation part(String name) {
        return ModelResourceLocation.standalone(RTTC.id("block/void_wheel_" + name));
    }

    @Override
    public void render(VoidWheelBlockEntity wheel, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (!wheel.isWhole()) {
            return;
        }
        int bright = LevelRenderer.getLightColor(wheel.getLevel(), wheel.hub());
        float angle = wheel.spin.angle(partialTick);
        pose.pushPose();
        toFront(facing(wheel.getBlockState()), pose);
        pose.translate(0, 0, 3);
        for (int i = 0; i < AROUND; i++) {
            turned(RIM, angle + 360F * i / AROUND, RIM_OUT, 1, i % 2 == 0 ? 1 : 0.997F, pose, buffers, bright, overlay);
        }
        for (int i = 0; i < SPOKES; i++) {
            turned(SPOKE, angle + 360F * i / SPOKES, SPOKE_OUT, LONGER, i % 2 == 0 ? 0.99F : 0.985F, pose, buffers, bright, overlay);
        }
        turned(AXLE, angle, 0, 1, 1, pose, buffers, bright, overlay);
        turned(AXLE, angle + 45, 0, 1, 0.999F, pose, buffers, bright, overlay);
        CHAIN.draw(angle, wheel.isLoaded() ? LOAD : null, pose, buffers, bright, overlay);
        pose.popPose();
    }

    /** wide is a little different for neighbours, or they would flicker where they overlap. */
    private static void turned(ModelResourceLocation model, float angle, float out, float longer, float wide, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        pose.mulPose(Axis.ZP.rotationDegrees(angle));
        pose.translate(out, 0, 0);
        pose.scale(longer, 1, wide);
        draw(model, pose, buffers, light, overlay);
        pose.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(VoidWheelBlockEntity wheel) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return DISTANCE;
    }

    @Override
    public AABB getRenderBoundingBox(VoidWheelBlockEntity wheel) {
        return new AABB(wheel.hub()).inflate(6).expandTowards(0, -VoidWheelBlockEntity.DEEP, 0);
    }
}
