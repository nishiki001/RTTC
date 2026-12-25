package io.github.nishiki001.rttc.content.leaching;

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

/** A round basin of acid with a rake that turns in it. */
public class LeachingPlantBlock extends TerminalMachineBlock {
    /** From the controller back to the middle. */
    public static final int TO_MIDDLE = 3;
    public static final MultiblockPattern PATTERN = MultiblockPattern.builder()
            .layer("  WWW  ", " WSSSW ", "WSSSSSW", "WSSMSSW", "WSSSSSW", " WSSSW ", "  WCW  ")
            .layer("  GGG  ", " G...G ", "G.....G", "G..M..G", "G.....G", " G...G ", "  GGG  ")
            .layer("  MMM  ", " M...M ", "M.....M", "M..M..M", "M.....M", " M...M ", "  MMM  ")
            .controller('C').clear('.').block('M', ModBlocks.MACHINE_CASING).block('S', () -> Blocks.SMOOTH_STONE)
            .wall('G', () -> Blocks.GLASS, List.of(ModBlocks.REINFORCED_GLASS))
            .wall('W', ModBlocks.MACHINE_CASING, List.of(ModBlocks.BANK_TERMINAL, ModBlocks.FLUID_HATCH, ModBlocks.ITEM_HATCH))
            .build();

    public LeachingPlantBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(LeachingPlantBlock::new);
    }

    @Override
    public MultiblockPattern multiblock() {
        return PATTERN;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new LeachingPlantBlockEntity(pos, state);
    }
}
