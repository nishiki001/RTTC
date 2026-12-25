package io.github.nishiki001.rttc.content.crystal;

import io.github.nishiki001.rttc.content.bank.TerminalMachineBlock;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.List;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** A tall glass basin, open at the top, in which one crystal grows. */
public class CrystalVatBlock extends TerminalMachineBlock {
    /** From the controller back to the middle. */
    public static final int TO_MIDDLE = 2;
    /** Of the glass. */
    public static final int HEIGHT = 4;
    public static final MultiblockPattern PATTERN = pattern();

    public CrystalVatBlock(Properties properties) {
        super(properties);
    }

    private static MultiblockPattern pattern() {
        MultiblockPattern.Builder pattern = MultiblockPattern.builder().layer("WWWWW", "WSSSW", "WSSSW", "WSSSW", "WWCWW");
        for (int i = 0; i < HEIGHT; i++) {
            pattern.layer("MGGGM", "G...G", "G...G", "G...G", "MGGGM");
        }
        return pattern.layer("MMMMM", "M...M", "M...M", "M...M", "MMMMM").controller('C').clear('.').block('M', ModBlocks.MACHINE_CASING).block('S', () -> Blocks.SMOOTH_STONE)
                .wall('G', () -> Blocks.GLASS, List.of(ModBlocks.REINFORCED_GLASS)).wall('W', ModBlocks.MACHINE_CASING, List.of(ModBlocks.BANK_TERMINAL, ModBlocks.FLUID_HATCH, ModBlocks.ITEM_HATCH)).build();
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(CrystalVatBlock::new);
    }

    @Override
    public MultiblockPattern multiblock() {
        return PATTERN;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CrystalVatBlockEntity(pos, state);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof CrystalVatBlockEntity vat) {
            vat.dropCrystal();
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
