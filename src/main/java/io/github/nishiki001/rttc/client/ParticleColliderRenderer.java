package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.nishiki001.rttc.content.collider.ParticleColliderBlock;
import io.github.nishiki001.rttc.content.collider.ParticleColliderBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** The two beams: they go round in opposite directions, faster and faster, and meet in the detector when a round is over. */
final class ParticleColliderRenderer extends MovingPartRenderer<ParticleColliderBlockEntity> {
    private static final int SEGMENTS = 96, BUNCHES = 3, TAIL = 14, DISTANCE = 128;
    /** How often they go round for one crash. Whole, so that they meet at the front. */
    private static final int ROUNDS = 24;
    private static final double APART = 0.12;
    private static final int[] COLOURS = {0x59C8FF, 0xFF8A4D};

    ParticleColliderRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(ParticleColliderBlockEntity collider, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (!collider.getBlockState().getValue(ParticleColliderBlock.LIT)) {
            return;
        }
        float progress = collider.progress(partialTick);
        pose.pushPose();
        toFront(facing(collider.getBlockState()), pose);
        pose.translate(0, 1, ParticleColliderBlock.REACH); // the middle of the ring, as high as the beam
        VertexConsumer buffer = buffers.getBuffer(RenderType.lightning());
        for (int beam = 0; beam < 2; beam++) {
            int way = beam == 0 ? 1 : -1, faint = (int) (40 + 60 * progress) << 24;
            double radius = ParticleColliderBlock.RADIUS + way * APART, head = way * ROUNDS * progress * progress;
            for (int i = 0; i < SEGMENTS; i++) {
                Glow.line(at(radius, (double) i / SEGMENTS), at(radius, (i + 1.0) / SEGMENTS), 0.04, faint | COLOURS[beam], pose, buffer);
            }
            for (int bunch = 0; bunch < BUNCHES; bunch++) {
                for (int i = 0; i < TAIL; i++) {
                    double from = head + (double) bunch / BUNCHES - way * (double) i / SEGMENTS;
                    int fades = 255 * (TAIL - i) / TAIL;
                    Glow.line(at(radius, from), at(radius, from - (double) way / SEGMENTS), 0.04 + 0.09 * (TAIL - i) / TAIL, fades << 24 | (i < 2 ? 0xFFFFFF : COLOURS[beam]), pose, buffer);
                }
            }
        }
        pose.popPose();
    }

    /** turn is 0 at the front and counts whole turns. */
    private static Vec3 at(double radius, double turn) {
        float angle = (float) (turn - Math.floor(turn)) * Mth.TWO_PI;
        return new Vec3(radius * Mth.sin(angle), 0, -radius * Mth.cos(angle));
    }

    @Override
    public boolean shouldRenderOffScreen(ParticleColliderBlockEntity collider) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return DISTANCE;
    }

    @Override
    public AABB getRenderBoundingBox(ParticleColliderBlockEntity collider) {
        Direction back = facing(collider.getBlockState()).getOpposite();
        BlockPos middle = collider.getBlockPos().relative(back, ParticleColliderBlock.REACH);
        return new AABB(middle).inflate(ParticleColliderBlock.REACH, 3, ParticleColliderBlock.REACH);
    }
}
