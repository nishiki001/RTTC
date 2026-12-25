package io.github.nishiki001.rttc.client;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.lavawheel.LavaWheelBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.phys.AABB;

final class LavaWheelRenderer extends MovingPartRenderer<LavaWheelBlockEntity> {
    static final ModelResourceLocation RIM = ModelResourceLocation.standalone(RTTC.id("block/lava_wheel_rim")), SPOKE = ModelResourceLocation.standalone(RTTC.id("block/lava_wheel_spoke"));
    private static final SpokedWheel WHEEL = new SpokedWheel(RIM, SPOKE);
    private static final int DISTANCE = 128;

    @Override
    public void render(LavaWheelBlockEntity wheel, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (!wheel.isWhole()) {
            return;
        }
        pose.pushPose();
        toFront(facing(wheel.getBlockState()), pose);
        pose.translate(0, 0, 3);
        WHEEL.draw(wheel.spin.angle(partialTick), pose, buffers, LevelRenderer.getLightColor(wheel.getLevel(), wheel.hub()), overlay);
        pose.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(LavaWheelBlockEntity wheel) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return DISTANCE;
    }

    @Override
    public AABB getRenderBoundingBox(LavaWheelBlockEntity wheel) {
        return new AABB(wheel.hub()).inflate(6);
    }
}
