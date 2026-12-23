package io.github.nishiki001.rttc.content.rail;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.electric.FacingElectricBlock;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.multiblock.MultiblockController;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** A gantry over the rails, which run between its legs, from side to side as seen from the front. */
public class LoadingStationBlock extends FacingElectricBlock implements MultiblockController {
    /** From the controller to the rails. */
    public static final int TO_RAILS = 2;
    public static final MultiblockPattern PATTERN = MultiblockPattern.builder()
            .layer("HHH", "   ", "   ", "   ", "HCH")
            .layer("S S", "   ", "   ", "   ", "S S")
            .layer("S S", "   ", "   ", "   ", "S S")
            .layer("BBB", " B ", " B ", " B ", "BBB")
            .controller('C')
            .block('S', ModBlocks.STEEL_BEAM)
            .block('B', ModBlocks.BRONZE_CASING)
            .wall('H', ModBlocks.BRONZE_CASING, List.of(ModBlocks.FLUID_HATCH, ModBlocks.ITEM_HATCH))
            .build();

    public LoadingStationBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(LoadingStationBlock::new);
    }

    @Override
    public MultiblockPattern multiblock() {
        return PATTERN;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new LoadingStationBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return Described.use(level, pos, player);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof LoadingStationBlockEntity station) {
            for (int slot = 0; slot < station.items.getSlots(); slot++) {
                popResource(level, pos, station.items.getStackInSlot(slot));
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
