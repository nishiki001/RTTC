package io.github.nishiki001.rttc.content.biofuel;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.content.oil.RefineryBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Built like the refinery, but with two liquids in at the sides, and biodiesel out at the back. */
public class BioRefineryBlock extends RefineryBlock {
    public BioRefineryBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(BioRefineryBlock::new);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BioRefineryBlockEntity(pos, state);
    }
}
