package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.nishiki001.rttc.content.laser.CoreLaserBlock;
import io.github.nishiki001.rttc.content.laser.CoreLaserBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BeaconRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.phys.AABB;

/** Vanilla's beam of a beacon, in the colour of its focus lens, from the lens down to where it ends. */
final class CoreLaserRenderer extends MovingPartRenderer<CoreLaserBlockEntity> {
    private static final int RED = 0xFFFF2A1A, DARK = 0xFF602080, DISTANCE = 256;
    private static final float THIN = 0.12F, GLOW = 0.2F;

    CoreLaserRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(CoreLaserBlockEntity laser, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        int lens = laser.getBlockPos().getY() + CoreLaserBlock.TO_LENS;
        if (!laser.getBlockState().getValue(CoreLaserBlock.LIT) || laser.bottom() >= lens) {
            return;
        }
        Direction back = facing(laser.getBlockState()).getOpposite();
        pose.pushPose();
        pose.translate(back.getStepX() * CoreLaserBlock.TO_BEAM, 0, back.getStepZ() * CoreLaserBlock.TO_BEAM);
        BeaconRenderer.renderBeaconBeam(pose, buffers, BeaconRenderer.BEAM_LOCATION, partialTick, 1, laser.getLevel().getGameTime(), laser.bottom() - laser.getBlockPos().getY(),
                lens - laser.bottom() + 1, colour(laser.colour()), THIN, GLOW);
        pose.popPose();
    }

    /** Black light would be nothing at all, so it is a deep violet. */
    private static int colour(DyeColor colour) {
        return colour == DyeColor.RED ? RED : colour == DyeColor.BLACK ? DARK : colour.getTextureDiffuseColor();
    }

    @Override
    public boolean shouldRenderOffScreen(CoreLaserBlockEntity laser) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return DISTANCE;
    }

    @Override
    public AABB getRenderBoundingBox(CoreLaserBlockEntity laser) {
        return AABB.INFINITE;
    }
}
