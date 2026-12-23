package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.steam.BeamEngineBlockEntity;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

/** The beam on its pillar, the rods at both ends of it, and the flywheel beside the pillar. */
final class BeamEngineRenderer extends MovingPartRenderer<BeamEngineBlockEntity> {
    static final ModelResourceLocation BEAM = ModelResourceLocation.standalone(RTTC.id("block/beam_engine_beam"));
    static final ModelResourceLocation CRANK = ModelResourceLocation.standalone(RTTC.id("block/beam_engine_crank"));
    /** What the axle and the beam lie in. */
    static final ModelResourceLocation BEARING_BLOCK = ModelResourceLocation.standalone(RTTC.id("block/beam_engine_bearing")), PIVOT_BLOCK = ModelResourceLocation.standalone(RTTC.id("block/beam_engine_pivot"));
    /** One block long, so that it can be stretched. */
    static final ModelResourceLocation ROD = ModelResourceLocation.standalone(RTTC.id("block/beam_engine_rod"));
    /** Seen from the middle of the controller, in blocks: the hub of the wheel, the pivot of the beam on the pillar, half the beam and the throw of the crank. */
    private static final float HUB = 1.55F, PIVOT = 3.1F, HALF = 1, THROW = 0.35F;
    private static final float CYLINDER = 2, WHEEL_SIZE = 1.9F, WHEEL_WIDTH = 2, BEARING = 0.62F;

    BeamEngineRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(BeamEngineBlockEntity engine, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        int lit = LevelRenderer.getLightColor(engine.getLevel(), engine.getBlockPos().above());
        float angle = engine.angle(partialTick) * Mth.DEG_TO_RAD;
        float pinY = HUB + THROW * Mth.cos(angle), pinZ = THROW * Mth.sin(angle), swing = (pinY - HUB) / HALF; // in radians, and small
        pose.pushPose();
        toFront(facing(engine.getBlockState()), pose);

        still(BEARING_BLOCK, -BEARING, 1, 0, pose, buffers, lit, overlay);
        still(BEARING_BLOCK, BEARING, 1, 0, pose, buffers, lit, overlay);
        still(PIVOT_BLOCK, 0, 3, 1, pose, buffers, lit, overlay);

        pose.pushPose();
        pose.translate(0, HUB, 0);
        pose.mulPose(Axis.XP.rotation(angle));
        draw(CRANK, pose, buffers, lit, overlay);
        pose.translate(-0.55, 0, 0); // the model isn't in the middle of its block
        pose.mulPose(Axis.YP.rotationDegrees(90));
        pose.scale(WHEEL_SIZE, WHEEL_SIZE, WHEEL_WIDTH);
        draw(SteamRenderers.FLYWHEEL, pose, buffers, lit, overlay);
        pose.popPose();

        pose.pushPose();
        pose.translate(0, PIVOT, 1);
        pose.mulPose(Axis.XP.rotation(swing));
        draw(BEAM, pose, buffers, lit, overlay);
        pose.popPose();

        float up = HALF * Mth.sin(swing), out = HALF * Mth.cos(swing);
        rod(pinY, pinZ, PIVOT + up, 1 - out, pose, buffers, lit, overlay);
        rod(CYLINDER, 1 + HALF, PIVOT - up, 1 + out, pose, buffers, lit, overlay);
        pose.popPose();
    }

    private static void still(ModelResourceLocation model, float x, float y, float z, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        pose.translate(x, y, z);
        draw(model, pose, buffers, light, overlay);
        pose.popPose();
    }

    private static void rod(float y1, float z1, float y2, float z2, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        pose.translate(0, (y1 + y2) / 2, (z1 + z2) / 2);
        pose.mulPose(Axis.XP.rotation((float) Mth.atan2(z2 - z1, y2 - y1)));
        pose.scale(1, Mth.sqrt(Mth.square(y2 - y1) + Mth.square(z2 - z1)), 1);
        draw(ROD, pose, buffers, light, overlay);
        pose.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(BeamEngineBlockEntity engine) {
        return new AABB(engine.getBlockPos()).inflate(2.5, 0, 2.5).expandTowards(0, 3.5, 0);
    }
}
