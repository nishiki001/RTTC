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
import net.minecraft.world.phys.AABB;

/** What is wanted, on the wall behind the counter, each on a block of its own: from the left to the right, the first two at the top. */
final class ExportDepotRenderer implements BlockEntityRenderer<ExportDepotBlockEntity> {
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
            int across = i % 2 * 2 - 1, up = 2 - i / 2, missing = lines.get(i).shownMissing();
            pose.pushPose();
            pose.translate(-front.getStepX() * ExportDepotBlock.TO_WALL + right.getStepX() * across, up, -front.getStepZ() * ExportDepotBlock.TO_WALL + right.getStepZ() * across);
            this.label.draw(depot, front, lines.get(i).icon(), missing == 0 ? "OK" : Integer.toString(missing), missing == 0 ? DONE : CHALK, pose, buffers);
            pose.popPose();
        }
    }

    @Override
    public int getViewDistance() {
        return ItemLabel.NEAR;
    }

    @Override
    public AABB getRenderBoundingBox(ExportDepotBlockEntity depot) {
        return new AABB(depot.getBlockPos()).inflate(ExportDepotBlock.TO_WALL);
    }
}
