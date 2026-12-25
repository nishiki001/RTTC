package io.github.nishiki001.rttc.content.ion;

import io.github.nishiki001.rttc.content.bank.TerminalMachineBlock;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.List;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** A coil as tall as a house that charges what people carry around it. */
public class InductionSpireBlock extends TerminalMachineBlock {
    /** From the controller back to the middle, up to the ring and up to the crystal. */
    public static final int TO_MIDDLE = 2, RING = 7, TOP = 8;
    public static final MultiblockPattern PATTERN = MultiblockPattern.builder()
            .layer(" WWW ", "WSSSW", "WSSSW", "WSSSW", " WCW ")
            .layer("     ", " TPT ", " PSP ", " TPT ", "     ")
            .layer("     ", " TPT ", " PSP ", " TPT ", "     ")
            .layer("     ", "  P  ", " PSP ", "  P  ", "     ")
            .layer("     ", "  P  ", " PSP ", "  P  ", "     ")
            .layer("     ", "  P  ", " PSP ", "  P  ", "     ")
            .layer("     ", "  P  ", " PSP ", "  P  ", "     ")
            .layer(" TTT ", "TTTTT", "TTSTT", "TTTTT", " TTT ")
            .layer("     ", "     ", "  I  ", "     ", "     ")
            .controller('C').block('S', () -> Blocks.IRON_BLOCK).block('T', ModBlocks.TITANIUM_SHELL).block('P', () -> Blocks.COPPER_BLOCK).block('I', ModBlocks.ION_CRYSTAL_BLOCK)
            .wall('W', ModBlocks.MACHINE_CASING, List.of(ModBlocks.BANK_TERMINAL))
            .build();

    public InductionSpireBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(InductionSpireBlock::new);
    }

    @Override
    public MultiblockPattern multiblock() {
        return PATTERN;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new InductionSpireBlockEntity(pos, state);
    }
}
