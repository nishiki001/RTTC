package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.gauge.TowerBellBlock;
import io.github.nishiki001.rttc.content.gauge.TowerBellBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;

/** The bell; the beam is the block. */
final class TowerBellRenderer extends MovingPartRenderer<TowerBellBlockEntity> {
    static final ModelResourceLocation BELL = ModelResourceLocation.standalone(RTTC.id("block/tower_bell_bell"));
    /** Where it hangs, from the middle of the block. */
    private static final float PIVOT = 5 / 16F;
    private static final int DISTANCE = 128;

    @Override
    public void render(TowerBellBlockEntity bell, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5, 0.5 + PIVOT, 0.5);
        if (bell.getBlockState().getValue(TowerBellBlock.AXIS) == Direction.Axis.Z) {
            pose.mulPose(Axis.YP.rotationDegrees(90));
        }
        pose.mulPose(Axis.XP.rotationDegrees(bell.angle(partialTick)));
        pose.translate(0, -PIVOT, 0);
        draw(BELL, pose, buffers, light, overlay);
        pose.popPose();
    }

    @Override
    public int getViewDistance() {
        return DISTANCE;
    }

    @Override
    public AABB getRenderBoundingBox(TowerBellBlockEntity bell) {
        return new AABB(bell.getBlockPos()).inflate(2);
    }
}
