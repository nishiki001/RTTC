package io.github.nishiki001.rttc.content.biofuel;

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

/** A big wooden vat. */
public class FermenterBlock extends StirredTankBlock {
    public static final MultiblockPattern PATTERN = MultiblockPattern.builder()
            .layer("XEX", "HPH", "XCX")
            .layer("PGP", "G.G", "PGP")
            .layer("PGP", "G.G", "PGP")
            .layer("XXX", "XIX", "XXX")
            .controller('C')
            .block('P', ModBlocks.TREATED_PLANKS)
            .wall('X', ModBlocks.TREATED_PLANKS, List.of(ModBlocks.FLUID_HATCH, ModBlocks.ITEM_HATCH, ModBlocks.ENERGY_HATCH))
            .wall('E', ModBlocks.ENERGY_HATCH, List.of(ModBlocks.TREATED_PLANKS, ModBlocks.FLUID_HATCH, ModBlocks.ITEM_HATCH))
            .wall('H', ModBlocks.FLUID_HATCH, List.of(ModBlocks.TREATED_PLANKS, ModBlocks.ITEM_HATCH))
            .wall('I', ModBlocks.ITEM_HATCH, List.of(ModBlocks.TREATED_PLANKS, ModBlocks.FLUID_HATCH))
            .block('G', ModBlocks.HARDENED_GLASS, () -> Blocks.GLASS)
            .clear('.')
            .build();

    public FermenterBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(FermenterBlock::new);
    }

    @Override
    public MultiblockPattern multiblock() {
        return PATTERN;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FermenterBlockEntity(pos, state);
    }
}
