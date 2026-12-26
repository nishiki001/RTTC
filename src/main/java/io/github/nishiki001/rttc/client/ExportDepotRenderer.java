package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.nishiki001.rttc.content.export.ExportDepotBlock;
import io.github.nishiki001.rttc.content.export.ExportDepotBlockEntity;
import io.github.nishiki001.rttc.content.export.ExportLine;
import java.util.List;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;

/** What is wanted, on the board at its front: from the left to the right, the first two at the top. */
final class ExportDepotRenderer implements BlockEntityRenderer<ExportDepotBlockEntity> {
    private static final float SIZE = 0.44F, APART = 0.21F;
    private static final int CHALK = 0xFFFFFFFF, DONE = 0xFF80FF60;
    private final ItemLabel label;

    ExportDepotRenderer(BlockEntityRendererProvider.Context context) {
        this.label = new ItemLabel(context);
    }

    @Override
    public void render(ExportDepotBlockEntity depot, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        Direction front = depot.getBlockState().getValue(ExportDepotBlock.FACING), right = front.getCounterClockWise();
        List<ExportLine> lines = depot.lines();
        for (int i = 0; i < lines.size(); i++) {
            int missing = lines.get(i).shownMissing();
            float across = (i % 2 * 2 - 1) * APART, up = lines.size() <= 2 ? 0 : (1 - i / 2 * 2) * APART, out = (1 - SIZE) / 2; // a smaller block that touches the front
            pose.pushPose();
            pose.translate(0.5F + front.getStepX() * out + right.getStepX() * across, 0.5F + up, 0.5F + front.getStepZ() * out + right.getStepZ() * across);
            pose.scale(SIZE, SIZE, SIZE);
            pose.translate(-0.5F, -0.5F, -0.5F);
            this.label.draw(depot, front, lines.get(i).icon(), missing == 0 ? "OK" : Integer.toString(missing), missing == 0 ? DONE : CHALK, pose, buffers);
            pose.popPose();
        }
    }

    @Override
    public int getViewDistance() {
        return ItemLabel.NEAR;
    }
}
