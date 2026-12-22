package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.steam.PumpBlockEntity;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** The hose, down into the liquid. */
final class PumpRenderer extends MovingPartRenderer<PumpBlockEntity> {
    static final ModelResourceLocation HOSE = ModelResourceLocation.standalone(RTTC.id("block/pump_hose"));

    PumpRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(PumpBlockEntity pump, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        for (int i = 1; i <= pump.hose(); i++) {
            pose.pushPose();
            pose.translate(0.5, 0.5 - i, 0.5);
            draw(HOSE, pose, buffers, LevelRenderer.getLightColor(pump.getLevel(), pump.getBlockPos().below(i)), overlay);
            pose.popPose();
        }
    }

    @Override
    public boolean shouldRenderOffScreen(PumpBlockEntity pump) {
        return true;
    }

    /** Also from the bottom of a deep well. */
    @Override
    public boolean shouldRender(PumpBlockEntity pump, Vec3 camera) {
        return Vec3.atCenterOf(pump.getBlockPos()).multiply(1, 0, 1).closerThan(camera.multiply(1, 0, 1), getViewDistance());
    }

    @Override
    public AABB getRenderBoundingBox(PumpBlockEntity pump) {
        return new AABB(pump.getBlockPos()).expandTowards(0, -pump.hose(), 0);
    }
}
