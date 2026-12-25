package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.content.leaching.LeachingPlantBlock;
import io.github.nishiki001.rttc.content.leaching.LeachingPlantBlockEntity;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;

/** The acid behind the glass, and the rake that turns in it. */
final class LeachingPlantRenderer extends MovingPartRenderer<LeachingPlantBlockEntity> {
    private static final int ACID = 0xA9B08A, WHITE = 0xFFFFFF, STEEL = 0x9098A4;
    /** In blocks: from the floor up to the rim, how high the acid is when the basin is full, and how far it stays away from the glass. */
    private static final double RIM = 2, FULL = 1.8, GAP = 0.02;
    /** From the middle: the basin where it is widest and where it is narrow. */
    private static final double WIDE = 2.5 - GAP, NARROW = 1.5 - GAP;

    LeachingPlantRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(LeachingPlantBlockEntity plant, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        Direction front = facing(plant.getBlockState());
        if (!plant.stands()) {
            return;
        }
        int inside = LevelRenderer.getLightColor(plant.getLevel(), plant.getBlockPos().relative(front.getOpposite(), LeachingPlantBlock.TO_MIDDLE).above((int) RIM + 1));
        pose.pushPose();
        toFront(front, pose);
        pose.translate(0, 0.5, LeachingPlantBlock.TO_MIDDLE); // on the floor, in the middle
        Cuboids draw = new Cuboids(buffers, pose, inside);
        double top = FULL * plant.full();
        if (top > 0) {
            TextureAtlasSprite acid = Cuboids.vanilla("water_still");
            draw.box(acid, ACID, -WIDE, 0, -NARROW, WIDE, top, NARROW);
            draw.box(acid, ACID, -NARROW, 0, -WIDE, NARROW, top, -NARROW);
            draw.box(acid, ACID, -NARROW, 0, NARROW, NARROW, top, WIDE);
        }
        TextureAtlasSprite iron = Cuboids.vanilla("iron_block"), dark = Cuboids.vanilla("coal_block");
        draw.box(dark, WHITE, -0.4, RIM, -0.4, 0.4, RIM + 0.5, 0.4); // the motor
        pose.mulPose(Axis.YP.rotationDegrees(plant.turned(partialTick)));
        draw.box(iron, STEEL, -2.9, RIM + 0.05, -0.18, 2.9, RIM + 0.2, 0.18);
        draw.box(iron, STEEL, -0.3, RIM + 0.5, -0.3, 0.3, RIM + 0.6, 0.3);
        for (int side = -1; side <= 1; side += 2) {
            draw.box(iron, STEEL, side * 1.35 - 0.65, 0.1, -0.05, side * 1.35 + 0.65, 0.35, 0.05); // the blade above the floor
            for (double x : new double[] {0.8, 1.35, 1.9}) {
                draw.box(iron, STEEL, side * x - 0.05, 0.35, -0.05, side * x + 0.05, RIM + 0.05, 0.05);
            }
        }
        pose.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(LeachingPlantBlockEntity plant) {
        return true;
    }

    @Override
    public AABB getRenderBoundingBox(LeachingPlantBlockEntity plant) {
        return new AABB(plant.getBlockPos()).inflate(LeachingPlantBlock.TO_MIDDLE * 2 + 1);
    }
}
