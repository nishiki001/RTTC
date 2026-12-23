package io.github.nishiki001.rttc.content.export;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.electric.FacingElectricBlock;
import io.github.nishiki001.rttc.kinetic.MachineFilling;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.multiblock.MultiblockController;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** The counter of an open shed. What is wanted is written on the wall behind it. */
public class ExportDepotBlock extends FacingElectricBlock implements MultiblockController {
    /** From the counter to the wall. */
    public static final int TO_WALL = 2;
    public static final MultiblockPattern PATTERN = MultiblockPattern.builder()
            .layer("WWWWW", "WWWWW", "WWCWW")
            .layer("SIIIS", "     ", "S   S")
            .layer("SIIIS", "     ", "S   S")
            .layer("IIIII", "IIIII", "IIIII")
            .controller('C').block('S', ModBlocks.STEEL_BEAM).block('I', () -> ModBlocks.SHEETS.get(1).block().get())
            .wall('W', ModBlocks.TREATED_PLANKS, List.of(ModBlocks.ITEM_HATCH, ModBlocks.FLUID_HATCH))
            .build();

    public ExportDepotBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(ExportDepotBlock::new);
    }

    @Override
    public MultiblockPattern multiblock() {
        return PATTERN;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ExportDepotBlockEntity(pos, state);
    }

    /** What is wanted goes in by hand, too. */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        return level.getBlockEntity(pos) instanceof ExportDepotBlockEntity depot && depot.isOpen() ? MachineFilling.use(stack, level, player, hand, depot.fluids, depot.goods)
                : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return Described.use(level, pos, player);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof ExportDepotBlockEntity depot) {
            for (int slot = 0; slot < depot.rewards.getSlots(); slot++) {
                popResource(level, pos, depot.rewards.getStackInSlot(slot));
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
