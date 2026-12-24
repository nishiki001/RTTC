package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.news.PrintingPressBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.ModelResourceLocation;

/** Two rollers that turn against each other, with the paper between them. */
final class PrintingPressRenderer extends MovingPartRenderer<PrintingPressBlockEntity> {
    static final ModelResourceLocation ROLLER = ModelResourceLocation.standalone(RTTC.id("block/printing_press_roller"));
    /** Above and below the paper, from the middle of the block. */
    private static final float UP = 5 / 16F, DOWN = -1 / 16F;

    PrintingPressRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(PrintingPressBlockEntity press, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        toFront(facing(press.getBlockState()), pose);
        for (int side = -1; side <= 1; side += 2) {
            pose.pushPose();
            pose.translate(0, side > 0 ? UP : DOWN, 0);
            pose.mulPose(Axis.XP.rotationDegrees(side * press.angle(partialTick)));
            draw(ROLLER, pose, buffers, light, overlay);
            pose.popPose();
        }
        pose.popPose();
    }
}
