package io.github.nishiki001.rttc.client;

import io.github.nishiki001.rttc.content.ion.InductionSpireBlock;
import io.github.nishiki001.rttc.content.ion.InductionSpireBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Arcs from the crystal to the ring while it charges itself, and up into the air while it charges somebody. */
final class InductionSpireRenderer implements BlockEntityRenderer<InductionSpireBlockEntity> {
    private static final int CORE = 0xE0F8F0FF, AROUND = 0x60A050FF, FLICKER = 3, ARCS = 3, BENDS = 6;
    private static final double RIM = 2.4, FAR = 7;

    InductionSpireRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(InductionSpireBlockEntity spire, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        boolean lit = spire.getBlockState().getValue(InductionSpireBlock.LIT);
        if (!lit && !spire.gives()) {
            return;
        }
        Direction back = spire.getBlockState().getValue(InductionSpireBlock.FACING).getOpposite();
        RandomSource random = RandomSource.create(spire.getLevel().getGameTime() / FLICKER * 31 + spire.getBlockPos().asLong());
        VertexConsumer glow = buffers.getBuffer(RenderType.lightning());
        Vec3 crystal = new Vec3(0, InductionSpireBlock.TOP, 0);
        pose.pushPose();
        pose.translate(0.5 + InductionSpireBlock.TO_MIDDLE * back.getStepX(), 0.5, 0.5 + InductionSpireBlock.TO_MIDDLE * back.getStepZ());
        for (int i = 0; i < ARCS; i++) {
            Vec3 out = new Vec3(1, 0, 0).yRot(random.nextFloat() * Mth.TWO_PI);
            Glow.arc(crystal, out.scale(RIM).add(0, InductionSpireBlock.RING + 0.5, 0), BENDS, 0.25, CORE, AROUND, random, pose, glow);
            if (spire.gives()) {
                Glow.arc(crystal.add(0, 0.5, 0), out.scale(FAR).add(0, InductionSpireBlock.TOP + 1 + 4 * random.nextDouble(), 0), 2 * BENDS, 0.5, CORE, AROUND, random, pose, glow);
            }
        }
        pose.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(InductionSpireBlockEntity spire) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 128;
    }

    @Override
    public AABB getRenderBoundingBox(InductionSpireBlockEntity spire) {
        return new AABB(spire.getBlockPos()).inflate(FAR + InductionSpireBlock.TO_MIDDLE, InductionSpireBlock.TOP + FAR, FAR + InductionSpireBlock.TO_MIDDLE);
    }
}
