package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.content.teleport.WarpGateBlock;
import io.github.nishiki001.rttc.content.teleport.WarpGateBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/** What fills the ring while it is open: a sheet of light with ripples that run to its middle. */
final class WarpGateRenderer extends MovingPartRenderer<WarpGateBlockEntity> {
    private static final int SEGMENTS = 48, RINGS = 14, DISTANCE = 128;

    WarpGateRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(WarpGateBlockEntity gate, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (!gate.isOpen()) {
            return;
        }
        Direction facing = facing(gate.getBlockState());
        Vec3 middle = WarpGateBlock.middle(gate.getBlockPos(), facing).subtract(Vec3.atLowerCornerOf(gate.getBlockPos()));
        float time = Math.floorMod(gate.getLevel().getGameTime(), 24000L) + partialTick;
        pose.pushPose();
        pose.translate(middle.x, middle.y + WarpGateBlock.TO_MIDDLE, middle.z);
        pose.mulPose(Axis.YP.rotationDegrees(180 - facing.toYRot()));
        Matrix4f matrix = pose.last().pose();
        VertexConsumer buffer = buffers.getBuffer(RenderType.lightning());
        for (int i = 0; i < SEGMENTS; i++) {
            for (int ring = 0; ring < RINGS; ring++) {
                for (int side = 0; side < 2; side++) { // such light has only one
                    corner(buffer, matrix, i + side, ring, time);
                    corner(buffer, matrix, i + side, ring + 1, time);
                    corner(buffer, matrix, i + 1 - side, ring + 1, time);
                    corner(buffer, matrix, i + 1 - side, ring, time);
                }
            }
        }
        pose.popPose();
    }

    private static void corner(VertexConsumer buffer, Matrix4f matrix, int segment, int ring, float time) {
        float around = Mth.TWO_PI * (segment % SEGMENTS) / SEGMENTS, far = (float) ring / RINGS;
        float x = Mth.cos(around) * far * WarpGateBlock.RADIUS, y = Mth.sin(around) * far * WarpGateBlock.RADIUS;
        float wave = 0.5F + 0.3F * Mth.sin(far * 16 + time * 0.25F) + 0.2F * Mth.sin(5 * around - time * 0.07F + far * 7);
        float bright = Mth.clamp(wave * 0.7F + far * far * 0.35F, 0, 1);
        buffer.addVertex(matrix, x, Math.max(y, -WarpGateBlock.TO_MIDDLE), 0).setColor(0.1F + 0.55F * bright * bright, 0.35F + 0.6F * bright, 1, 0.55F + 0.35F * bright);
    }

    @Override
    public boolean shouldRenderOffScreen(WarpGateBlockEntity gate) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return DISTANCE;
    }

    @Override
    public AABB getRenderBoundingBox(WarpGateBlockEntity gate) {
        return new AABB(gate.getBlockPos()).inflate(12);
    }
}
