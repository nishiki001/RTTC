package io.github.nishiki001.rttc.content.moon;

import io.github.nishiki001.rttc.content.bank.TerminalMachineBlock;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.List;
import javax.annotation.Nullable;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** A tower that holds a dome of air above it. */
public class AtmosphereSpireBlock extends TerminalMachineBlock {
    /** From the controller back to the middle, up to the ring and up to the light. */
    public static final int TO_MIDDLE = 3, RING = 9, TOP = 12;
    public static final MultiblockPattern PATTERN = MultiblockPattern.builder()
            .layer("  WWW  ", " WSSSW ", "WSSSSSW", "WSSSSSW", "WSSSSSW", " WSSSW ", "  WCW  ")
            .layer("       ", " T   T ", "   K   ", "  KKK  ", "   K   ", " T   T ", "       ")
            .layer("       ", " T   T ", "   K   ", "  KKK  ", "   K   ", " T   T ", "       ")
            .layer("       ", " T   T ", "   K   ", "  KKK  ", "   K   ", " T   T ", "       ")
            .layer("       ", "  TTT  ", " TTTTT ", " TTKTT ", " TTTTT ", "  TTT  ", "       ")
            .layer("       ", "       ", "   T   ", "  TKT  ", "   T   ", "       ", "       ")
            .layer("       ", "       ", "   T   ", "  TKT  ", "   T   ", "       ", "       ")
            .layer("       ", "       ", "   T   ", "  TKT  ", "   T   ", "       ", "       ")
            .layer("       ", "       ", "   T   ", "  TKT  ", "   T   ", "       ", "       ")
            .layer("       ", "  KTK  ", " K T K ", " TTTTT ", " K T K ", "  KTK  ", "       ")
            .layer("       ", "       ", "       ", "   T   ", "       ", "       ", "       ")
            .layer("       ", "       ", "       ", "   T   ", "       ", "       ", "       ")
            .layer("       ", "       ", "       ", "   L   ", "       ", "       ", "       ")
            .controller('C').block('S', () -> Blocks.IRON_BLOCK).block('T', ModBlocks.TITANIUM_SHELL).block('K', ModBlocks.FUSION_COIL).block('L', () -> Blocks.SEA_LANTERN)
            .wall('W', ModBlocks.MACHINE_CASING, List.of(ModBlocks.BANK_TERMINAL, ModBlocks.FLUID_HATCH))
            .build();

    public AtmosphereSpireBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(AtmosphereSpireBlock::new);
    }

    @Override
    public MultiblockPattern multiblock() {
        return PATTERN;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new AtmosphereSpireBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? (l, pos, s, be) -> ((AtmosphereSpireBlockEntity) be).clientTick() : super.getTicker(level, state, type);
    }
}
