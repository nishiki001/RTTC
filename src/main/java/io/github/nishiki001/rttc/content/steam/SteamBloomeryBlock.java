package io.github.nishiki001.rttc.content.steam;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.content.stoneage.BloomeryBlock;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** A bloomery on a base of bronze that blows steam into the charcoal. */
public class SteamBloomeryBlock extends BloomeryBlock {
    public static final MapCodec<SteamBloomeryBlock> CODEC = simpleCodec(SteamBloomeryBlock::new);

    /** The steam comes in at the back. */
    public static final MultiblockPattern PATTERN = MultiblockPattern.builder()
            .layer("BHB", "BBB", "BCB")
            .layer("AAA", "A.A", "AAA")
            .layer("AAA", "A.A", "AAA")
            .layer(" A ", "A.A", " A ")
            .controller('C').block('B', ModBlocks.ENCASED_ADOBE_BRICKS).block('H', ModBlocks.FLUID_HATCH).block('A', ModBlocks.ADOBE_BRICKS).clear('.')
            .build();

    public SteamBloomeryBlock(Properties properties) {
        super(properties);
    }

    @Override
    public MultiblockPattern multiblock() {
        return PATTERN;
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SteamBloomeryBlockEntity(pos, state);
    }
}
