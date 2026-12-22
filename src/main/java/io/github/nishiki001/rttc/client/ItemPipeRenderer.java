package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.nishiki001.rttc.content.pipe.ItemPipeBlockEntity;
import io.github.nishiki001.rttc.content.pipe.PipeItem;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;

/** The items on their way through a pipe. */
public final class ItemPipeRenderer implements BlockEntityRenderer<ItemPipeBlockEntity> {
    private static final float SCALE = 0.5F;
    private final ItemRenderer items;

    public ItemPipeRenderer(BlockEntityRendererProvider.Context context) {
        this.items = context.getItemRenderer();
    }

    @Override
    public void render(ItemPipeBlockEntity pipe, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        int speed = pipe.speed();
        for (PipeItem item : pipe.items()) {
            Direction side = item.side();
            float distance = 0.5F * item.distance(speed, partialTick);
            pose.pushPose();
            pose.translate(0.5F + side.getStepX() * distance, 0.5F + side.getStepY() * distance, 0.5F + side.getStepZ() * distance);
            pose.scale(SCALE, SCALE, SCALE);
            this.items.renderStatic(item.stack(), ItemDisplayContext.FIXED, light, overlay, pose, buffers, pipe.getLevel(), 0);
            pose.popPose();
        }
    }
}
