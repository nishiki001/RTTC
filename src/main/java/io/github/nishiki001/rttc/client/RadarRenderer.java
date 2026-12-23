package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.content.defence.RadarBlock;
import io.github.nishiki001.rttc.content.defence.RadarBlockEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

/** A beam that turns, and dots that light up when it passes. Up on the screen is straight ahead. */
final class RadarRenderer implements BlockEntityRenderer<RadarBlockEntity> {
    private static final int BEAM = 0xFF63F35B, MONSTER = 0xFFFF4A32, PLAYER = 0xFFE8FFE0;
    /** From the middle of the block to just in front of the screen, and half of the screen. */
    private static final float SCREEN = -0.503F, HALF = 0.36F;
    private static final float DOT = 0.02F, BEAM_WIDTH = 0.012F, LAYER = 0.001F;
    /** Degrees in a tick. */
    private static final float SPEED = 6;
    private static final int DISTANCE = 32;

    RadarRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(RadarBlockEntity radar, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (!radar.isRunning()) {
            return;
        }
        Direction facing = radar.getBlockState().getValue(RadarBlock.FACING), ahead = facing.getOpposite(), right = ahead.getClockWise();
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(180 - facing.toYRot()));
        pose.translate(0, 0, SCREEN);
        pose.scale(-1, 1, 1); // so that x goes to the right for whoever looks at it
        VertexConsumer quads = buffers.getBuffer(RenderType.textBackground());
        float beam = (radar.getLevel().getGameTime() % 360 + partialTick) * SPEED % 360;
        byte[] dots = radar.dots();
        for (int i = 0; i + 2 < dots.length; i += RadarBlockEntity.NUMBERS) {
            float x = (dots[i] * right.getStepX() + dots[i + 1] * right.getStepZ()) * HALF / RadarBlockEntity.RANGE;
            float y = (dots[i] * ahead.getStepX() + dots[i + 1] * ahead.getStepZ()) * HALF / RadarBlockEntity.RANGE;
            float since = Mth.positiveModulo(beam - (float) Math.toDegrees(Mth.atan2(x, y)), 360) / 360;
            quad(quads, pose.last().pose(), x - DOT, y - DOT, x + DOT, y + DOT, fade(dots[i + 2] == 1 ? MONSTER : PLAYER, 1 - 0.65F * since));
        }
        pose.translate(0, 0, LAYER);
        pose.mulPose(Axis.ZP.rotationDegrees(-beam));
        quad(quads, pose.last().pose(), -BEAM_WIDTH / 2, 0, BEAM_WIDTH / 2, HALF, BEAM);
        pose.popPose();
    }

    private static int fade(int colour, float light) {
        return FastColor.ARGB32.color(255, (int) (FastColor.ARGB32.red(colour) * light), (int) (FastColor.ARGB32.green(colour) * light), (int) (FastColor.ARGB32.blue(colour) * light));
    }

    /** Mirrored, so the corners go round the other way. */
    private static void quad(VertexConsumer quads, Matrix4f pose, float left, float bottom, float right, float top, int colour) {
        quads.addVertex(pose, left, bottom, 0).setColor(colour).setLight(LightTexture.FULL_BRIGHT);
        quads.addVertex(pose, right, bottom, 0).setColor(colour).setLight(LightTexture.FULL_BRIGHT);
        quads.addVertex(pose, right, top, 0).setColor(colour).setLight(LightTexture.FULL_BRIGHT);
        quads.addVertex(pose, left, top, 0).setColor(colour).setLight(LightTexture.FULL_BRIGHT);
    }

    @Override
    public int getViewDistance() {
        return DISTANCE;
    }
}
