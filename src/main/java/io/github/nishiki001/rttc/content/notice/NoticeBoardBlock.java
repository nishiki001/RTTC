package io.github.nishiki001.rttc.content.notice;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.machine.WallBoardBlock;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Shows a page of the book that is pinned to it, as large as the board. */
public class NoticeBoardBlock extends WallBoardBlock {
    public static final MapCodec<NoticeBoardBlock> CODEC = simpleCodec(NoticeBoardBlock::new);

    public NoticeBoardBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<NoticeBoardBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new NoticeBoardBlockEntity(pos, state);
    }

    /** Only when boards come or go. */
    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getBlockEntity(pos) instanceof NoticeBoardBlockEntity board) {
            board.setSize(size(level, pos, state));
            if (board.size() == null && !board.book().isEmpty() && board(level, pos, state) instanceof NoticeBoardBlockEntity first && first.book().isEmpty()) {
                first.takeOver(board);
            }
        }
    }

    @Nullable
    private static NoticeBoardBlockEntity board(Level level, BlockPos pos, BlockState state) {
        return first(level, pos, state) instanceof BlockPos first && level.getBlockEntity(first) instanceof NoticeBoardBlockEntity board ? board : null;
    }

    /** A book or a dye. */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        DyeColor dye = DyeColor.getColor(stack);
        boolean book = stack.is(ItemTags.LECTERN_BOOKS);
        if (!book && dye == null || !player.mayBuild()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide && board(level, pos, state) instanceof NoticeBoardBlockEntity board) {
            if (book) {
                ItemStack old = board.book();
                board.setBook(stack.consumeAndReturn(1, player));
                if (!old.isEmpty()) {
                    player.getInventory().placeItemBackInInventory(old);
                }
                level.playSound(null, pos, SoundEvents.BOOK_PUT, SoundSource.BLOCKS, 1, 1);
            } else if (board.colour() != dye) {
                board.setColour(dye);
                stack.consume(1, player);
                level.playSound(null, pos, SoundEvents.DYE_USE, SoundSource.BLOCKS, 1, 1);
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    /** The next page, or the book back. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && board(level, pos, state) instanceof NoticeBoardBlockEntity board && !board.book().isEmpty()) {
            if (!player.isSecondaryUseActive()) {
                board.turnPage();
                level.playSound(null, pos, SoundEvents.BOOK_PAGE_TURN, SoundSource.BLOCKS, 1, 1);
            } else if (player.mayBuild()) {
                player.getInventory().placeItemBackInInventory(board.book());
                board.setBook(ItemStack.EMPTY);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof NoticeBoardBlockEntity board) {
            popResource(level, pos, board.book());
        }
        super.onRemove(state, level, pos, newState, moved);
    }
}
