package io.github.nishiki001.rttc.client;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.voidwheel.VoidWheelBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

/** The wheel, and the buckets on their chain: over the wheel, far down, and back. */
final class VoidWheelRenderer extends MovingPartRenderer<VoidWheelBlockEntity> {
    static final ModelResourceLocation RIM = part("rim"), SPOKE = part("spoke"), LOAD = part("load");
    private static final SpokedWheel WHEEL = new SpokedWheel(RIM, SPOKE);
    private static final int DISTANCE = 192;
    /** Around the rim, and as far down as the wheel's block entity says. */
    private static final BucketChain CHAIN = new BucketChain(5, SpokedWheel.AROUND, Math.round((VoidWheelBlockEntity.DEEP - 5) / (2 * Mth.PI * 5 / SpokedWheel.AROUND)));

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
        WHEEL.draw(angle, pose, buffers, bright, overlay);
        CHAIN.draw(angle, wheel.isLoaded() ? LOAD : null, pose, buffers, bright, overlay);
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
