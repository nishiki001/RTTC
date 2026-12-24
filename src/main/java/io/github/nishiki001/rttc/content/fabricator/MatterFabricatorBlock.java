package io.github.nishiki001.rttc.content.fabricator;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.content.bank.TerminalMachineBlock;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** A chamber of glass between two coils, with what is copied floating in its middle. */
public class MatterFabricatorBlock extends TerminalMachineBlock {
    /** From the controller back to the middle, and as far up. */
    public static final int RADIUS = 2;
    public static final MultiblockPattern PATTERN = MultiblockPattern.builder()
            .layer("MWWWM", "WRRRW", "WRNRW", "WRRRW", "MWCWM")
            .layer("MGGGM", "G...G", "G...G", "G...G", "MGGGM")
            .layer("MGGGM", "G...G", "G...G", "G...G", "MGGGM")
            .layer("MGGGM", "G...G", "G...G", "G...G", "MGGGM")
            .layer("MMMMM", "MRRRM", "MRNRM", "MRRRM", "MMMMM")
            .controller('C').clear('.').block('M', ModBlocks.MACHINE_CASING).block('R', ModBlocks.REACTOR_CASING).block('N', ModBlocks.WINDING).wall('G', () -> Blocks.GLASS, List.of(ModBlocks.REINFORCED_GLASS))
            .wall('W', ModBlocks.MACHINE_CASING, List.of(ModBlocks.BANK_TERMINAL, ModBlocks.ITEM_HATCH))
            .build();

    public MatterFabricatorBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(MatterFabricatorBlock::new);
    }

    @Override
    public MultiblockPattern multiblock() {
        return PATTERN;
    }

    static BlockPos middle(BlockPos controller, Direction facing) {
        return controller.relative(facing.getOpposite(), RADIUS).above(RADIUS);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MatterFabricatorBlockEntity(pos, state);
    }
}
