package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.content.collider.BlackHole;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

/** The item while it flies; then a black ball in a disc of light that turns, brighter towards the middle. */
final class BlackHoleRenderer extends ThrownItemRenderer<BlackHole> {
    private static final float BALL = 0.8F, INNER = 0.88F, OUTER = 2.8F;
    private static final int AROUND = 40, UP = 12, RINGS = 6;

    BlackHoleRenderer(EntityRendererProvider.Context context) {
        super(context, 1, true);
    }

    @Override
    public boolean shouldRender(BlackHole hole, Frustum frustum, double x, double y, double z) {
        return hole.isOpen() ? frustum.isVisible(hole.getBoundingBox().inflate(OUTER)) : super.shouldRender(hole, frustum, x, y, z);
    }

    @Override
    public void render(BlackHole hole, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        if (!hole.isOpen()) {
            super.render(hole, yaw, partialTick, pose, buffers, light);
            return;
        }
        float size = hole.size(partialTick), time = hole.tickCount + partialTick;
        pose.pushPose();
        pose.translate(0, hole.getBbHeight() / 2, 0);
        pose.scale(size, size, size);
        ball(pose.last().pose(), buffers.getBuffer(RenderType.debugQuads()));
        pose.mulPose(Axis.XP.rotationDegrees(18));
        pose.mulPose(Axis.ZP.rotationDegrees(8));
        disc(pose.last().pose(), buffers.getBuffer(RenderType.lightning()), time);
        pose.popPose();
    }

    private static void ball(Matrix4f matrix, VertexConsumer buffer) {
        for (int i = 0; i < AROUND / 2; i++) {
            for (int j = 0; j < UP; j++) {
                for (int[] corner : new int[][] {{i, j}, {i + 1, j}, {i + 1, j + 1}, {i, j + 1}}) {
                    float yaw = Mth.TWO_PI * corner[0] * 2 / AROUND, pitch = Mth.PI * corner[1] / UP, flat = Mth.sin(pitch) * BALL;
                    buffer.addVertex(matrix, Mth.cos(yaw) * flat, Mth.cos(pitch) * BALL, Mth.sin(yaw) * flat).setColor(0xFF000000);
                }
            }
        }
    }

    private static void disc(Matrix4f matrix, VertexConsumer buffer, float time) {
        for (int i = 0; i < AROUND; i++) {
            for (int ring = 0; ring < RINGS; ring++) {
                for (int side = 0; side < 2; side++) { // such light has only one
                    corner(buffer, matrix, i + side, ring, time);
                    corner(buffer, matrix, i + side, ring + 1, time);
                    corner(buffer, matrix, i + 1 - side, ring + 1, time);
                    corner(buffer, matrix, i + 1 - side, ring, time);
                }
            }
        }
    }

    private static void corner(VertexConsumer buffer, Matrix4f matrix, int segment, int ring, float time) {
        float around = Mth.TWO_PI * (segment % AROUND) / AROUND, far = (float) ring / RINGS, radius = Mth.lerp(far, INNER, OUTER);
        float arms = 0.6F + 0.4F * Mth.sin(3 * around + far * 6 - time * 0.45F), bright = (1 - far) * arms;
        buffer.addVertex(matrix, Mth.cos(around) * radius, 0, Mth.sin(around) * radius).setColor(1, 0.45F + 0.5F * bright, 0.1F + 0.75F * bright * bright, Math.min(1, 1.3F * (1 - far) * (0.35F + 0.65F * arms)));
    }
}
