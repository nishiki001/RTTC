package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.nishiki001.rttc.content.cannon.SupplyCannonBlock;
import io.github.nishiki001.rttc.content.cannon.SupplyCannonBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

/** Rings of light climb around the coils while it is ready, and a shot is a bolt from the muzzle into the sky. */
final class SupplyCannonRenderer extends MovingPartRenderer<SupplyCannonBlockEntity> {
    private static final int RING = 0x7060C8FF, HALO = 0x2860C8FF, BOLT = 0xF0F0FFFF, BLAST = 0x8060C8FF, DISTANCE = 256;
    /** Of the rings: where they begin and end, how long one takes, and how many there are. */
    private static final float BOTTOM = 3, TOP = 8, CLIMB = 50, HEIGHT = 0.12F, WIDE = 1.56F;
    private static final int RINGS = 4;
    /** Of a shot, in blocks: how long it is, and how far it gets. */
    private static final float LENGTH = 40, FAR = 300;

    SupplyCannonRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(SupplyCannonBlockEntity cannon, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        boolean lit = cannon.getBlockState().getValue(SupplyCannonBlock.LIT);
        float shot = cannon.sinceShot(partialTick) / SupplyCannonBlockEntity.FLASH;
        if (!lit && shot >= 1) {
            return;
        }
        Direction back = facing(cannon.getBlockState()).getOpposite();
        VertexConsumer glow = buffers.getBuffer(RenderType.lightning());
        pose.pushPose();
        pose.translate(0.5 + back.getStepX() * SupplyCannonBlock.RADIUS, 0, 0.5 + back.getStepZ() * SupplyCannonBlock.RADIUS);
        if (lit) {
            float time = Math.floorMod(cannon.getLevel().getGameTime(), 24000L) + partialTick;
            for (int i = 0; i < RINGS; i++) {
                float at = Mth.lerp((time / CLIMB + (float) i / RINGS) % 1, BOTTOM, TOP);
                Glow.column(at, at + HEIGHT, WIDE, RING, pose, glow);
                Glow.column(at - HEIGHT, at + 2 * HEIGHT, WIDE + 0.06F, HALO, pose, glow);
            }
        }
        if (shot < 1) {
            float bottom = SupplyCannonBlock.MUZZLE + shot * FAR, thin = 1 - shot;
            Glow.column(Math.max(SupplyCannonBlock.MUZZLE, bottom - LENGTH), bottom + LENGTH, 0.3F, BOLT, pose, glow);
            Glow.column(SupplyCannonBlock.MUZZLE, bottom + LENGTH, 0.8F * thin, BLAST, pose, glow);
            Glow.column(SupplyCannonBlock.MUZZLE, SupplyCannonBlock.MUZZLE + 0.4F, 0.5F + 5 * shot, (int) (0x90 * thin) << 24 | BLAST & 0xFFFFFF, pose, glow);
        }
        pose.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(SupplyCannonBlockEntity cannon) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return DISTANCE;
    }

    @Override
    public AABB getRenderBoundingBox(SupplyCannonBlockEntity cannon) {
        return AABB.INFINITE;
    }
}
