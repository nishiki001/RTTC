package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.nishiki001.rttc.content.storage.CrateBlock;
import io.github.nishiki001.rttc.content.storage.CrateBlockEntity;
import io.github.nishiki001.rttc.content.storage.CrateContent;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/** What is in a crate, flat on its front, and how many. The number is golden if the crate is locked, and red if it burns what is too much. */
public final class CrateRenderer implements BlockEntityRenderer<CrateBlockEntity> {
    private static final int WHITE = 0xFFFFFFFF, GOLD = 0xFFFFD23E, RED = 0xFFFF5B3A;
    private final ItemLabel label;

    public CrateRenderer(BlockEntityRendererProvider.Context context) {
        this.label = new ItemLabel(context);
    }

    @Override
    public int getViewDistance() {
        return ItemLabel.NEAR;
    }

    @Override
    public void render(CrateBlockEntity crate, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        CrateContent content = crate.content();
        if (!content.isEmpty() && crate.getBlockState().getBlock() instanceof CrateBlock) {
            this.label.draw(crate, crate.getBlockState().getValue(CrateBlock.FACING), content.kind(), Integer.toString(content.count()), switch (content.mode()) {
                case CONTENT -> WHITE;
                case LOCKED -> GOLD;
                case BURNS -> RED;
            }, pose, buffers);
        }
    }
}
