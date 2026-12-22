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

/** The stamps, one block apart, and the beam with the cams that lift them. */
final class StampMillRenderer extends MovingPartRenderer<StampMillBlockEntity> {
    static final ModelResourceLocation STAMP = ModelResourceLocation.standalone(RTTC.id("block/stamp_mill_stamp"));
    /** One block long. */
    static final ModelResourceLocation CAMS = ModelResourceLocation.standalone(RTTC.id("block/stamp_mill_cams"));
    private static final float STROKE = 9 / 16F;

    StampMillRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(StampMillBlockEntity mill, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        int lit = LevelRenderer.getLightColor(mill.getLevel(), mill.getBlockPos().above());
        float turn = mill.turn(partialTick);
        pose.pushPose();
        toFront(facing(mill.getBlockState()), pose);
        for (int i = 0; i < StampMillBlockEntity.STAMPS; i++) {
            pose.pushPose();
            pose.translate(i - 1, 1 + STROKE * PounderBlockEntity.lift((turn + (float) i / StampMillBlockEntity.STAMPS) % 1), 0);
            draw(STAMP, pose, buffers, lit, overlay);
            pose.popPose();
        }
        pose.translate(0, 1.9, 0.27);
        pose.mulPose(Axis.XP.rotationDegrees(360 * turn));
        pose.scale(StampMillBlockEntity.STAMPS, 1, 1);
        draw(CAMS, pose, buffers, lit, overlay);
        pose.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(StampMillBlockEntity mill) {
        return new AABB(mill.getBlockPos()).inflate(1, 0, 1).expandTowards(0, 2, 0);
    }
}
