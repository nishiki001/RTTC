package io.github.nishiki001.rttc.content.electric;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.electric.FacingElectricBlock;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.multiblock.MultiblockController;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

/** A bath behind glass with electrodes of gold and steel: the {@link ElectrolyzerBlockEntity electrolyzer} for a whole factory. */
public class ElectrolysisHallBlock extends FacingElectricBlock implements MultiblockController {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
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
        registerDefaultState(defaultBlockState().setValue(LIT, false));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(ElectrolysisHallBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(LIT);
    }

    @Override
    public MultiblockPattern multiblock() {
        return PATTERN;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ElectrolysisHallBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return Described.use(level, pos, player);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof ElectrolysisHallBlockEntity hall) {
            for (int slot = 0; slot < hall.items.getSlots(); slot++) {
                popResource(level, pos, hall.items.getStackInSlot(slot));
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
