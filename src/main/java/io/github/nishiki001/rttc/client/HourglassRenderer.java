package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.logic.HourglassBlock;
import io.github.nishiki001.rttc.content.logic.HourglassBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.util.Mth;

/** The sand sinks at the top and grows at the bottom. When somebody turns it, all of it goes round. */
final class HourglassRenderer extends MovingPartRenderer<HourglassBlockEntity> {
    static final ModelResourceLocation GLASS = ModelResourceLocation.standalone(RTTC.id("block/hourglass_glass"));
    static final ModelResourceLocation FOOT = ModelResourceLocation.standalone(RTTC.id("block/hourglass_foot")), FOOT_LIT = ModelResourceLocation.standalone(RTTC.id("block/hourglass_foot_on"));
    private static final int WHITE = 0xFFFFFF;
    /** In ticks. */
    private static final float TURNING = 10;
    /** In blocks: half a bulb's width inside, and from the middle to where its sand ends and begins. */
    private static final double HALF = 2.4 / 16, NEAR = 1 / 16.0, FAR = 5.4 / 16, STREAM = 0.3 / 16;

    HourglassRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(HourglassBlockEntity glass, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(180 - glass.getBlockState().getValue(HourglassBlock.FACING).toYRot()));
        draw(glass.getBlockState().getValue(HourglassBlock.LIT) ? FOOT_LIT : FOOT, pose, buffers, light, overlay);
        float turning = Math.min(1, glass.sinceTurned(partialTick) / TURNING);
        pose.mulPose(Axis.ZP.rotationDegrees(180 * (1 - Mth.sin(turning * Mth.HALF_PI))));
        TextureAtlasSprite sand = Cuboids.vanilla("sand");
        Cuboids draw = new Cuboids(buffers, pose, light);
        double top = glass.top(partialTick), high = FAR - NEAR;
        if (top > 0) {
            draw.box(sand, WHITE, -HALF, NEAR, -HALF, HALF, NEAR + high * top, HALF);
            draw.box(sand, WHITE, -STREAM, -FAR, -STREAM, STREAM, NEAR, STREAM);
        }
        if (top < 1) {
            draw.box(sand, WHITE, -HALF, -FAR, -HALF, HALF, -FAR + high * (1 - top), HALF);
        }
        draw(GLASS, pose, buffers, light, overlay);
        pose.popPose();
    }
}
