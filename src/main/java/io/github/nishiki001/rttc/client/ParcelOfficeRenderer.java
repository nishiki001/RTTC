package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.nishiki001.rttc.content.parcel.ParcelOfficeBlock;
import io.github.nishiki001.rttc.content.parcel.ParcelOfficeBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.item.ItemStack;

/** What is wanted, and how many are still missing. */
final class ParcelOfficeRenderer implements BlockEntityRenderer<ParcelOfficeBlockEntity> {
    private static final int INK = 0xFF3A2A18;
    private final ItemLabel label;

    ParcelOfficeRenderer(BlockEntityRendererProvider.Context context) {
        this.label = new ItemLabel(context);
    }

    @Override
    public int getViewDistance() {
        return ItemLabel.NEAR;
    }

    @Override
    public void render(ParcelOfficeBlockEntity office, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (office.wanted() != null) {
            this.label.draw(office, office.getBlockState().getValue(ParcelOfficeBlock.FACING), new ItemStack(office.wanted()), Integer.toString(office.missing()), INK, pose, buffers);
        }
    }
}
