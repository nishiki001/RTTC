package io.github.nishiki001.rttc.content.livestock;

import io.github.nishiki001.rttc.kinetic.GathererBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Shears the sheep around it. */
public class ShearerBlock extends GathererBlock {
    public ShearerBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ShearerBlockEntity(pos, state);
    }
}
