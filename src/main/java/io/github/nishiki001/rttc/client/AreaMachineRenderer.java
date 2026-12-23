package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.nishiki001.rttc.content.electric.AreaMachineBlockEntity;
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
final class AreaMachineRenderer implements BlockEntityRenderer<AreaMachineBlockEntity> {
    AreaMachineRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(AreaMachineBlockEntity machine, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        BoundingBox area = machine.area();
        if (area != null && !machine.isDone()) {
            BlockPos at = machine.getBlockPos();
            LevelRenderer.renderLineBox(pose, buffers.getBuffer(RenderType.lines()), AABB.of(area).move(-at.getX(), -at.getY(), -at.getZ()), 1, 0.8F, 0.1F, 1);
        }
    }

    @Override
    public boolean shouldRenderOffScreen(AreaMachineBlockEntity machine) {
        return true;
    }

    @Override
    public boolean shouldRender(AreaMachineBlockEntity machine, Vec3 camera) {
        return Vec3.atCenterOf(machine.getBlockPos()).multiply(1, 0, 1).closerThan(camera.multiply(1, 0, 1), getViewDistance());
    }

    @Override
    public AABB getRenderBoundingBox(AreaMachineBlockEntity machine) {
        AABB block = new AABB(machine.getBlockPos());
        return machine.area() == null ? block : block.minmax(AABB.of(machine.area()));
    }
}
