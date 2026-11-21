package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.nishiki001.rttc.content.stoneage.WorkStumpBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Draws the log lying on top of a work stump, 3/4 size, along the X axis. */
public class WorkStumpRenderer implements BlockEntityRenderer<WorkStumpBlockEntity> {
    private final BlockRenderDispatcher blocks;

    public WorkStumpRenderer(BlockEntityRendererProvider.Context context) {
        this.blocks = context.getBlockRenderDispatcher();
    }

    @Override
    public void render(WorkStumpBlockEntity stump, float partialTick, PoseStack pose, MultiBufferSource buffers,
                       int light, int overlay) {
        ItemStack log = stump.getLog();
        if (log.isEmpty() || !(log.getItem() instanceof BlockItem item)) {
            return;
        }
        BlockState state = item.getBlock().defaultBlockState();
        if (state.hasProperty(BlockStateProperties.AXIS)) {
            state = state.setValue(BlockStateProperties.AXIS, Direction.Axis.X);
        }
        pose.pushPose();
        pose.translate(0.125, 12 / 16.0, 0.125); // stump top is 12 px high
        pose.scale(0.75F, 0.75F, 0.75F);
        this.blocks.renderSingleBlock(state, pose, buffers, light, overlay);
        pose.popPose();
    }
}
