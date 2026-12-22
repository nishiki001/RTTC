package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.kinetic.BellowsBlock;
import io.github.nishiki001.rttc.content.kinetic.BellowsBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.neoforged.neoforge.client.model.data.ModelData;

/** The upper board goes up and down, and the leather below it stretches. */
public final class BellowsRenderer implements BlockEntityRenderer<BellowsBlockEntity> {
    /** One pixel high, from the ground up. */
    static final ModelResourceLocation LEATHER = ModelResourceLocation.standalone(RTTC.id("block/bellows_leather"));
    /** Lies on the ground. */
    static final ModelResourceLocation BOARD = ModelResourceLocation.standalone(RTTC.id("block/bellows_board"));
    /** The leather's height in pixels, on top of the lower board. */
    private static final float BASE = 2, SHUT = 4, OPEN = 10;
    private final BlockRenderDispatcher blocks;

    public BellowsRenderer(BlockEntityRendererProvider.Context context) {
        this.blocks = context.getBlockRenderDispatcher();
    }

    @Override
    public void render(BellowsBlockEntity bellows, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        float height = SHUT + (OPEN - SHUT) * bellows.open(partialTick);
        VertexConsumer buffer = buffers.getBuffer(Sheets.cutoutBlockSheet());
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(180 - bellows.getBlockState().getValue(BellowsBlock.FACING).toYRot()));
        pose.translate(-0.5, BASE / 16, -0.5);
        pose.pushPose();
        pose.scale(1, height, 1);
        draw(LEATHER, pose, buffer, light, overlay);
        pose.popPose();
        pose.translate(0, height / 16, 0);
        draw(BOARD, pose, buffer, light, overlay);
        pose.popPose();
    }

    @Override
    public int getViewDistance() {
        return 128;
    }

    private void draw(ModelResourceLocation model, PoseStack pose, VertexConsumer buffer, int light, int overlay) {
        this.blocks.getModelRenderer().renderModel(pose.last(), buffer, null, Minecraft.getInstance().getModelManager().getModel(model), 1, 1, 1,
                light, overlay, ModelData.EMPTY, RenderType.cutout());
    }
}
