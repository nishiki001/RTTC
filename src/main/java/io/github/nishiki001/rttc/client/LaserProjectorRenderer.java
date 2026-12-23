package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.nishiki001.rttc.content.party.LaserProjectorBlock;
import io.github.nishiki001.rttc.content.party.LaserProjectorBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** The beams, and a dot where each one ends. */
final class LaserProjectorRenderer implements BlockEntityRenderer<LaserProjectorBlockEntity> {
    private static final float CORE = 0.012F, GLOW = 0.045F, DOT = 0.07F;
    private static final int DISTANCE = 96;

    @Override
    public void render(LaserProjectorBlockEntity projector, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        BlockState state = projector.getBlockState();
        if (!state.getValue(LaserProjectorBlock.POWERED)) {
            return;
        }
        DyeColor dye = state.getValue(LaserProjectorBlock.COLOUR);
        BlockPos pos = projector.getBlockPos();
        Vec3 lens = projector.lens();
        double time = projector.getLevel().getGameTime() + (double) partialTick;
        Vector3f from = lens.subtract(pos.getX(), pos.getY(), pos.getZ()).toVector3f();
        VertexConsumer buffer = buffers.getBuffer(RenderType.lightning());
        for (int i = 0; i < LaserProjectorBlockEntity.BEAMS; i++) {
            Vector3f way = projector.direction(i, time).toVector3f();
            double length = projector.length(i);
            int colour = dye == DyeColor.WHITE ? Mth.hsvToRgb((float) (((double) i / LaserProjectorBlockEntity.BEAMS + time * 0.004) % 1), 0.9F, 1) : dye.getTextureDiffuseColor();
            float red = FastColor.ARGB32.red(colour) / 255F, green = FastColor.ARGB32.green(colour) / 255F, blue = FastColor.ARGB32.blue(colour) / 255F;
            Vector3f to = new Vector3f(way).mul((float) length).add(from);
            FlashRenderer.beam(buffer, pose.last().pose(), from, to, GLOW, red, green, blue, 0.3F);
            FlashRenderer.beam(buffer, pose.last().pose(), from, to, CORE, 0.4F + 0.6F * red, 0.4F + 0.6F * green, 0.4F + 0.6F * blue, 0.8F);
            if (length < LaserProjectorBlockEntity.RANGE - DOT) {
                FlashRenderer.beam(buffer, pose.last().pose(), new Vector3f(way).mul(-DOT).add(to), to, DOT, red, green, blue, 0.8F);
            }
        }
    }

    @Override
    public boolean shouldRenderOffScreen(LaserProjectorBlockEntity projector) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return DISTANCE;
    }

    @Override
    public AABB getRenderBoundingBox(LaserProjectorBlockEntity projector) {
        return new AABB(projector.getBlockPos()).inflate(LaserProjectorBlockEntity.RANGE);
    }
}
