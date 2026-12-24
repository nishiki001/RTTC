package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.factory.DrawbridgeBlock;
import io.github.nishiki001.rttc.content.factory.DrawbridgeBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** One row of the deck, from its axle to the tip, while it isn't lying flat. */
final class DrawbridgeRenderer extends MovingPartRenderer<DrawbridgeBlockEntity> {
    static final ModelResourceLocation DECK = ModelResourceLocation.standalone(RTTC.id("block/drawbridge"));
    /** Degrees when it is up. */
    private static final float UP = 80;
    private static final float AXLE_HEIGHT = 3 / 16F, AXLE_BACK = 6 / 16F;

    DrawbridgeRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    protected Direction facing(BlockState state) {
        return state.getValue(DrawbridgeBlock.FACING);
    }

    @Override
    public void render(DrawbridgeBlockEntity bridge, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        BlockState state = bridge.getBlockState();
        if (!DrawbridgeBlock.isUp(state) || !state.getValue(DrawbridgeBlock.TOP)) {
            return;
        }
        int length = 1 + ((DrawbridgeBlock) state.getBlock()).row(bridge.getLevel(), bridge.getBlockPos(), facing(state), facing(state));
        pose.pushPose();
        toFront(facing(state), pose);
        pose.translate(0, AXLE_HEIGHT, AXLE_BACK);
        pose.mulPose(Axis.XP.rotationDegrees(UP * bridge.up(partialTick)));
        pose.translate(0, -AXLE_HEIGHT, -AXLE_BACK);
        for (int i = 0; i < length; i++) {
            draw(DECK, pose, buffers, light, overlay);
            pose.translate(0, 0, -1);
        }
        pose.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(DrawbridgeBlockEntity bridge) {
        return new AABB(bridge.getBlockPos()).inflate(DrawbridgeBlock.LONGEST);
    }
}
