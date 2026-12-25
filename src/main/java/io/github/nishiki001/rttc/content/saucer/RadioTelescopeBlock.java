package io.github.nishiki001.rttc.content.saucer;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.content.bank.TerminalMachineBlock;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** The controller of the tower that a huge dish turns on. The dish itself is only drawn. */
public class RadioTelescopeBlock extends TerminalMachineBlock {
    /** From the controller back to the middle, and from its bottom up to the top of the tower. */
    public static final int TO_MIDDLE = 2, TOP = 8;
    public static final MultiblockPattern PATTERN = MultiblockPattern.builder()
            .layer("MWWWM", "WMMMW", "WMMMW", "WMMMW", "MWCWM")
            .layer("S   S", " SGS ", " GNG ", " SGS ", "S   S")
            .layer("S   S", " SGS ", " GNG ", " SGS ", "S   S")
            .layer("SMMMS", "MMMMM", "MMNMM", "MMMMM", "SMMMS")
            .layer("     ", " SMS ", " MNM ", " SMS ", "     ")
            .layer("     ", " SMS ", " MNM ", " SMS ", "     ")
            .layer("     ", " SMS ", " MNM ", " SMS ", "     ")
            .layer("     ", " SSS ", " SNS ", " SSS ", "     ")
            .controller('C').block('M', ModBlocks.MACHINE_CASING).block('S', ModBlocks.STEEL_BLOCK).block('G', ModBlocks.REINFORCED_GLASS).block('N', ModBlocks.WINDING)
            .wall('W', ModBlocks.MACHINE_CASING, List.of(ModBlocks.BANK_TERMINAL, ModBlocks.ITEM_HATCH))
            .build();

    public RadioTelescopeBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(RadioTelescopeBlock::new);
    }

    @Override
    public MultiblockPattern multiblock() {
        return PATTERN;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new RadioTelescopeBlockEntity(pos, state);
    }
}
