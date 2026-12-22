package io.github.nishiki001.rttc.content.steam;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.content.bronze.CrucibleBlock;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** A crucible on a base of bronze: steam keeps the melt under pressure, so that nothing is lost. */
public class SteamCrucibleBlock extends CrucibleBlock {
    public static final MapCodec<SteamCrucibleBlock> CODEC = simpleCodec(SteamCrucibleBlock::new);

    /** The steam comes in at the back. */
    public static final MultiblockPattern PATTERN = MultiblockPattern.builder()
            .layer("BHB", "BBB", "BCB")
            .layer("AAA", "ALA", "AAA")
            .layer("   ", " . ", "   ")
            .controller('C').block('B', ModBlocks.ENCASED_ADOBE_BRICKS).block('H', ModBlocks.FLUID_HATCH).block('A', ModBlocks.ADOBE_BRICKS).block('L', ModBlocks.CRUCIBLE_LINING).clear('.')
            .build();

    public SteamCrucibleBlock(Properties properties) {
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
        return new SteamCrucibleBlockEntity(pos, state);
    }
}
