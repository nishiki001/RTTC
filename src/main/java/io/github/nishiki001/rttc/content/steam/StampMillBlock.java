package io.github.nishiki001.rttc.content.steam;

import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Three stamps in a wooden frame, which crush raw ore so that there is more to smelt. */
public class StampMillBlock extends PounderBlock {
    public static final MultiblockPattern PATTERN = MultiblockPattern.builder()
            .layer("PICIP")
            .layer("P...P")
            .layer("P...P")
            .layer("PPPPP")
            .controller('C').block('P', ModBlocks.TREATED_PLANKS).block('I', () -> Blocks.IRON_BLOCK).clear('.')
            .build();

    public StampMillBlock(Properties properties) {
        super(properties);
    }

    @Override
    public MultiblockPattern multiblock() {
        return PATTERN;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new StampMillBlockEntity(pos, state);
    }
}
