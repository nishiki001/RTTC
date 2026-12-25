package io.github.nishiki001.rttc.client;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.dredge.DredgeBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

/** The ladder between the arms: two rollers, the beams between them, and the buckets that come up full on its upper side. */
final class DredgeRenderer extends MovingPartRenderer<DredgeBlockEntity> {
    static final ModelResourceLocation LADDER = part("ladder"), ROLLER = part("roller"), LOAD = part("load");
    /** How much smaller the buckets are than those of the void wheel. */
    private static final float SMALLER = 0.42F;
    private static final float RADIUS = 1.3F;
    private static final int AROUND = 4, DOWN = 6;
    private static final BucketChain CHAIN = new BucketChain(RADIUS, AROUND, DOWN);
    private static final float LONG = DOWN * 2 * Mth.PI * RADIUS / AROUND * SMALLER;
    /** Of the ladder, in degrees. */
    private static final float SLOPE = 40;
    private static final int BEAMS = 3;

    private static ModelResourceLocation part(String name) {
        return ModelResourceLocation.standalone(RTTC.id("block/dredge_" + name));
    }

    @Override
    public void render(DredgeBlockEntity dredge, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (!dredge.isWhole()) {
            return;
        }
        Direction facing = facing(dredge.getBlockState());
        int bright = LevelRenderer.getLightColor(dredge.getLevel(), dredge.getBlockPos().relative(facing.getOpposite(), 2).above());
        float angle = -dredge.angle(partialTick);
        pose.pushPose();
        toFront(facing, pose);
        pose.translate(0, 0.9, 2.1);
        pose.mulPose(Axis.YP.rotationDegrees(90)); // seen from the side
        pose.mulPose(Axis.ZP.rotationDegrees(-SLOPE));
        for (int i = 0; i < BEAMS; i++) {
            pose.pushPose();
            pose.translate(0, -LONG * (i + 0.5F) / BEAMS, 0);
            pose.scale(1, LONG / BEAMS, i == 1 ? 0.99F : 1);
            draw(LADDER, pose, buffers, bright, overlay);
            pose.popPose();
        }
        for (int end = 0; end < 2; end++) {
            for (int turn = 0; turn <= 45; turn += 45) {
                pose.pushPose();
                pose.translate(0, -LONG * end, 0);
                pose.mulPose(Axis.ZP.rotationDegrees(angle + turn));
                pose.scale(1, 1, turn == 0 ? 1 : 0.98F);
                draw(ROLLER, pose, buffers, bright, overlay);
                pose.popPose();
            }
        }
        pose.scale(SMALLER, SMALLER, SMALLER);
        CHAIN.draw(angle, LOAD, pose, buffers, bright, overlay);
        pose.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(DredgeBlockEntity dredge) {
        return new AABB(dredge.getBlockPos()).inflate(8);
    }
}
