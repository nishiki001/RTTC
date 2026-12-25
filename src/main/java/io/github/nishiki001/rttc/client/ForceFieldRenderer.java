package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.field.ForceFields;
import io.github.nishiki001.rttc.content.field.ProjectorBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;

/** A ball of thin blue lines around the projector, which one can see through. Red ones for a cage. */
final class ForceFieldRenderer implements BlockEntityRenderer<ProjectorBlockEntity> {
    private static final ResourceLocation TEXTURE = RTTC.id("textures/block/force_field.png");
    private static final int ROWS = 16, TILES = 2;
    private static final int COLOR = 0x70FFFFFF, CAGE = 0x90FF7030;

    ForceFieldRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(ProjectorBlockEntity projector, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        float radius = ForceFields.RADIUS * projector.size(partialTick);
        if (radius <= 0) {
            return;
        }
        float shift = (projector.getLevel().getGameTime() % 200 + partialTick) / 200;
        VertexConsumer buffer = buffers.getBuffer(RenderType.entityTranslucent(TEXTURE));
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        Ball.draw(buffer, pose.last(), radius, ROWS, TILES, shift, projector.isCage() ? CAGE : COLOR);
        pose.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(ProjectorBlockEntity projector) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 128;
    }

    @Override
    public AABB getRenderBoundingBox(ProjectorBlockEntity projector) {
        return new AABB(projector.getBlockPos()).inflate(ForceFields.RADIUS);
    }
}
