package io.github.nishiki001.rttc.content.kinetic;

import io.github.nishiki001.rttc.kinetic.RotorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** The wheel is 3x3 around its axle. */
public class WaterWheelBlock extends RotorBlock {
    public WaterWheelBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new WaterWheelBlockEntity(pos, state);
    }
}
