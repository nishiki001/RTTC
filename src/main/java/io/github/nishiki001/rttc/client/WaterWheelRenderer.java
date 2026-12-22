package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.kinetic.WaterWheelBlock;
import io.github.nishiki001.rttc.content.kinetic.WaterWheelBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.model.data.ModelData;

/** Draws the turning part of the water wheel; the axle is an ordinary block model. */
public final class WaterWheelRenderer implements BlockEntityRenderer<WaterWheelBlockEntity> {
    /** Modelled around the X axis. */
    static final ModelResourceLocation WHEEL = ModelResourceLocation.standalone(RTTC.id("block/water_wheel_rotor"));
    private final BlockRenderDispatcher blocks;

    public WaterWheelRenderer(BlockEntityRendererProvider.Context context) {
        this.blocks = context.getBlockRenderDispatcher();
    }

    @Override
    public void render(WaterWheelBlockEntity wheel, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        if (wheel.getBlockState().getValue(WaterWheelBlock.AXIS) == Direction.Axis.Z) {
            pose.mulPose(Axis.YP.rotationDegrees(-90)); // X becomes Z
        }
        pose.mulPose(Axis.XP.rotationDegrees(wheel.angle(partialTick)));
        pose.translate(-0.5, -0.5, -0.5);
        this.blocks.getModelRenderer().renderModel(pose.last(), buffers.getBuffer(Sheets.cutoutBlockSheet()), null,
                Minecraft.getInstance().getModelManager().getModel(WHEEL), 1, 1, 1, light, overlay, ModelData.EMPTY, RenderType.cutout());
        pose.popPose();
    }

    /** As big as three blocks, so seen from further away than a chest. */
    @Override
    public int getViewDistance() {
        return 128;
    }

    @Override
    public AABB getRenderBoundingBox(WaterWheelBlockEntity wheel) {
        return new AABB(wheel.getBlockPos()).inflate(1);
    }
}
