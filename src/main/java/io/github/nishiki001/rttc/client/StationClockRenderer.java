package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.content.gauge.StationClockBlock;
import io.github.nishiki001.rttc.content.gauge.StationClockBlockEntity;
import io.github.nishiki001.rttc.machine.HangingBlock;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;

/** The hands of a small clock, or those of a big one, which its middle block draws. */
final class StationClockRenderer implements BlockEntityRenderer<StationClockBlockEntity> {
    private static final int COLOUR = 0xFF1C1C1C;
    /** From the middle of the block to just in front of the dial, and between the hands. */
    private static final float DIAL = -0.374F, LAYER = 0.003F;
    private static final float HOUR_LENGTH = 0.2F, HOUR_WIDTH = 0.07F, MINUTE_LENGTH = 0.31F, MINUTE_WIDTH = 0.045F, TAIL = 0.05F;
    private static final int BIG = 3, DISTANCE = 128;

    StationClockRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(StationClockBlockEntity clock, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        int part = clock.getBlockState().getValue(StationClockBlock.PART);
        if (part != StationClockBlock.SMALL && part != StationClockBlock.MIDDLE) {
            return;
        }
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(-clock.getBlockState().getValue(HangingBlock.FACING).toYRot()));
        pose.translate(0, 0, DIAL);
        if (part == StationClockBlock.MIDDLE) {
            pose.scale(BIG, BIG, 1);
        }
        hands(clock.getLevel(), pose, buffers, light);
        pose.popPose();
    }

    /** Around 0, for somebody who looks north. */
    static void hands(Level level, PoseStack pose, MultiBufferSource buffers, int light) {
        float hours = StationClockBlock.hours(level.getDayTime());
        VertexConsumer quads = buffers.getBuffer(RenderType.textBackground());
        hand(quads, pose, hours * 360 / 12, HOUR_LENGTH, HOUR_WIDTH, light);
        pose.translate(0, 0, LAYER);
        hand(quads, pose, hours % 1 * 360, MINUTE_LENGTH, MINUTE_WIDTH, light);
    }

    private static void hand(VertexConsumer quads, PoseStack pose, float degrees, float length, float width, int light) {
        pose.pushPose();
        pose.mulPose(Axis.ZP.rotationDegrees(-degrees));
        Matrix4f matrix = pose.last().pose();
        float side = width / 2;
        quads.addVertex(matrix, -side, -TAIL, 0).setColor(COLOUR).setLight(light);
        quads.addVertex(matrix, side, -TAIL, 0).setColor(COLOUR).setLight(light);
        quads.addVertex(matrix, side, length, 0).setColor(COLOUR).setLight(light);
        quads.addVertex(matrix, -side, length, 0).setColor(COLOUR).setLight(light);
        pose.popPose();
    }

    @Override
    public int getViewDistance() {
        return DISTANCE;
    }

    @Override
    public AABB getRenderBoundingBox(StationClockBlockEntity clock) {
        return new AABB(clock.getBlockPos()).inflate(1);
    }
}
