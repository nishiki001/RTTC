package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.oil.DieselGeneratorBlockEntity;
import io.github.nishiki001.rttc.content.oil.RefineryBlockEntity;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** What one sees through the glass of a refinery and a diesel generator. */
final class OilRenderers {
    static final ModelResourceLocation PISTON = ModelResourceLocation.standalone(RTTC.id("block/diesel_piston"));

    private OilRenderers() {}

    /** Diesel on one side, tar on the other. */
    static final class Refinery extends MovingPartRenderer<RefineryBlockEntity> {
        private static final int WINDOWS = 2;

        Refinery(BlockEntityRendererProvider.Context context) {}

        @Override
        public void render(RefineryBlockEntity refinery, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
            Direction facing = facing(refinery.getBlockState());
            column(refinery, refinery.diesel, facing.getClockWise(), pose, buffers);
            column(refinery, refinery.tar, facing.getCounterClockWise(), pose, buffers);
        }

        private void column(RefineryBlockEntity refinery, FluidTank tank, Direction side, PoseStack pose, MultiBufferSource buffers) {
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
        public AABB getRenderBoundingBox(RefineryBlockEntity refinery) {
            return new AABB(refinery.getBlockPos()).inflate(2, 0, 2).expandTowards(0, 3, 0);
        }
    }

    static final class Generator extends MovingPartRenderer<DieselGeneratorBlockEntity> {
        private static final int PISTONS = 4;
        private static final float STROKE = 0.2F;

        Generator(BlockEntityRendererProvider.Context context) {}

        @Override
        public void render(DieselGeneratorBlockEntity generator, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
            Direction facing = facing(generator.getBlockState());
            int inside = LevelRenderer.getLightColor(generator.getLevel(), generator.getBlockPos().above().relative(facing.getOpposite()));
            pose.pushPose();
            toFront(facing, pose);
            for (int i = 0; i < PISTONS; i++) {
                double angle = Math.toRadians(generator.spin.angle(partialTick) + i * 180); // two and two
                pose.pushPose();
                pose.translate(0, 0.8 + STROKE * Mth.cos((float) angle), 0.75 + i * 0.5);
                draw(PISTON, pose, buffers, inside, overlay);
                pose.popPose();
            }
            pose.popPose();
        }

        @Override
        public AABB getRenderBoundingBox(DieselGeneratorBlockEntity generator) {
            return new AABB(generator.getBlockPos()).inflate(3, 0, 3).expandTowards(0, 1, 0);
        }
    }
}
