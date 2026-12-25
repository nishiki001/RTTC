package io.github.nishiki001.rttc.client;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.moon.AtmosphereSpireBlock;
import io.github.nishiki001.rttc.content.moon.AtmosphereSpireBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

/** The dome, faint enough to see the stars through it, and the light that runs up the mast into it. */
final class AtmosphereSpireRenderer implements BlockEntityRenderer<AtmosphereSpireBlockEntity> {
    private static final ResourceLocation TEXTURE = RTTC.id("textures/block/air_dome.png");
    /** A little more than half of it, because the ground isn't flat. */
    private static final int ROWS = 10, TILES = 3;
    private static final int COLOR = 0x48FFFFFF, BEAM = 0x9FE8FF, TURN = 600;

    AtmosphereSpireRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(AtmosphereSpireBlockEntity spire, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        float size = spire.size(partialTick);
        if (size <= 0) {
            return;
        }
        float time = spire.getLevel().getGameTime() % 72_000 + partialTick;
        Direction back = spire.getBlockState().getValue(AtmosphereSpireBlock.FACING).getOpposite();
        pose.pushPose();
        pose.translate(0.5 + AtmosphereSpireBlock.TO_MIDDLE * back.getStepX(), 0.5, 0.5 + AtmosphereSpireBlock.TO_MIDDLE * back.getStepZ());
        VertexConsumer glow = buffers.getBuffer(RenderType.lightning());
        Glow.column(1, AtmosphereSpireBlock.TOP, 0.8F + 0.1F * Mth.sin(time * 0.15F), (int) (0x30 * size) << 24 | BEAM, pose, glow);
        Glow.column(AtmosphereSpireBlock.TOP, AtmosphereSpireBlockEntity.RADIUS * size, 0.25F, (int) (0x40 * size) << 24 | BEAM, pose, glow);
        Ball.draw(buffers.getBuffer(RenderType.entityTranslucentEmissive(TEXTURE)), pose.last(), AtmosphereSpireBlockEntity.RADIUS * size, ROWS, TILES, time % TURN / TURN, COLOR);
        pose.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(AtmosphereSpireBlockEntity spire) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 256;
    }

    @Override
    public AABB getRenderBoundingBox(AtmosphereSpireBlockEntity spire) {
        return new AABB(spire.getBlockPos()).inflate(AtmosphereSpireBlockEntity.RADIUS + AtmosphereSpireBlock.TO_MIDDLE);
    }
}
