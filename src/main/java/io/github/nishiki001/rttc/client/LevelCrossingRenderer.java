package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.rail.LevelCrossingBlock;
import io.github.nishiki001.rttc.content.rail.LevelCrossingBlockEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** The arm, and the lamp of the two that is on. */
final class LevelCrossingRenderer extends MovingPartRenderer<LevelCrossingBlockEntity> {
    static final ModelResourceLocation ARM = ModelResourceLocation.standalone(RTTC.id("block/level_crossing_arm"));
    static final ModelResourceLocation LAMP = ModelResourceLocation.standalone(RTTC.id("block/level_crossing_lamp"));
    /** Degrees when it is up. */
    private static final float UP = 82;
    /** The model can only be half as long. */
    private static final float LONGER = 2;
    private static final float PIVOT = 3 / 16F, LAMPS = 5 / 16F;
    private static final int BLINK = 10, REACH = 3;

    LevelCrossingRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    protected Direction facing(BlockState state) {
        return state.getValue(LevelCrossingBlock.FACING);
    }

    @Override
    public void render(LevelCrossingBlockEntity crossing, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        toFront(facing(crossing.getBlockState()), pose);
        pose.pushPose();
        pose.translate(0, PIVOT, 0);
        pose.mulPose(Axis.XP.rotationDegrees(UP * (1 - crossing.down(partialTick))));
        pose.scale(1, 1, LONGER);
        draw(ARM, pose, buffers, light, overlay);
        pose.popPose();
        if (crossing.isClosed()) {
            pose.translate(0, 0, crossing.getLevel().getGameTime() / BLINK % 2 == 0 ? LAMPS : -LAMPS);
            draw(LAMP, pose, buffers, LightTexture.FULL_BRIGHT, overlay);
        }
        pose.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(LevelCrossingBlockEntity crossing) {
        return new AABB(crossing.getBlockPos()).inflate(REACH);
    }
}
