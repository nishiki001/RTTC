package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.rail.WaterTowerBlock;
import io.github.nishiki001.rttc.content.rail.WaterTowerBlockEntity;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.fluids.FluidStack;

/** The water in the tank, the hoops around it, and the spout that comes down over a locomotive. */
final class WaterTowerRenderer extends MovingPartRenderer<WaterTowerBlockEntity> {
    static final ModelResourceLocation SPOUT = ModelResourceLocation.standalone(RTTC.id("block/water_tower_spout")), HOOP = ModelResourceLocation.standalone(RTTC.id("block/water_tower_hoop"));
    private static final FluidStack WATER = new FluidStack(Fluids.WATER, 1);
    /** Degrees above the horizon, and the length of the spout in blocks. */
    private static final float UP = 65, DOWN = -25, LENGTH = 2;
    /** Of the jet: half its width, and how far down it ends from the middle of the spout's block. */
    private static final double THIN = 0.15, DEEP = 3.4;
    /** From the floor of the spout's block to the lowest and the highest water. */
    private static final float LOWEST = 1.05F, HIGHEST = 3.85F;
    /** The same for the hoops; each has four parts, and this is from the middle of the tank to that of such a model. */
    private static final double[] HOOPS = {1.35, 3.4};
    private static final double PART = 17 / 16.0;

    WaterTowerRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(WaterTowerBlockEntity tower, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        Direction facing = facing(tower.getBlockState());
        float down = tower.spout(partialTick), angle = Mth.lerp(down, UP, DOWN);
        int ahead = LevelRenderer.getLightColor(tower.getLevel(), tower.getBlockPos().relative(facing));
        pose.pushPose();
        toFront(facing, pose);
        pose.pushPose();
        pose.translate(0, 0, -0.5);
        pose.mulPose(Axis.XP.rotationDegrees(angle));
        pose.translate(0, 0, -0.5); // the model turns around its back
        draw(SPOUT, pose, buffers, ahead, overlay);
        pose.popPose();
        if (tower.pours() && down == 1) {
            double end = Math.toRadians(DOWN), y = Math.sin(end) * LENGTH, z = -0.5 - Math.cos(end) * LENGTH + THIN;
            pose.pushPose();
            pose.translate(0, -DEEP, z);
            for (double from = 0; from < y + DEEP; from++) { // a texture is one block high
                TankRenderer.draw(WATER, 1, new AABB(0.5 - THIN, 0, 0.5 - THIN, 0.5 + THIN, Math.min(1, y + DEEP - from), 0.5 + THIN), side -> side.getAxis().isHorizontal(), at(pose, -0.5, from, -0.5), buffers, ahead);
                pose.popPose();
            }
            pose.popPose();
        }
        pose.popPose();
        if (!tower.isWhole()) {
            return;
        }
        for (double height : HOOPS) {
            for (int side = 0; side < 4; side++) {
                at(pose, 0.5 - WaterTowerBlock.TO_MIDDLE * facing.getStepX(), height, 0.5 - WaterTowerBlock.TO_MIDDLE * facing.getStepZ()).mulPose(Axis.YP.rotationDegrees(90 * side));
                pose.translate(PART, 0, PART);
                draw(HOOP, pose, buffers, ahead, overlay);
                pose.popPose();
            }
        }
        float water = tower.water();
        if (water > 0) {
            int above = LevelRenderer.getLightColor(tower.getLevel(), tower.getBlockPos().relative(facing.getOpposite(), WaterTowerBlock.TO_MIDDLE).above(WaterTowerBlock.DEEP));
            double height = Mth.lerp(water, LOWEST, HIGHEST);
            TankRenderer.Paint paint = TankRenderer.Paint.of(WATER, 1, buffers, above);
            for (int x = -1; x <= 1; x++) {
                for (int z = -1; z <= 1; z++) {
                    paint.face(at(pose, x - WaterTowerBlock.TO_MIDDLE * facing.getStepX(), height, z - WaterTowerBlock.TO_MIDDLE * facing.getStepZ()).last(), Direction.UP, new AABB(0, 0, 0, 1, 0, 1));
                    pose.popPose();
                }
            }
        }
    }

    private static PoseStack at(PoseStack pose, double x, double y, double z) {
        pose.pushPose();
        pose.translate(x, y, z);
        return pose;
    }

    @Override
    public AABB getRenderBoundingBox(WaterTowerBlockEntity tower) {
        return new AABB(tower.getBlockPos()).inflate(4);
    }

    @Override
    public int getViewDistance() {
        return 128;
    }
}
