package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.comfort.WindChimesBlock;
import io.github.nishiki001.rttc.content.comfort.WindChimesBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.util.Mth;

/** The pipes, each of which swings by itself. */
final class WindChimesRenderer extends MovingPartRenderer<WindChimesBlockEntity> {
    static final ModelResourceLocation PIPE = ModelResourceLocation.standalone(RTTC.id("block/wind_chimes_pipe"));
    private static final int PIPES = 6;
    /** In blocks: from the middle of the block out to the pipes, and up to where they hang. */
    private static final float OUT = 2.6F / 16, UP = 6 / 16F;
    /** In degrees, for a wind of 1. */
    private static final float SWING = 5;
    /** How much shorter each is than the one before. */
    private static final float SHORTER = 0.09F;

    WindChimesRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(WindChimesBlockEntity chimes, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        float wind = (float) WindChimesBlock.wind(chimes.getLevel(), chimes.getBlockPos());
        float time = Math.floorMod(chimes.getLevel().getGameTime() + chimes.getBlockPos().asLong() % 1000, 24000L) + partialTick;
        for (int i = 0; i < PIPES; i++) {
            pose.pushPose();
            pose.translate(0.5, 0.5 + UP, 0.5);
            pose.mulPose(Axis.YP.rotationDegrees(360F * i / PIPES));
            pose.translate(0, 0, OUT);
            pose.mulPose(Axis.XP.rotationDegrees(SWING * wind * (Mth.sin(time * 0.13F + i * 2.1F) + 0.4F * Mth.sin(time * 0.31F + i))));
            pose.mulPose(Axis.ZP.rotationDegrees(SWING * wind * Mth.sin(time * 0.11F + i * 1.3F)));
            pose.scale(1, 1 - SHORTER * i, 1);
            pose.translate(0, -UP, 0);
            draw(PIPE, pose, buffers, light, overlay);
            pose.popPose();
        }
    }
}
