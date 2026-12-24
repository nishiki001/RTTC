package io.github.nishiki001.rttc.content.gauge;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.machine.WallBoardBlock;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Shows in big numbers what a gauge would, for the block it hangs on or for one further away, see {@link DisplayBoardItem}. Those that show the same are one. */
public class DisplayBoardBlock extends WallBoardBlock {
    public static final MapCodec<DisplayBoardBlock> CODEC = simpleCodec(DisplayBoardBlock::new);
    private static final int INTERVAL = 10;

    public DisplayBoardBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<DisplayBoardBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DisplayBoardBlockEntity(pos, state);
    }

    @Override
    protected boolean belong(BlockGetter level, BlockPos pos, BlockPos other) {
        return level.getBlockEntity(pos) instanceof DisplayBoardBlockEntity one && level.getBlockEntity(other) instanceof DisplayBoardBlockEntity two && one.target().equals(two.target());
    }

    /** Without anything to show, it makes the one next to it larger. */
    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level instanceof ServerLevel server && level.getBlockEntity(pos) instanceof DisplayBoardBlockEntity board && !board.isLinked() && Reading.of(server, board.target()) == null) {
            for (Direction side : new Direction[] {right(state).getOpposite(), right(state), Direction.DOWN, Direction.UP}) {
                if (level.getBlockState(pos.relative(side)) == state && level.getBlockEntity(pos.relative(side)) instanceof DisplayBoardBlockEntity other && other.isLinked()
                        && other.target().closerThan(pos, DisplayBoardItem.REACH)) {
                    board.link(other.target());
                    return;
                }
            }
        }
    }

    /** Only the one that draws goes on. */
    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getBlockEntity(pos) instanceof DisplayBoardBlockEntity board && board.look(level)) {
            level.scheduleTick(pos, this, INTERVAL);
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel server && level.getBlockEntity(pos) instanceof DisplayBoardBlockEntity board) {
            Reading reading = Reading.of(server, board.target());
            player.displayClientMessage(reading == null ? Component.translatable("message.rttc.gauge.nothing") : reading.text(), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
