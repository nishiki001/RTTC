package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.nishiki001.rttc.content.salt.EvaporatorBlock;
import io.github.nishiki001.rttc.content.salt.EvaporatorBlockEntity;
import io.github.nishiki001.rttc.registry.ModFluids;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.fluids.FluidStack;

/** The brine in the pan. */
final class EvaporatorRenderer extends MovingPartRenderer<EvaporatorBlockEntity> {
    private static final AABB LAYER = new AABB(0, 0, 0, 1, 0.75, 1);

    @Override
    public void render(EvaporatorBlockEntity pan, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (!pan.getBlockState().getValue(EvaporatorBlock.FILLED)) {
            return;
        }
        Direction back = facing(pan.getBlockState()).getOpposite();
        FluidStack brine = new FluidStack(ModFluids.BRINE.source, 1);
        int inside = LevelRenderer.getLightColor(pan.getLevel(), pan.getBlockPos().relative(back, 2).above());
        for (BlockPos at : BlockPos.betweenClosed(-1, 1, -1, 1, 1, 1)) {
            pose.pushPose();
            pose.translate(2 * back.getStepX() + at.getX(), at.getY(), 2 * back.getStepZ() + at.getZ());
            TankRenderer.draw(brine, 1, LAYER, side -> side == Direction.UP, pose, buffers, inside);
            pose.popPose();
        }
    }

    @Override
    public AABB getRenderBoundingBox(EvaporatorBlockEntity pan) {
        return new AABB(pan.getBlockPos()).inflate(4, 0, 4).expandTowards(0, 2, 0);
    }
}
