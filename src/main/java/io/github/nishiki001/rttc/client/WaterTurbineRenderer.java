package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.content.dam.WaterTurbineBlockEntity;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;

/** The runner behind the glass: wheels of steel blades on an upright shaft. */
final class WaterTurbineRenderer extends MovingPartRenderer<WaterTurbineBlockEntity> {
    WaterTurbineRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(WaterTurbineBlockEntity turbine, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        Direction back = facing(turbine.getBlockState()).getOpposite();
        BlockPos inside = turbine.getBlockPos().relative(back);
        int lit = LevelRenderer.getLightColor(turbine.getLevel(), inside);
        pose.pushPose();
        pose.translate(0.5 + back.getStepX(), 0.5, 0.5 + back.getStepZ());
        pose.mulPose(Axis.YP.rotationDegrees(turbine.spin.angle(partialTick)));
        pose.mulPose(Axis.XP.rotationDegrees(90));
        for (int i = 0; i < 4; i++) { // two wheels in each block, turned a little
            pose.pushPose();
            pose.translate(0, 0, -0.25F + i * 0.5F);
            pose.mulPose(Axis.ZP.rotationDegrees(i * 22.5F));
            draw(NuclearRenderers.STEEL_BLADES, pose, buffers, lit, overlay);
            pose.mulPose(Axis.ZP.rotationDegrees(45));
            draw(NuclearRenderers.STEEL_BLADES, pose, buffers, lit, overlay);
            pose.popPose();
        }
        pose.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(WaterTurbineBlockEntity turbine) {
        return new AABB(turbine.getBlockPos()).inflate(2);
    }
}
