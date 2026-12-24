package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.nishiki001.rttc.content.electric.ElectrolysisHallBlock;
import io.github.nishiki001.rttc.content.electric.ElectrolysisHallBlockEntity;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.AABB;

/** The bath with its electrodes: while it works they glow, and bubbles rise along them. */
final class ElectrolysisHallRenderer extends MovingPartRenderer<ElectrolysisHallBlockEntity> {
    private static final int ANODE = 0xFFD860, CATHODE = 0x60C8FF, BUBBLE = 0x90E8FAFF, BUBBLES = 26;
    /** How high the bath is when it is full, how far it stays away from the glass, and where the electrodes begin. */
    private static final float FULL = 2.8F, GAP = 0.02F, ELECTRODE = 1;
    /** From the middle to the outermost blocks of the bath. */
    private static final int WIDE = 2, DEEP = 1;

    ElectrolysisHallRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(ElectrolysisHallBlockEntity hall, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (hall.bath.isEmpty()) {
            return;
        }
        float top = FULL * hall.bath.getFluidAmount() / hall.bath.getCapacity();
        Direction back = facing(hall.getBlockState()).getOpposite();
        pose.pushPose();
        toFront(facing(hall.getBlockState()), pose);
        pose.translate(0, 0.5, ElectrolysisHallBlock.TO_MIDDLE); // on the floor, in the middle
        if (hall.getBlockState().getValue(ElectrolysisHallBlock.LIT)) {
            float time = Math.floorMod(hall.getLevel().getGameTime(), 24000L) + partialTick;
            VertexConsumer glow = buffers.getBuffer(RenderType.lightning());
            for (int x = -1; x <= 1; x += 2) {
                for (int z = -DEEP; z <= DEEP; z += 2) {
                    pose.pushPose();
                    pose.translate(x, 0, z);
                    electrode(x > 0 ? ANODE : CATHODE, top, time, RandomSource.create(x * 31L + z * 7L), pose, glow);
                    pose.popPose();
                }
            }
        }
        TankRenderer.Paint paint = TankRenderer.Paint.of(hall.bath.getFluid(), 1, buffers, LevelRenderer.getLightColor(hall.getLevel(), hall.getBlockPos().relative(back, ElectrolysisHallBlock.TO_MIDDLE).above()));
        pose.translate(-0.5, 0, -0.5);
        for (int x = -WIDE; x <= WIDE; x++) {
            for (int z = -DEEP; z <= DEEP; z++) {
                for (int y = 0; y < top; y++) {
                    pose.pushPose();
                    pose.translate(x, y, z);
                    block(x, z, Math.min(1, top - y), y + 1 >= top, y >= ELECTRODE && Math.abs(x) == 1 && Math.abs(z) == 1, paint, pose);
                    pose.popPose();
                }
            }
        }
        pose.popPose();
    }

    /** A block of the bath: its sides only along the glass, its top only at the surface. */
    private static void block(int x, int z, float height, boolean surface, boolean electrode, TankRenderer.Paint paint, PoseStack pose) {
        AABB box = new AABB(x == -WIDE ? GAP : 0, 0, z == -DEEP ? GAP : 0, x == WIDE ? 1 - GAP : 1, height, z == DEEP ? 1 - GAP : 1);
        if (surface && !electrode) {
            paint.face(pose.last(), Direction.UP, box);
        }
        if (Math.abs(x) == WIDE) {
            paint.face(pose.last(), x > 0 ? Direction.EAST : Direction.WEST, box);
        }
        if (Math.abs(z) == DEEP) {
            paint.face(pose.last(), z > 0 ? Direction.SOUTH : Direction.NORTH, box);
        }
    }

    private static void electrode(int color, float top, float time, RandomSource random, PoseStack pose, VertexConsumer glow) {
        if (top > ELECTRODE) {
            float pulse = 0.5F + 0.5F * Mth.sin(time * 0.15F + random.nextFloat() * Mth.TWO_PI);
            Glow.column(ELECTRODE, top, 0.51F, (int) (0x50 + 0x40 * pulse) << 24 | color, pose, glow);
            Glow.column(ELECTRODE, top, 0.58F + 0.04F * pulse, 0x30 << 24 | color, pose, glow);
        }
        for (int i = 0; i < BUBBLES; i++) {
            float way = (time * (0.02F + 0.02F * random.nextFloat()) + random.nextFloat()) % 1, size = 0.03F + 0.04F * random.nextFloat();
            float along = random.nextFloat() * 1.4F - 0.7F, out = 0.6F + 0.2F * random.nextFloat() + 0.03F * Mth.sin(time * 0.3F + i);
            boolean front = random.nextBoolean(), far = random.nextBoolean();
            pose.pushPose();
            pose.translate(front ? along : far ? out : -out, way * (top - 2 * size), front ? far ? out : -out : along);
            Glow.column(0, 2 * size, size, BUBBLE, pose, glow);
            pose.popPose();
        }
    }

    @Override
    public AABB getRenderBoundingBox(ElectrolysisHallBlockEntity hall) {
        return new AABB(hall.getBlockPos()).inflate(ElectrolysisHallBlock.TO_ROOF + 1);
    }
}
