package io.github.nishiki001.rttc.content.asteroid;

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

/** A funnel as wide as a house that looks up. */
public class AsteroidCatcherBlock extends TerminalMachineBlock {
    /** From the controller back to the middle, and up to its highest blocks. */
    public static final int TO_MIDDLE = 4, TOP = 6;
    public static final MultiblockPattern PATTERN = MultiblockPattern.builder()
            .layer("           ", "   WWWWW   ", "  WSSSSSW  ", " WSSSSSSSW ", " WSSSSSSSW ", " WSSSSSSSW ", " WSSSSSSSW ", " WSSSSSSSW ", "  WSSSSSW  ", "   WWCWW   ", "           ")
            .layer("           ", "   TTTTT   ", "  T.....T  ", " T.......T ", " T.......T ", " T.......T ", " T.......T ", " T.......T ", "  T.....T  ", "   TTTTT   ", "           ")
            .layer("           ", "   TTTTT   ", "  T.....T  ", " T.......T ", " T.......T ", " T.......T ", " T.......T ", " T.......T ", "  T.....T  ", "   TTTTT   ", "           ")
            .layer("   TKKKT   ", "  T.....T  ", " T.......T ", "T.........T", "K.........K", "K.........K", "K.........K", "T.........T", " T.......T ", "  T.....T  ", "   TKKKT   ")
            .layer("   TTKTT   ", "  T.....T  ", " T.......T ", "T.........T", "T.........T", "K.........K", "T.........T", "T.........T", " T.......T ", "  T.....T  ", "   TTKTT   ")
            .layer("     K     ", "           ", "           ", "           ", "           ", "K         K", "           ", "           ", "           ", "           ", "     K     ")
            .layer("     K     ", "           ", "           ", "           ", "           ", "K         K", "           ", "           ", "           ", "           ", "     K     ")
            .controller('C').clear('.').block('S', () -> Blocks.IRON_BLOCK).block('T', ModBlocks.TITANIUM_SHELL).block('K', ModBlocks.FUSION_COIL)
            .wall('W', ModBlocks.MACHINE_CASING, List.of(ModBlocks.BANK_TERMINAL, ModBlocks.ITEM_HATCH))
            .build();

    public AsteroidCatcherBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(AsteroidCatcherBlock::new);
    }

    @Override
    public MultiblockPattern multiblock() {
        return PATTERN;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new AsteroidCatcherBlockEntity(pos, state);
    }
}
