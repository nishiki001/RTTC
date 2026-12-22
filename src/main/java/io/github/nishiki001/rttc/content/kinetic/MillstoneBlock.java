package io.github.nishiki001.rttc.content.kinetic;

import io.github.nishiki001.rttc.kinetic.ProcessorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Grinds bones, stone, plants and grain. */
public class MillstoneBlock extends ProcessorBlock {
    public MillstoneBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MillstoneBlockEntity(pos, state);
    }
}
