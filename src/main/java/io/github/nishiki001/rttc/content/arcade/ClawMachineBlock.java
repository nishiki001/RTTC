package io.github.nishiki001.rttc.content.arcade;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.machine.TurnableBlock;
import io.github.nishiki001.rttc.machine.TwoHigh;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/** Played at its front, and filled with prizes from any other side. See {@link ClawMachineBlockEntity}. */
public class ClawMachineBlock extends TurnableBlock implements EntityBlock {
    public ClawMachineBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(TwoHigh.HALF, DoubleBlockHalf.LOWER));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(ClawMachineBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, TwoHigh.HALF);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return TwoHigh.isUpper(state) ? null : new ClawMachineBlockEntity(pos, state);
    }

    @Nullable
    private static ClawMachineBlockEntity machine(Level level, BlockPos pos, BlockState state) {
        return level.getBlockEntity(TwoHigh.isUpper(state) ? pos.below() : pos) instanceof ClawMachineBlockEntity machine ? machine : null;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ClawMachineBlockEntity machine = machine(level, pos, state);
        if (machine == null || stack.isEmpty() || hit.getDirection() == state.getValue(FACING)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide) {
            ItemStack left = ItemHandlerHelper.insertItemStacked(machine.prizes, stack.copy(), false);
            if (!player.hasInfiniteMaterials()) {
                player.setItemInHand(hand, left);
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        ClawMachineBlockEntity machine = machine(level, pos, state);
        if (machine != null && level instanceof ServerLevel server) {
            if (hit.getDirection() == state.getValue(FACING)) {
                String message = machine.press(server);
                if (message != null) {
                    player.displayClientMessage(Component.translatable("message.rttc.claw_machine." + message), true);
                }
            } else if (player.getMainHandItem().isEmpty()) {
                player.getInventory().placeItemBackInInventory(machine.takeOut());
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getBlockEntity(pos) instanceof ClawMachineBlockEntity machine) {
            machine.check(level);
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof ClawMachineBlockEntity machine) {
            machine.drop();
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return TwoHigh.fits(context) ? super.getStateForPlacement(context) : null;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        TwoHigh.placeUpper(level, pos, state);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction side, BlockState neighbour, LevelAccessor level, BlockPos pos, BlockPos neighbourPos) {
        return TwoHigh.together(state, side, neighbour);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        TwoHigh.breakLower(level, pos, state, player);
        return super.playerWillDestroy(level, pos, state, player);
    }
}
