package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.kinetic.FanBlock;
import io.github.nishiki001.rttc.content.kinetic.FanBlockEntity;
import io.github.nishiki001.rttc.kinetic.KineticPart;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

/** The blades. Their angle comes from the time, because a fan that stands still doesn't tick. */
final class FanRenderer extends SteamRenderers<FanBlockEntity> {
    static final ModelResourceLocation BLADES = ModelResourceLocation.standalone(RTTC.id("block/fan_blades"));
    private static final int DEGREES = 15; // a tick at 1 rad/s

    FanRenderer(BlockEntityRendererProvider.Context context) {
        super(BLADES);
    }

    @Override
    protected Direction facing(BlockState state) {
        return state.getValue(FanBlock.FACING);
    }

    @Override
    protected void move(FanBlockEntity fan, float partialTick, PoseStack pose) {
        BlockState state = fan.getBlockState();
        if (state.getValue(KineticPart.TURNING)) {
            pose.mulPose(Axis.ZP.rotationDegrees((fan.getLevel().getGameTime() % 24 + partialTick) * DEGREES * state.getValue(KineticPart.SPEED)));
        }
    }
}
