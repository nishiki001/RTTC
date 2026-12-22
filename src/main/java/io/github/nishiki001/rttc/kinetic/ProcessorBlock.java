package io.github.nishiki001.rttc.kinetic;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * A machine without a screen that turns one item into another. Items go in by hand, by hopper or by falling on top; the result
 * comes out of the front.
 */
public abstract class ProcessorBlock extends FacingMachineBlock {
    protected ProcessorBlock(Properties properties) {
        super(properties);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : (l, pos, s, be) -> ((ProcessorBlockEntity<?>) be).serverTick();
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand,
            BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof ProcessorBlockEntity<?> machine) || !machine.accepts(stack)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide) {
            ItemStack rest = machine.insert(stack);
            if (!player.hasInfiniteMaterials()) {
                player.setItemInHand(hand, rest);
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    /** Also called for items lying on top. */
    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (!level.isClientSide && entity instanceof ItemEntity item && item.isAlive()
                && level.getBlockEntity(pos) instanceof ProcessorBlockEntity<?> machine && machine.accepts(item.getItem())) {
            ItemStack rest = machine.insert(item.getItem().copy());
            if (rest.isEmpty()) {
                item.discard();
            } else if (rest.getCount() != item.getItem().getCount()) {
                item.setItem(rest);
            }
        }
        super.stepOn(level, pos, state, entity);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        Containers.dropContentsOnDestroy(state, newState, level, pos);
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
