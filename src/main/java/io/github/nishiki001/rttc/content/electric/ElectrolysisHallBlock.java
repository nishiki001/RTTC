package io.github.nishiki001.rttc.content.electric;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.content.bank.TerminalMachineBlock;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** A bath behind glass with electrodes of gold and steel: the {@link ElectrolyzerBlockEntity electrolyzer} for a whole factory. */
public class ElectrolysisHallBlock extends TerminalMachineBlock {
    /** From the controller back to the middle, and up to the roof. */
    public static final int TO_MIDDLE = 2, TO_ROOF = 4;
    public static final MultiblockPattern PATTERN = MultiblockPattern.builder()
            .layer("WWWWWWW", "WSSSSSW", "WSSSSSW", "WSSSSSW", "WWWCWWW")
            .layer("MGGGGGM", "G.....G", "G.....G", "G.....G", "MGGGGGM")
            .layer("MGGGGGM", "G.A.K.G", "G.....G", "G.A.K.G", "MGGGGGM")
            .layer("MGGGGGM", "G.A.K.G", "G.....G", "G.A.K.G", "MGGGGGM")
            .layer("MMMMMMM", "HGMGMGH", "HGGGGGH", "HGMGMGH", "MMMMMMM")
            .controller('C').clear('.').block('M', ModBlocks.MACHINE_CASING).block('S', () -> Blocks.SMOOTH_STONE).block('A', () -> Blocks.GOLD_BLOCK).block('K', ModBlocks.STEEL_BLOCK)
            .wall('G', () -> Blocks.GLASS, List.of(ModBlocks.REINFORCED_GLASS))
            .wall('W', ModBlocks.MACHINE_CASING, List.of(ModBlocks.BANK_TERMINAL, ModBlocks.FLUID_HATCH, ModBlocks.ITEM_HATCH))
            .wall('H', ModBlocks.MACHINE_CASING, List.of(ModBlocks.FLUID_HATCH))
            .build();

    public ElectrolysisHallBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(ElectrolysisHallBlock::new);
    }

    @Override
    public MultiblockPattern multiblock() {
        return PATTERN;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ElectrolysisHallBlockEntity(pos, state);
    }
}
