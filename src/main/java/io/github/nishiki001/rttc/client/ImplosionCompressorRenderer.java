package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.nishiki001.rttc.content.electric.ImplosionCompressorBlock;
import io.github.nishiki001.rttc.content.electric.ImplosionCompressorBlockEntity;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/** The TNT behind the windows, while it works. */
final class ImplosionCompressorRenderer extends MovingPartRenderer<ImplosionCompressorBlockEntity> {
    private static final float SIZE = 0.75F;

    ImplosionCompressorRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(ImplosionCompressorBlockEntity compressor, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (!compressor.getBlockState().getValue(ImplosionCompressorBlock.LIT)) {
            return;
        }
        pose.pushPose();
        toFront(facing(compressor.getBlockState()), pose);
        pose.translate(0, 0.5, 1); // on the floor of the chamber
        pose.scale(SIZE, SIZE, SIZE);
        pose.translate(-0.5, 0, -0.5);
        int inside = LevelRenderer.getLightColor(compressor.getLevel(), compressor.getBlockPos().relative(facing(compressor.getBlockState()).getOpposite()).above());
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(ModBlocks.INDUSTRIAL_TNT.get().defaultBlockState(), pose, buffers, inside, overlay);
        pose.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(ImplosionCompressorBlockEntity compressor) {
        return new AABB(compressor.getBlockPos()).inflate(2);
    }
}
