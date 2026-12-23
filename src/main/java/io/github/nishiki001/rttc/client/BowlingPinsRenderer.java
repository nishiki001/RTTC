package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.games.BowlingPinsBlock;
import io.github.nishiki001.rttc.content.games.BowlingPinsBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

/** The pins that stand, and those that are falling over. */
final class BowlingPinsRenderer extends MovingPartRenderer<BowlingPinsBlockEntity> {
    /** In the middle of its block, on the ground. */
    static final ModelResourceLocation PIN = ModelResourceLocation.standalone(RTTC.id("block/bowling_pin"));
    /** Ticks until a pin lies, and how far over that is. */
    private static final float FALL = 5, FLAT = 84;

    @Override
    protected Direction facing(BlockState state) {
        return state.getValue(BowlingPinsBlock.FACING);
    }

    @Override
    public void render(BowlingPinsBlockEntity pins, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        toFront(facing(pins.getBlockState()), pose);
        float fallen = Math.min(1, pins.sinceFall(partialTick) / FALL) * FLAT;
        for (int row = 0; row < BowlingPinsBlockEntity.ROWS; row++) {
            for (int pin = 0; pin <= row; pin++) {
                int bit = BowlingPinsBlockEntity.bit(row, pin);
                boolean lies = (pins.lying() & bit) != 0;
                if (!lies && (pins.standing() & bit) == 0) {
                    continue;
                }
                pose.pushPose();
                pose.translate(BowlingPinsBlockEntity.across(row, pin), -0.5, BowlingPinsBlockEntity.deep(row) - 0.5);
                if (lies) {
                    pose.mulPose(Axis.YP.rotationDegrees((pin * 53 + row * 31) % 80 - 40)); // not all the same way
                    pose.mulPose(Axis.XP.rotationDegrees(fallen));
                }
                pose.translate(0, 0.5, 0);
                draw(PIN, pose, buffers, light, overlay);
                pose.popPose();
            }
        }
        pose.popPose();
    }
}
