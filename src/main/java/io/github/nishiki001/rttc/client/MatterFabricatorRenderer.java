package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.content.fabricator.MatterFabricatorBlock;
import io.github.nishiki001.rttc.content.fabricator.MatterFabricatorBlockEntity;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** What is copied floats between the coils, in plasma and arcs, with the copy that grows beside it. */
final class MatterFabricatorRenderer extends MovingPartRenderer<MatterFabricatorBlockEntity> {
    private static final int CORE = 0xE0FFF0FF, GLOW = 0x6050C8FF;
    private static final int PIECES = 7, ARCS = 3, RINGS = 3, RING = 0x70FF90FF;
    /** From the middle to the coils, and to where the plasma ends. */
    private static final float COIL = 1.5F, FREE = 0.6F, RING_TIME = 16, RING_HEIGHT = 0.12F, RING_WIDTH = 0.42F;

    /** Of the plasma, half as wide as it is from side to side. */
    private record Shell(float width, int color) {}

    private static final List<Shell> SHELLS = List.of(new Shell(0.05F, 0xF0FFF0FF), new Shell(0.12F, 0x90FF80FF), new Shell(0.22F, 0x60D040FF), new Shell(0.34F, 0x40A030FF));

    /** From the middle to the corners of the room, along each axis. */
    private static final double CORNER = 1.45;
    private static final float ORIGINAL = 2, COPY = 1.2F, AWAY = 1.05F;

    MatterFabricatorRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(MatterFabricatorBlockEntity fabricator, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        ItemStack sample = fabricator.sample();
        if (sample.isEmpty()) {
            return;
        }
        boolean lit = fabricator.getBlockState().getValue(MatterFabricatorBlock.LIT);
        Direction back = facing(fabricator.getBlockState()).getOpposite();
        float time = Math.floorMod(fabricator.getLevel().getGameTime(), 7200L) + partialTick, turn = time * (lit ? 5 : 1);
        pose.pushPose();
        pose.translate(0.5 + back.getStepX() * MatterFabricatorBlock.RADIUS, 0.5 + MatterFabricatorBlock.RADIUS, 0.5 + back.getStepZ() * MatterFabricatorBlock.RADIUS);
        item(fabricator, sample, 0, Mth.sin(time * 0.1F) * 0.08F, turn, ORIGINAL, pose, buffers, overlay);
        float progress = fabricator.progress(partialTick);
        if (progress > 0) {
            float around = time * 2 * Mth.DEG_TO_RAD;
            pose.pushPose();
            pose.translate(Mth.cos(around) * AWAY, 0, Mth.sin(around) * AWAY);
            item(fabricator, sample, 0, 0, -turn, COPY * progress, pose, buffers, overlay);
            pose.popPose();
        }
        if (lit) {
            VertexConsumer lines = buffers.getBuffer(RenderType.lightning());
            for (Shell shell : SHELLS) {
                float width = shell.width + Mth.sin(time * 0.4F + shell.width * 20) * 0.015F;
                Glow.column(FREE, COIL, width, shell.color, pose, lines);
                Glow.column(-COIL, -FREE, width, shell.color, pose, lines);
            }
            for (int i = 0; i < RINGS; i++) { // they run from both coils to the middle
                float away = Mth.lerp((time / RING_TIME + (float) i / RINGS) % 1, COIL, FREE + RING_HEIGHT);
                Glow.column(away - RING_HEIGHT, away, RING_WIDTH, RING, pose, lines);
                Glow.column(-away, RING_HEIGHT - away, RING_WIDTH, RING, pose, lines);
            }
            RandomSource random = RandomSource.create(fabricator.getLevel().getGameTime() / 2 * 31 + fabricator.getBlockPos().hashCode());
            for (int i = 0; i < ARCS; i++) {
                int corner = random.nextInt(8);
                arc(new Vec3((corner & 1) == 0 ? CORNER : -CORNER, (corner & 2) == 0 ? CORNER : -CORNER, (corner & 4) == 0 ? CORNER : -CORNER), GLOW, random, pose, lines);
            }
        }
        pose.popPose();
    }

    private static void item(MatterFabricatorBlockEntity fabricator, ItemStack stack, double x, double y, float turn, float size, PoseStack pose, MultiBufferSource buffers, int overlay) {
        pose.pushPose();
        pose.translate(x, y, 0);
        pose.mulPose(Axis.YP.rotationDegrees(turn));
        pose.scale(size, size, size);
        Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemDisplayContext.FIXED, LightTexture.FULL_BRIGHT, overlay, pose, buffers, fabricator.getLevel(), 0);
        pose.popPose();
    }

    /** A crooked line to the middle, with a glow around it. */
    private static void arc(Vec3 from, int glow, RandomSource random, PoseStack pose, VertexConsumer lines) {
        Vec3 last = from;
        for (int i = 1; i <= PIECES; i++) {
            Vec3 next = from.scale(1 - (double) i / PIECES);
            if (i < PIECES) {
                next = next.add(random.nextGaussian() * 0.12, random.nextGaussian() * 0.12, random.nextGaussian() * 0.12);
            }
            Glow.line(last, next, 0.03, CORE, pose, lines);
            Glow.line(last, next, 0.1, glow, pose, lines);
            last = next;
        }
    }

    @Override
    public AABB getRenderBoundingBox(MatterFabricatorBlockEntity fabricator) {
        return new AABB(fabricator.getBlockPos()).inflate(2 * MatterFabricatorBlock.RADIUS + 1);
    }
}
