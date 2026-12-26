package io.github.nishiki001.rttc.content.moon;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.content.oil.StirredTankBlock;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Stirs Moon Dust into water to make Lunar Solution. */
public class MixingTankBlock extends StirredTankBlock {
    public static final MultiblockPattern PATTERN = MultiblockPattern.builder()
            .layer("XEX", "HMH", "XCX")
            .layer("GGG", "G.G", "GGG")
            .layer("GGG", "G.G", "GGG")
            .layer("XXX", "XIX", "XXX")
            .controller('C')
            .block('M', ModBlocks.MACHINE_CASING)
            .wall('X', ModBlocks.MACHINE_CASING, List.of(ModBlocks.FLUID_HATCH, ModBlocks.ITEM_HATCH, ModBlocks.ENERGY_HATCH))
            .wall('E', ModBlocks.ENERGY_HATCH, List.of(ModBlocks.MACHINE_CASING, ModBlocks.FLUID_HATCH, ModBlocks.ITEM_HATCH))
            .wall('H', ModBlocks.FLUID_HATCH, List.of(ModBlocks.MACHINE_CASING, ModBlocks.ITEM_HATCH))
            .wall('I', ModBlocks.ITEM_HATCH, List.of(ModBlocks.MACHINE_CASING, ModBlocks.FLUID_HATCH))
            .block('G', ModBlocks.HARDENED_GLASS, () -> Blocks.GLASS)
            .clear('.')
            .build();

    public MixingTankBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(MixingTankBlock::new);
    }

    @Override
    public MultiblockPattern multiblock() {
        return PATTERN;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MixingTankBlockEntity(pos, state);
    }
}
