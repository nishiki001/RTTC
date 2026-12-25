package io.github.nishiki001.rttc.client;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.crystal.CrystalVatBlock;
import io.github.nishiki001.rttc.content.crystal.CrystalVatBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;

/** The brine, and a cluster of crystals that grows out of the floor. */
final class CrystalVatRenderer extends MovingPartRenderer<CrystalVatBlockEntity> {
    static final ModelResourceLocation CRYSTAL = ModelResourceLocation.standalone(RTTC.id("block/crystal_vat_crystal"));
    private static final int BRINE = 0xC4E0DC, CLEAR = 0x60;
    /** Half as wide as the basin, a little away from the glass, and how high the brine stands when it is full. */
    private static final double HALF = 1.49, FULL = CrystalVatBlock.HEIGHT - 0.3;
    /** The small ones around the large one: where to, in degrees, how far they lean, and how large they are. */
    private static final float[][] SIDES = {{10, 34, 0.55F}, {70, 26, 0.72F}, {128, 40, 0.48F}, {185, 30, 0.66F}, {246, 38, 0.5F}, {305, 24, 0.6F}};
    private static final float SMALLEST = 0.12F, HIGH = 3.5F, WIDE = 2.3F;

    @Override
    public void render(CrystalVatBlockEntity vat, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        Direction front = facing(vat.getBlockState());
        float grown = vat.grown(partialTick), level = vat.level();
        int inside = LevelRenderer.getLightColor(vat.getLevel(), vat.getBlockPos().relative(front.getOpposite(), CrystalVatBlock.TO_MIDDLE).above(2));
        pose.pushPose();
        toFront(front, pose);
        pose.translate(0, 0.5, CrystalVatBlock.TO_MIDDLE); // on the floor, in the middle
        if (grown >= 0) {
            float size = SMALLEST + (1 - SMALLEST) * grown;
            crystal(vat.color(), size, pose, buffers, inside, overlay);
            for (float[] side : SIDES) {
                pose.pushPose();
                pose.mulPose(Axis.YP.rotationDegrees(side[0]));
                pose.mulPose(Axis.XP.rotationDegrees(side[1]));
                crystal(vat.color(), size * side[2], pose, buffers, inside, overlay);
                pose.popPose();
            }
        }
        if (level > 0) {
            Cuboids.clear(buffers, pose, inside, CLEAR).box(Cuboids.vanilla("water_still"), BRINE, -HALF, 0.01, -HALF, HALF, FULL * level, HALF);
        }
        pose.popPose();
    }

    private static void crystal(int color, float size, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        pose.scale(WIDE * size, HIGH * size, WIDE * size);
        pose.translate(0, 0.45, 0); // its foot is in the floor
        draw(CRYSTAL, color, pose, buffers, light, overlay);
        pose.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(CrystalVatBlockEntity vat) {
        return true;
    }

    @Override
    public AABB getRenderBoundingBox(CrystalVatBlockEntity vat) {
        return new AABB(vat.getBlockPos()).inflate(CrystalVatBlock.TO_MIDDLE * 2 + 1);
    }
}
