package io.github.nishiki001.rttc.content.electric;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.content.bank.TerminalMachineBlock;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** A small chamber with windows in which Industrial TNT goes off, and presses what is around it. Nothing outside ever notices. */
public class ImplosionCompressorBlock extends TerminalMachineBlock {
    public static final MultiblockPattern PATTERN = MultiblockPattern.builder()
            .layer("MWM", "WWW", "MCM")
            .layer("MGM", "G.G", "MGM")
            .layer("MMM", "MHM", "MMM")
            .controller('C').clear('.').block('M', ModBlocks.MACHINE_CASING).block('G', ModBlocks.REINFORCED_GLASS).block('H', ModBlocks.HAZARD_BLOCK)
            .wall('W', ModBlocks.MACHINE_CASING, List.of(ModBlocks.BANK_TERMINAL, ModBlocks.ITEM_HATCH))
            .build();

    public ImplosionCompressorBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(ImplosionCompressorBlock::new);
    }

    @Override
    public MultiblockPattern multiblock() {
        return PATTERN;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ImplosionCompressorBlockEntity(pos, state);
    }
}
