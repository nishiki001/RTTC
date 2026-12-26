package io.github.nishiki001.rttc.content.road;

import com.mojang.serialization.MapCodec;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Times laps for whoever crosses it, on foot or in anything that carries them. Several side by side are one line, and the first of them keeps the times. */
public class FinishLineBlock extends RoadMarkingBlock implements EntityBlock {
    static final int LONGEST = 32;

    public FinishLineBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(FinishLineBlock::new);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FinishLineBlockEntity(pos, state);
    }

    /** One of the two ways along the line, the same one whichever way it was painted. */
    private static Direction along(BlockState state) {
        return state.getValue(FACING).getAxis() == Direction.Axis.Z ? Direction.EAST : Direction.SOUTH;
    }

    private boolean continues(BlockState state, BlockState next) {
        return next.is(this) && next.getValue(FACING).getAxis() == state.getValue(FACING).getAxis();
    }

    /** The last one that belongs to the line at pos. */
    private BlockPos end(BlockGetter level, BlockPos pos, BlockState state, Direction way) {
        for (int i = 1; i < LONGEST && continues(state, level.getBlockState(pos.relative(way))); i++) {
            pos = pos.relative(way);
        }
        return pos;
    }

    BlockPos last(BlockGetter level, BlockPos first, BlockState state) {
        return end(level, first, state, along(state));
    }

    @Nullable
    public FinishLineBlockEntity first(Level level, BlockPos pos, BlockState state) {
        return level.getBlockEntity(end(level, pos, state, along(state).getOpposite())) instanceof FinishLineBlockEntity line ? line : null;
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (level.isClientSide || !(entity instanceof Player) && !entity.isVehicle()) {
            return;
        }
        List<ServerPlayer> players = entity.getSelfAndPassengers().filter(ServerPlayer.class::isInstance).map(ServerPlayer.class::cast).toList();
        FinishLineBlockEntity line = players.isEmpty() ? null : first(level, pos, state);
        if (line != null) {
            players.forEach(line::touch);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getBlockEntity(pos) instanceof FinishLineBlockEntity line) {
            line.watch(level);
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) {
            FinishLineBlockEntity line = first(level, pos, state);
            if (line != null) {
                line.tell(player);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** It may be the first one now, or join two lines. */
    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
        super.onPlace(state, level, pos, old, moved);
        BlockPos beside = pos.relative(along(state));
        if (!level.isClientSide && !old.is(this) && continues(state, level.getBlockState(beside))) {
            handOver(level.getBlockEntity(beside), first(level, pos, state));
        }
    }

    /** The next one is the first of the line now. */
    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moved) {
        BlockPos beside = pos.relative(along(state));
        if (!level.isClientSide && !next.is(this) && continues(state, level.getBlockState(beside))) {
            handOver(level.getBlockEntity(pos), level.getBlockEntity(beside));
        }
        super.onRemove(state, level, pos, next, moved);
    }

    private static void handOver(@Nullable BlockEntity from, @Nullable BlockEntity to) {
        if (from != to && from instanceof FinishLineBlockEntity old && to instanceof FinishLineBlockEntity line) {
            line.takeFrom(old);
        }
    }
}
