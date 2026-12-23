package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.content.moon.MixingTankBlockEntity;
import io.github.nishiki001.rttc.content.oil.RefiningBlockEntity;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.fluids.FluidStack;

/** What one sees through the glass of a mixing tank: the spinning stirrer and the liquid around it. */
final class MixingTankRenderer extends MovingPartRenderer<MixingTankBlockEntity> {
    private static final float EDGE = 0.02F;

    MixingTankRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(MixingTankBlockEntity tank, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        Direction back = facing(tank.getBlockState()).getOpposite();
        BlockPos middle = tank.getBlockPos().relative(back);
        int inside = LevelRenderer.getLightColor(tank.getLevel(), middle.above());
        float angle = -tank.spin.angle(partialTick);
        for (int y = 0; y < 2; y++) { // two propellers stacked along the vertical axis
            pose.pushPose();
            pose.translate(back.getStepX() + 0.5, 1.0 + y, back.getStepZ() + 0.5);
            pose.mulPose(Axis.YP.rotationDegrees(angle + y * 45));
            pose.scale(2.2F, 3.2F, 2.2F);
            pose.translate(0, 0.5 - 2 / 16F, 0);
            draw(AgitatedVatRenderer.PROPELLER, pose, buffers, inside, overlay);
            pose.popPose();
        }

        FluidStack fluid = !tank.solution.isEmpty() ? tank.solution.getFluid() : tank.water.getFluid();
        if (fluid.isEmpty()) {
            return;
        }
        float level = Math.min(1F, (tank.water.getFluidAmount() + tank.solution.getFluidAmount()) / (float) RefiningBlockEntity.CAPACITY);
        double totalTop = EDGE + (2 - 2 * EDGE) * level;
        for (int y = 0; y < 2; y++) {
            double top = Math.min(1, totalTop - y), bottom = y == 0 ? EDGE : 0;
            if (top <= bottom) {
                continue;
            }
            boolean drawTop = totalTop - y <= 1, drawBottom = y == 0;
            int cellLight = LevelRenderer.getLightColor(tank.getLevel(), middle.above(1 + y));
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    int x = dx, z = dz;
                    AABB box = new AABB(x == -1 ? EDGE : 0, bottom, z == -1 ? EDGE : 0, x == 1 ? 1 - EDGE : 1, top, z == 1 ? 1 - EDGE : 1);
                    pose.pushPose();
                    pose.translate(back.getStepX() + x, 1 + y, back.getStepZ() + z);
                    TankRenderer.draw(fluid, level, box, side -> switch (side) {
                        case WEST -> x == -1;
                        case EAST -> x == 1;
                        case NORTH -> z == -1;
                        case SOUTH -> z == 1;
                        case DOWN -> drawBottom;
                        case UP -> drawTop;
                    }, pose, buffers, cellLight);
                    pose.popPose();
                }
            }
        }
    }

    @Override
    public AABB getRenderBoundingBox(MixingTankBlockEntity tank) {
        return new AABB(tank.getBlockPos()).inflate(2, 0, 2).expandTowards(0, 3, 0);
    }
}
