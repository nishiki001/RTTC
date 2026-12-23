package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.nishiki001.rttc.content.fusion.FusionReactorBlock;
import io.github.nishiki001.rttc.content.fusion.FusionReactorBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;

/** The plasma: a ring that glows and trembles, seen through the windows. */
final class FusionReactorRenderer extends MovingPartRenderer<FusionReactorBlockEntity> {
    private static final int SEGMENTS = 32, SIDES = 6, DISTANCE = 128;

    /** One in the other, from the outside in. */
    private record Layer(float radius, float red, float green, float blue, float alpha) {}

    private static final Layer[] LAYERS = {new Layer(0.44F, 0.55F, 0.12F, 0.95F, 0.3F), new Layer(0.3F, 1, 0.3F, 0.8F, 0.5F), new Layer(0.14F, 1, 0.9F, 1, 0.9F)};

    FusionReactorRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(FusionReactorBlockEntity reactor, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        float glow = reactor.glow();
        if (glow <= 0) {
            return;
        }
        Direction back = facing(reactor.getBlockState()).getOpposite();
        int far = FusionReactorBlock.RADIUS + 2;
        float time = Math.floorMod(reactor.getLevel().getGameTime(), 24000L) + partialTick;
        pose.pushPose();
        pose.translate(0.5 + far * back.getStepX(), 1.5, 0.5 + far * back.getStepZ());
        Matrix4f matrix = pose.last().pose();
        VertexConsumer buffer = buffers.getBuffer(RenderType.lightning());
        for (Layer layer : LAYERS) {
            for (int i = 0; i < SEGMENTS; i++) {
                float from = width(layer, i, time, glow), to = width(layer, i + 1, time, glow);
                for (int side = 0; side < SIDES; side++) {
                    corner(buffer, matrix, layer, i, side, from, glow);
                    corner(buffer, matrix, layer, i, side + 1, from, glow);
                    corner(buffer, matrix, layer, i + 1, side + 1, to, glow);
                    corner(buffer, matrix, layer, i + 1, side, to, glow);
                }
            }
        }
        pose.popPose();
    }

    /** Waves run around in it. */
    private static float width(Layer layer, int segment, float time, float glow) {
        float around = Mth.TWO_PI * (segment % SEGMENTS) / SEGMENTS;
        return layer.radius * (0.4F + 0.6F * glow) * (1 + 0.1F * Mth.sin(3 * around + time * 0.35F) + 0.06F * Mth.sin(7 * around - time * 0.6F));
    }

    private static void corner(VertexConsumer buffer, Matrix4f matrix, Layer layer, int segment, int side, float width, float glow) {
        float around = Mth.TWO_PI * (segment % SEGMENTS) / SEGMENTS, across = Mth.TWO_PI * (side % SIDES) / SIDES;
        float out = FusionReactorBlock.RADIUS + width * Mth.cos(across);
        buffer.addVertex(matrix, out * Mth.cos(around), width * Mth.sin(across), out * Mth.sin(around)).setColor(layer.red, layer.green, layer.blue, layer.alpha * glow);
    }

    @Override
    public boolean shouldRenderOffScreen(FusionReactorBlockEntity reactor) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return DISTANCE;
    }

    @Override
    public AABB getRenderBoundingBox(FusionReactorBlockEntity reactor) {
        return new AABB(reactor.getBlockPos()).inflate(2 * FusionReactorBlock.RADIUS + 4, 3, 2 * FusionReactorBlock.RADIUS + 4);
    }
}
