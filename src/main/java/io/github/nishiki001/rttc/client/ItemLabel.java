package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

/** An item with a line below it, flat on the front of a block. */
final class ItemLabel {
    /** From how far one can read it. */
    static final int NEAR = 32;
    private static final float ABOVE = 0.502F, FLAT = 0.002F, ITEM = 0.5F, ITEM_Y = 0.09F, TEXT = 1 / 64F, TEXT_Y = -0.25F;
    private final ItemRenderer items;
    private final Font font;

    ItemLabel(BlockEntityRendererProvider.Context context) {
        this.items = context.getItemRenderer();
        this.font = context.getFont();
    }

    void draw(BlockEntity block, Direction front, ItemStack stack, String text, int colour, PoseStack pose, MultiBufferSource buffers) {
        int light = LevelRenderer.getLightColor(block.getLevel(), block.getBlockPos().relative(front)); // inside the block it is dark
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(-front.toYRot()));
        pose.translate(0, 0, ABOVE);
        pose.pushPose();
        pose.translate(0, ITEM_Y, 0);
        pose.scale(ITEM, ITEM, FLAT);
        this.items.renderStatic(stack, ItemDisplayContext.GUI, light, OverlayTexture.NO_OVERLAY, pose, buffers, block.getLevel(), 0);
        pose.popPose();
        pose.translate(0, TEXT_Y, 0);
        pose.scale(TEXT, -TEXT, TEXT);
        this.font.drawInBatch(text, -this.font.width(text) / 2F, 0, colour, false, pose.last().pose(), buffers, Font.DisplayMode.POLYGON_OFFSET, 0, light);
        pose.popPose();
    }
}
