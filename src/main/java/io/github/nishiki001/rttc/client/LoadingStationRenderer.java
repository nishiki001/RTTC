package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.rail.LoadingStationBlock;
import io.github.nishiki001.rttc.content.rail.LoadingStationBlockEntity;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;

/** The arm that comes down onto the carts. */
final class LoadingStationRenderer extends MovingPartRenderer<LoadingStationBlockEntity> {
    static final ModelResourceLocation PIPE = ModelResourceLocation.standalone(RTTC.id("block/loading_station_pipe"));
    static final ModelResourceLocation NOZZLE = ModelResourceLocation.standalone(RTTC.id("block/loading_station_nozzle"));
    /** Above the controller's floor: the bottom of the beam, and of the nozzle when it is up and down. */
    private static final float BEAM = 3, UP = 2.6F, DOWN = 1.4F;

    LoadingStationRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(LoadingStationBlockEntity station, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        Direction back = facing(station.getBlockState()).getOpposite();
        int far = LoadingStationBlock.TO_RAILS;
        float bottom = UP + (DOWN - UP) * station.arm(partialTick), length = BEAM - bottom;
        int there = LevelRenderer.getLightColor(station.getLevel(), station.getBlockPos().relative(back, far).above(2));
        pose.pushPose();
        pose.translate(0.5 + far * back.getStepX(), bottom, 0.5 + far * back.getStepZ());
        pose.pushPose();
        pose.translate(0, 0.5, 0);
        draw(NOZZLE, pose, buffers, there, overlay);
        pose.popPose();
        pose.scale(1, length, 1);
        pose.translate(0, 0.5, 0);
        draw(PIPE, pose, buffers, there, overlay);
        pose.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(LoadingStationBlockEntity station) {
        return new AABB(station.getBlockPos()).expandTowards(0, 3, 0).inflate(LoadingStationBlock.TO_RAILS, 0, LoadingStationBlock.TO_RAILS);
    }
}
