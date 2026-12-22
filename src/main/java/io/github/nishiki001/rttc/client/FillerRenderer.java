package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.nishiki001.rttc.content.electric.FillerBlockEntity;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** A yellow box around what it is going to change, until it is done. */
final class FillerRenderer implements BlockEntityRenderer<FillerBlockEntity> {
    FillerRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(FillerBlockEntity filler, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        BoundingBox area = filler.area();
        if (area != null && !filler.isDone()) {
            BlockPos at = filler.getBlockPos();
            LevelRenderer.renderLineBox(pose, buffers.getBuffer(RenderType.lines()), AABB.of(area).move(-at.getX(), -at.getY(), -at.getZ()), 1, 0.8F, 0.1F, 1);
        }
    }

    @Override
    public boolean shouldRenderOffScreen(FillerBlockEntity filler) {
        return true;
    }

    @Override
    public boolean shouldRender(FillerBlockEntity filler, Vec3 camera) {
        return Vec3.atCenterOf(filler.getBlockPos()).multiply(1, 0, 1).closerThan(camera.multiply(1, 0, 1), getViewDistance());
    }

    @Override
    public AABB getRenderBoundingBox(FillerBlockEntity filler) {
        AABB block = new AABB(filler.getBlockPos());
        return filler.area() == null ? block : block.minmax(AABB.of(filler.area()));
    }
}
