package io.github.nishiki001.rttc.content.builder;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.content.electric.AreaMachineBlock;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Builds what is on a blueprint, right behind it. Sneak and right-click to take the blueprint out. */
public class BuilderBlock extends AreaMachineBlock {
    public BuilderBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(BuilderBlock::new);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BuilderBlockEntity(pos, state);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!stack.has(ModDataComponents.BLUEPRINT) || !(level.getBlockEntity(pos) instanceof BuilderBlockEntity builder)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide) {
            ItemStack before = builder.insert(stack.split(1));
            if (!before.isEmpty()) {
                player.getInventory().placeItemBackInInventory(before);
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player.isShiftKeyDown() && player.getMainHandItem().isEmpty() && level.getBlockEntity(pos) instanceof BuilderBlockEntity builder) {
            if (!level.isClientSide) {
                player.setItemInHand(InteractionHand.MAIN_HAND, builder.insert(ItemStack.EMPTY));
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return Described.use(level, pos, player);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof BuilderBlockEntity builder) {
            Block.popResource(level, pos, builder.blueprint());
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
