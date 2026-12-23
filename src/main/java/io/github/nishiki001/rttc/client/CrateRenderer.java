package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.content.storage.CrateBlock;
import io.github.nishiki001.rttc.content.storage.CrateBlockEntity;
import io.github.nishiki001.rttc.content.storage.CrateContent;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;

/** What is in a crate, flat on its front, and how many. The number is golden if the crate is locked. */
public final class CrateRenderer implements BlockEntityRenderer<CrateBlockEntity> {
    private static final float ABOVE = 0.502F, FLAT = 0.002F, ITEM = 0.5F, ITEM_Y = 0.09F, TEXT = 1 / 64F, TEXT_Y = -0.25F;
    private static final int WHITE = 0xFFFFFFFF, GOLD = 0xFFFFD23E, NEAR = 32;
    private final ItemRenderer items;
    private final Font font;

    public CrateRenderer(BlockEntityRendererProvider.Context context) {
        this.items = context.getItemRenderer();
        this.font = context.getFont();
    }

    @Override
    public int getViewDistance() {
        return NEAR;
    }

    @Override
    public void render(CrateBlockEntity crate, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        CrateContent content = crate.content();
        if (content.isEmpty() || !(crate.getBlockState().getBlock() instanceof CrateBlock)) {
            return;
        }
        Direction front = crate.getBlockState().getValue(CrateBlock.FACING);
        int glow = LevelRenderer.getLightColor(crate.getLevel(), crate.getBlockPos().relative(front)); // inside the crate it is dark
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(-front.toYRot()));
        pose.translate(0, 0, ABOVE);
        pose.pushPose();
        pose.translate(0, ITEM_Y, 0);
        pose.scale(ITEM, ITEM, FLAT);
        this.items.renderStatic(content.kind(), ItemDisplayContext.GUI, glow, OverlayTexture.NO_OVERLAY, pose, buffers, crate.getLevel(), 0);
        pose.popPose();
        String count = Integer.toString(content.count());
        pose.translate(0, TEXT_Y, 0);
        pose.scale(TEXT, -TEXT, TEXT);
        this.font.drawInBatch(count, -this.font.width(count) / 2F, 0, content.locked() ? GOLD : WHITE, false, pose.last().pose(), buffers, Font.DisplayMode.POLYGON_OFFSET, 0, glow);
        pose.popPose();
    }
}
