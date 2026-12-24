package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.nishiki001.rttc.content.elevator.SkyStationBlock;
import io.github.nishiki001.rttc.content.elevator.SkyStationBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BeaconRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;

/** The tunnel of a space elevator: vanilla's beam of a beacon as a bright thread, shells of its glow around that, and rings of light that race along it. */
final class SkyTunnelRenderer extends MovingPartRenderer<SkyStationBlockEntity> {
    private static final int CORE = 0xFFFFE6FF, PLASMA = 0xFFA030FF, RING = 0xFFF080FF, DISTANCE = 256;
    private static final float THREAD = 0.2F, HIDDEN = 0.15F, RING_GLOW = 1.4F;
    private static final float[] SHELLS = {0.4F, 0.65F, 0.9F, 1.1F, 1.3F};
    /** Blocks from one ring to the next and how far up they are drawn, and blocks a tick. */
    private static final int GAP = 12, RINGS = 12;
    private static final float SPEED = 1.5F;

    SkyTunnelRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(SkyStationBlockEntity station, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (!station.getBlockState().getValue(SkyStationBlock.LIT)) {
            return;
        }
        Direction back = facing(station.getBlockState()).getOpposite();
        int radius = ((SkyStationBlock) station.getBlockState().getBlock()).radius;
        long time = station.getLevel().getGameTime();
        pose.pushPose();
        pose.translate(back.getStepX() * radius, 1, back.getStepZ() * radius);
        for (float shell : SHELLS) {
            beam(pose, buffers, partialTick, time, BeaconRenderer.MAX_RENDER_Y, PLASMA, HIDDEN, shell);
        }
        beam(pose, buffers, partialTick, time, BeaconRenderer.MAX_RENDER_Y, CORE, THREAD, SHELLS[0]);
        pose.translate(0, (time % GAP + partialTick) * SPEED % GAP, 0);
        for (int i = 0; i < RINGS; i++) {
            beam(pose, buffers, partialTick, time, 1, RING, HIDDEN, RING_GLOW);
            pose.translate(0, GAP, 0);
        }
        pose.popPose();
    }

    /** Only the glow shows of those that are thinner than the thread. */
    private static void beam(PoseStack pose, MultiBufferSource buffers, float partialTick, long time, int height, int color, float thread, float glow) {
        BeaconRenderer.renderBeaconBeam(pose, buffers, BeaconRenderer.BEAM_LOCATION, partialTick, 1, time, 0, height, color, thread, glow);
    }

    @Override
    public boolean shouldRenderOffScreen(SkyStationBlockEntity station) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return DISTANCE;
    }

    @Override
    public AABB getRenderBoundingBox(SkyStationBlockEntity station) {
        return AABB.INFINITE;
    }
}
