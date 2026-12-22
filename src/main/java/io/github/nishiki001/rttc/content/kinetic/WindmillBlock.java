package io.github.nishiki001.rttc.content.kinetic;

import io.github.nishiki001.rttc.kinetic.RotorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** The sails are 9 blocks across. */
public class WindmillBlock extends RotorBlock {
    public WindmillBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new WindmillBlockEntity(pos, state);
    }
}
