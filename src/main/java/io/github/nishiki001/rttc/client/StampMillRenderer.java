package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.steam.PounderBlockEntity;
import io.github.nishiki001.rttc.content.steam.StampMillBlockEntity;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.phys.AABB;

/** The stamps, one block apart, the planks that guide them, and behind them the axle with the cams that lift them. */
final class StampMillRenderer extends MovingPartRenderer<StampMillBlockEntity> {
    static final ModelResourceLocation STAMP = ModelResourceLocation.standalone(RTTC.id("block/stamp_mill_stamp"));
    /** One block long. */
    static final ModelResourceLocation CAM = ModelResourceLocation.standalone(RTTC.id("block/stamp_mill_cam")), GUIDE = ModelResourceLocation.standalone(RTTC.id("block/stamp_mill_guide"));
    /** Where the cam's nose is on top, from 0 to 1. Then the stamp falls. */
    private static final float TOP = 0.8F;
    private static final float STROKE = 9 / 16F;

    StampMillRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(StampMillBlockEntity mill, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        int lit = LevelRenderer.getLightColor(mill.getLevel(), mill.getBlockPos().above());
        float turn = mill.turn(partialTick);
        pose.pushPose();
        toFront(facing(mill.getBlockState()), pose);
        for (int i = 0; i < StampMillBlockEntity.STAMPS; i++) {
            float own = (turn + (float) i / StampMillBlockEntity.STAMPS) % 1;
            pose.pushPose();
            pose.translate(i - 1, 1 + STROKE * PounderBlockEntity.lift(own), 0);
            draw(STAMP, pose, buffers, lit, overlay);
            pose.popPose();
            pose.pushPose();
            pose.translate(i - 1, 2.75, 0);
            draw(GUIDE, pose, buffers, lit, overlay);
            pose.translate(0, -1.25, 0.6);
            pose.mulPose(Axis.XP.rotationDegrees(360 * (own - TOP)));
            draw(CAM, pose, buffers, lit, overlay);
            pose.popPose();
        }
        pose.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(StampMillBlockEntity mill) {
        return new AABB(mill.getBlockPos()).inflate(1, 0, 1).expandTowards(0, 2, 0);
    }
}
