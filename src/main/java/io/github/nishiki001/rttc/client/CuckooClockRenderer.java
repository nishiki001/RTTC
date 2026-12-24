package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.gauge.CuckooClockBlockEntity;
import io.github.nishiki001.rttc.machine.HangingBlock;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.util.Mth;

/** The hands and the pendulum. */
final class CuckooClockRenderer extends MovingPartRenderer<CuckooClockBlockEntity> {
    static final ModelResourceLocation PENDULUM = ModelResourceLocation.standalone(RTTC.id("block/cuckoo_clock_pendulum"));
    /** In blocks from the middle: of the dial's middle and its front, and of what the pendulum hangs on. */
    private static final float DIAL = -0.5F / 16, FRONT = 1.45F / 16, HOOK = -3.5F / 16;
    /** Of the hands, next to those of a station clock. */
    private static final float SIZE = 0.5F;
    private static final float WIDE = 14;
    /** Ticks for there and back. */
    private static final int PERIOD = 40;

    CuckooClockRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(CuckooClockBlockEntity clock, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        toFront(clock.getBlockState().getValue(HangingBlock.FACING), pose);
        pose.pushPose();
        pose.translate(0, HOOK, 0);
        pose.mulPose(Axis.ZP.rotationDegrees(WIDE * Mth.sin((clock.getLevel().getGameTime() % PERIOD + partialTick) * Mth.TWO_PI / PERIOD)));
        pose.translate(0, -HOOK, 0);
        draw(PENDULUM, pose, buffers, light, overlay);
        pose.popPose();
        pose.translate(0, DIAL, FRONT);
        pose.mulPose(Axis.YP.rotationDegrees(180)); // the hands look south
        pose.scale(SIZE, SIZE, 1);
        StationClockRenderer.hands(clock.getLevel(), pose, buffers, light);
        pose.popPose();
    }
}
