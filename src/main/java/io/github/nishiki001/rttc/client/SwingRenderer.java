package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.swing.SwingBlock;
import io.github.nishiki001.rttc.content.swing.SwingBlockEntity;
import io.github.nishiki001.rttc.content.swing.SwingSeat;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** The seat and its two ropes, which turn about where they hang. */
final class SwingRenderer implements BlockEntityRenderer<SwingBlockEntity> {
    static final ModelResourceLocation SEAT = ModelResourceLocation.standalone(RTTC.id("block/swing"));
    private static final double HALF = 0.5, OUT = 0.4;
    private static final int DISTANCE = 96;

    @Override
    public void render(SwingBlockEntity swing, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        double ropes = swing.ropes();
        SwingSeat seat = swing.seat();
        Vec3 origin = Vec3.atLowerCornerOf(swing.getBlockPos()).add(HALF, HALF + ropes, HALF);
        pose.pushPose();
        pose.translate(HALF, HALF + ropes, HALF);
        pose.mulPose(Axis.YP.rotationDegrees(180 - swing.getBlockState().getValue(SwingBlock.FACING).toYRot())); // ahead is north now
        if (seat != null) {
            pose.mulPose(Axis.XP.rotation((float) seat.angle(partialTick)));
        }
        for (int side = -1; side <= 1; side += 2) {
            for (double from = 0; from < ropes; from += RopeRenderer.PIECE) {
                RopeRenderer.piece(LiftCageRenderer.ROPE, swing.getLevel(), origin, new Vec3(side * OUT, -from, 0), new Vec3(0, -Math.min(RopeRenderer.PIECE, ropes - from), 0), pose, buffers);
            }
        }
        pose.translate(0, -ropes, 0);
        MovingPartRenderer.draw(SEAT, pose, buffers, light, overlay);
        pose.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(SwingBlockEntity swing) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return DISTANCE;
    }

    @Override
    public AABB getRenderBoundingBox(SwingBlockEntity swing) {
        double ropes = swing.ropes();
        return new AABB(swing.getBlockPos()).inflate(ropes, 0, ropes).expandTowards(0, ropes, 0);
    }
}
