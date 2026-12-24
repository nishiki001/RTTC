package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.nishiki001.rttc.content.electric.ArcFurnaceBlock;
import io.github.nishiki001.rttc.content.electric.ArcFurnaceBlockEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;

/** The melt while it works, and the arcs that jump from the electrodes down to it. */
final class ArcFurnaceRenderer extends MovingPartRenderer<ArcFurnaceBlockEntity> {
    private static final int CORE = 0xE0F0F4FF, AROUND = 0x505878FF, HOT = 0xFF5A10;
    /** Where the electrodes hang, seen from the middle, and where they end. */
    private static final Vec3[] ELECTRODES = {new Vec3(-1, 0, 1), new Vec3(1, 0, 1), new Vec3(0, 0, -1)};
    private static final double TIP = 3;
    /** How far up they glow, in how many steps. */
    private static final float GLOWS = 0.8F;
    private static final int STEPS = 8;
    private static final int ARCS = 3, BENDS = 6, FLICKER = 2;
    private static final FluidStack MELT = new FluidStack(Fluids.LAVA, 1);

    ArcFurnaceRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(ArcFurnaceBlockEntity furnace, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (!furnace.getBlockState().getValue(ArcFurnaceBlock.LIT)) {
            return;
        }
        pose.pushPose();
        toFront(facing(furnace.getBlockState()), pose);
        pose.translate(0, -0.5, ArcFurnaceBlock.TO_MIDDLE); // on the ground, in the middle
        TankRenderer.Paint paint = TankRenderer.Paint.of(MELT, 1, buffers, LightTexture.FULL_BRIGHT);
        pose.pushPose();
        pose.translate(-0.5, 1, -0.5);
        for (int x = -ArcFurnaceBlock.BATH; x <= ArcFurnaceBlock.BATH; x++) {
            for (int z = -ArcFurnaceBlock.BATH; z <= ArcFurnaceBlock.BATH; z++) {
                pose.pushPose();
                pose.translate(x, 0, z);
                melt(x, z, paint, pose);
                pose.popPose();
            }
        }
        pose.popPose();
        VertexConsumer glow = buffers.getBuffer(RenderType.lightning());
        RandomSource random = RandomSource.create(furnace.getLevel().getGameTime() / FLICKER * 31 + furnace.getBlockPos().asLong());
        for (Vec3 electrode : ELECTRODES) {
            pose.pushPose();
            pose.translate(electrode.x, 0, electrode.z);
            for (int step = 0; step < STEPS; step++) {
                float bottom = (float) TIP + step * GLOWS / STEPS;
                Glow.column(bottom, bottom + GLOWS / STEPS, 0.505F, 0xE0 * (STEPS - step) / STEPS << 24 | HOT, pose, glow);
            }
            pose.popPose();
            for (int i = 0; i < ARCS; i++) {
                arc(electrode.add(spread(random, 0.35), TIP, spread(random, 0.35)), electrode.add(spread(random, 0.8), ArcFurnaceBlock.SURFACE, spread(random, 0.8)), random, pose, glow);
            }
        }
        pose.popPose();
    }

    /** One block of it: its top, and its sides along the wall. */
    private static void melt(int x, int z, TankRenderer.Paint paint, PoseStack pose) {
        AABB box = new AABB(0, 0, 0, 1, ArcFurnaceBlock.SURFACE - 1, 1).deflate(0.001);
        paint.face(pose.last(), Direction.UP, box);
        if (Math.abs(x) == ArcFurnaceBlock.BATH) {
            paint.face(pose.last(), x > 0 ? Direction.EAST : Direction.WEST, box);
        }
        if (Math.abs(z) == ArcFurnaceBlock.BATH) {
            paint.face(pose.last(), z > 0 ? Direction.SOUTH : Direction.NORTH, box);
        }
    }

    private static void arc(Vec3 from, Vec3 to, RandomSource random, PoseStack pose, VertexConsumer glow) {
        Vec3 at = from;
        for (int i = 1; i <= BENDS; i++) {
            Vec3 next = from.lerp(to, i / (double) BENDS);
            if (i < BENDS) {
                next = next.add(spread(random, 0.2), 0, spread(random, 0.2));
            }
            Glow.line(at, next, 0.025, CORE, pose, glow);
            Glow.line(at, next, 0.08, AROUND, pose, glow);
            at = next;
        }
    }

    private static double spread(RandomSource random, double most) {
        return (random.nextDouble() * 2 - 1) * most;
    }

    @Override
    public AABB getRenderBoundingBox(ArcFurnaceBlockEntity furnace) {
        return new AABB(furnace.getBlockPos()).inflate(2 * ArcFurnaceBlock.TO_MIDDLE + 1);
    }
}
