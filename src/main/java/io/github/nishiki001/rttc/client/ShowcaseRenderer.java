package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.content.factory.ShowcaseBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;

final class ShowcaseRenderer implements BlockEntityRenderer<ShowcaseBlockEntity> {
    private static final int TURN = 180; // ticks
    private final ItemRenderer items;
    private final double height;

    ShowcaseRenderer(BlockEntityRendererProvider.Context context, double height) {
        this.height = height;
        this.items = context.getItemRenderer();
    }

    @Override
    public void render(ShowcaseBlockEntity showcase, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (showcase.shown().isEmpty()) {
            return;
        }
        pose.pushPose();
        pose.translate(0.5, this.height, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees((showcase.getLevel().getGameTime() % TURN + partialTick) * 360 / TURN));
        pose.scale(1.2F, 1.2F, 1.2F);
        this.items.renderStatic(showcase.shown(), ItemDisplayContext.GROUND, light, OverlayTexture.NO_OVERLAY, pose, buffers, showcase.getLevel(), 0);
        pose.popPose();
    }
}
