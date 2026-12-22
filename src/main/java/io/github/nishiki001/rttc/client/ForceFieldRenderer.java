package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.field.ForceFields;
import io.github.nishiki001.rttc.content.field.ProjectorBlockEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;

/** A ball of thin blue lines around the projector, which one can see through. */
final class ForceFieldRenderer implements BlockEntityRenderer<ProjectorBlockEntity> {
    private static final ResourceLocation TEXTURE = RTTC.id("textures/block/force_field.png");
    private static final int AROUND = 32, UP = 16, TILES = 2;
    private static final int COLOR = 0x70FFFFFF;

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
        for (int row = 0; row < UP; row++) {
            for (int column = 0; column < AROUND; column++) {
                corner(buffer, pose.last(), radius, column, row, shift);
                corner(buffer, pose.last(), radius, column + 1, row, shift);
                corner(buffer, pose.last(), radius, column + 1, row + 1, shift);
                corner(buffer, pose.last(), radius, column, row + 1, shift);
            }
        }
        pose.popPose();
    }

    private static void corner(VertexConsumer buffer, PoseStack.Pose pose, float radius, int column, int row, float shift) {
        double around = 2 * Math.PI * column / AROUND, up = Math.PI * row / UP;
        float x = (float) (Math.sin(up) * Math.cos(around)), y = (float) Math.cos(up), z = (float) (Math.sin(up) * Math.sin(around));
        buffer.addVertex(pose, radius * x, radius * y, radius * z).setColor(COLOR).setUv(column * TILES, row * TILES + shift)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0, 1, 0);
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
