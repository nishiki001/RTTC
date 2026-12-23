package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.oil.DieselEngineBlockEntity;
import io.github.nishiki001.rttc.content.oil.DistillationTowerBlockEntity;
import io.github.nishiki001.rttc.content.oil.RefiningBlockEntity;
import java.util.function.Function;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** What one sees through the glass of a refinery and a diesel engine. */
final class OilRenderers {
    static final ModelResourceLocation PISTON = ModelResourceLocation.standalone(RTTC.id("block/diesel_piston"));

    private OilRenderers() {}

    /** One liquid on the left, another one on the right. */
    static final class Refinery<T extends RefiningBlockEntity> extends MovingPartRenderer<T> {
        private static final int WINDOWS = 2;

        private final Function<T, FluidTank> left, right;

        Refinery(Function<T, FluidTank> left, Function<T, FluidTank> right) {
            this.left = left;
            this.right = right;
        }

        @Override
        public void render(T refinery, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
            Direction facing = facing(refinery.getBlockState());
            column(refinery, this.left.apply(refinery), facing.getClockWise(), pose, buffers);
            column(refinery, this.right.apply(refinery), facing.getCounterClockWise(), pose, buffers);
        }

        private void column(T refinery, FluidTank tank, Direction side, PoseStack pose, MultiBufferSource buffers) {
            float level = WINDOWS * tank.getFluidAmount() / (float) tank.getCapacity();
            Direction back = facing(refinery.getBlockState()).getOpposite();
            for (int y = 0; y < level; y++) {
                for (int z = 1; z <= WINDOWS; z++) {
                    BlockPos offset = BlockPos.ZERO.relative(side).relative(back, z).above(1 + y);
                    pose.pushPose();
                    pose.translate(offset.getX(), offset.getY(), offset.getZ());
                    int light = LevelRenderer.getLightColor(refinery.getLevel(), refinery.getBlockPos().offset(offset));
                    TankRenderer.draw(tank.getFluid(), Math.min(1, level - y), pose, buffers, light);
                    pose.popPose();
                }
            }
        }

        @Override
        public AABB getRenderBoundingBox(T refinery) {
            return new AABB(refinery.getBlockPos()).inflate(2, 0, 2).expandTowards(0, 3, 0);
        }
    }

    /** Each level is full of what it makes, behind its four windows. */
    static final class Tower extends MovingPartRenderer<DistillationTowerBlockEntity> {
        private static final float EDGE = 0.02F;
        /** Between the beams in the corners: one box from window to window, and one at each side of it. */
        private static final AABB[] CROSS = {new AABB(EDGE - 1, EDGE, EDGE, 2 - EDGE, 1, 1 - EDGE), new AABB(EDGE, EDGE, EDGE - 1, 1 - EDGE, 1, EDGE), new AABB(EDGE, EDGE, 1 - EDGE, 1 - EDGE, 1, 2 - EDGE)};

        Tower(BlockEntityRendererProvider.Context context) {}

        @Override
        public void render(DistillationTowerBlockEntity tower, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
            Direction back = facing(tower.getBlockState()).getOpposite();
            for (int i = 0; i < tower.levels(); i++) {
                FluidTank tank = tower.tanks.get(i);
                if (tank.isEmpty()) {
                    continue;
                }
                float level = tank.getFluidAmount() / (float) tank.getCapacity();
                double top = tank.getFluid().getFluidType().isLighterThanAir() ? 1 - EDGE : EDGE + (1 - 2 * EDGE) * level;
                pose.pushPose();
                pose.translate(back.getStepX(), 1 + 2 * i, back.getStepZ());
                int inside = LevelRenderer.getLightColor(tower.getLevel(), tower.getBlockPos().relative(back).above(1 + 2 * i));
                for (AABB box : CROSS) {
                    TankRenderer.draw(tank.getFluid(), level, box.setMaxY(top), side -> true, pose, buffers, inside);
                }
                pose.popPose();
            }
        }

        @Override
        public AABB getRenderBoundingBox(DistillationTowerBlockEntity tower) {
            return new AABB(tower.getBlockPos()).inflate(2, 0, 2).expandTowards(0, 2 * tower.levels(), 0);
        }
    }

    static final class Engine extends MovingPartRenderer<DieselEngineBlockEntity> {
        private static final int PISTONS = 4;
        private static final float STROKE = 0.2F;

        Engine(BlockEntityRendererProvider.Context context) {}

        @Override
        public void render(DieselEngineBlockEntity engine, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
            Direction facing = facing(engine.getBlockState());
            int inside = LevelRenderer.getLightColor(engine.getLevel(), engine.getBlockPos().above().relative(facing.getOpposite()));
            pose.pushPose();
            toFront(facing, pose);
            for (int i = 0; i < PISTONS; i++) {
                double angle = Math.toRadians(engine.spin.angle(partialTick) + i * 180); // two and two
                pose.pushPose();
                pose.translate(0, 0.8 + STROKE * Mth.cos((float) angle), 0.75 + i * 0.5);
                draw(PISTON, pose, buffers, inside, overlay);
                pose.popPose();
            }
            pose.popPose();
        }

        @Override
        public AABB getRenderBoundingBox(DieselEngineBlockEntity engine) {
            return new AABB(engine.getBlockPos()).inflate(3, 0, 3).expandTowards(0, 1, 0);
        }
    }
}
