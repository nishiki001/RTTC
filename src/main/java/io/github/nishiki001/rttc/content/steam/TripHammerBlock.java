package io.github.nishiki001.rttc.content.steam;

import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Makes plates with less waste than by hand. Only steam turns it fast enough. This block is the anvil; the head hangs in the frame above it. */
public class TripHammerBlock extends PounderBlock {
    public static final MultiblockPattern PATTERN = MultiblockPattern.builder()
            .layer("BCB")
            .layer("B.B")
            .layer("BIB")
            .controller('C').block('B', ModBlocks.BRONZE_CASING).block('I', () -> Blocks.IRON_BLOCK).clear('.')
            .build();

    public TripHammerBlock(Properties properties) {
        super(properties);
    }

    @Override
    public MultiblockPattern multiblock() {
        return PATTERN;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TripHammerBlockEntity(pos, state);
    }
}
