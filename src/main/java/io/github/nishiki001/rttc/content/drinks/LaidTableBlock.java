package io.github.nishiki001.rttc.content.drinks;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Food and cups on a table, one in each quarter. It is there as long as something is on it, and has no item. */
public class LaidTableBlock extends BaseEntityBlock {
    private static final VoxelShape SHAPE = box(1, 0, 1, 15, 3, 15);

    public LaidTableBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(LaidTableBlock::new);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new LaidTableBlockEntity(pos, state);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return level.getBlockState(pos.below()).is(ModBlocks.TABLE);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction side, BlockState neighbour, LevelAccessor level, BlockPos pos, BlockPos next) {
        return side == Direction.DOWN && !canSurvive(state, level, pos) ? Blocks.AIR.defaultBlockState() : state;
    }

    private static boolean belongsOnTable(ItemStack stack) {
        return stack.has(DataComponents.FOOD) || stack.is(ModItems.CUP);
    }

    private static int quarter(BlockPos pos, BlockHitResult hit) {
        return (hit.getLocation().x - pos.getX() > 0.5 ? 1 : 0) + (hit.getLocation().z - pos.getZ() > 0.5 ? 2 : 0);
    }

    /** Puts one of these where somebody clicked on the table, or what is on it already. pos is above the table. */
    public static ItemInteractionResult serve(ItemStack stack, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        BlockState there = level.getBlockState(pos);
        if (!belongsOnTable(stack) || !player.mayBuild() || !there.isAir() && !there.is(ModBlocks.LAID_TABLE)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide) {
            if (there.isAir()) {
                level.setBlockAndUpdate(pos, ModBlocks.LAID_TABLE.get().defaultBlockState());
            }
            if (level.getBlockEntity(pos) instanceof LaidTableBlockEntity table && table.get(quarter(pos, hit)).isEmpty()) {
                table.set(quarter(pos, hit), stack.consumeAndReturn(1, player));
                level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 1, 1);
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        return serve(stack, level, pos, player, hit);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty() || !(level.getBlockEntity(pos) instanceof LaidTableBlockEntity table) || table.get(quarter(pos, hit)).isEmpty()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            player.getInventory().placeItemBackInInventory(table.set(quarter(pos, hit), ItemStack.EMPTY));
            level.playSound(null, pos, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 1, 1);
            if (table.isEmpty()) {
                level.removeBlock(pos, false);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof LaidTableBlockEntity table) {
            for (int i = 0; i < LaidTableBlockEntity.PLACES; i++) {
                Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), table.get(i));
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
