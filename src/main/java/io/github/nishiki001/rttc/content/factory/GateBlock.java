package io.github.nishiki001.rttc.content.factory;

import io.github.nishiki001.rttc.network.BlockNetworks;
import java.util.ArrayDeque;
import java.util.LinkedHashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;

/** Something of any size that closes an opening: all that touch each other in one plane open together, by hand or by a signal at any of them. */
public abstract class GateBlock extends Block {
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN, POWERED = BlockStateProperties.POWERED;
    /** Whether it is the last one on the side where the gate stays, so that the roll is here. */
    public static final BooleanProperty TOP = BooleanProperty.create("top");
    private static final int MOST = 1024;

    protected GateBlock(Properties properties) {
        super(properties);
        registerDefaultState(this.stateDefinition.any().setValue(OPEN, false).setValue(POWERED, false).setValue(TOP, true));
    }

    /** The way one walks through it. Only what is beside that belongs to the same gate. */
    protected abstract Direction.Axis across(BlockState state);

    /** Whether both lie in the same plane, if one is beside the other. */
    protected abstract boolean goesWith(BlockState state, BlockState next);

    /** The side where the gate stays when it is open. */
    protected Direction rollSide(BlockState state) {
        return Direction.UP;
    }

    /** The state after it has been opened or closed. */
    protected BlockState moved(BlockState state, boolean open) {
        return state.setValue(OPEN, open);
    }

    private boolean isLast(BlockState state, BlockState next) {
        return !belongs(state, next, rollSide(state)) || rollSide(next) != rollSide(state);
    }

    /** The state of a new one, however open it is. */
    protected abstract BlockState facing(BlockPlaceContext context);

    protected abstract void playSound(Level level, BlockPos pos, boolean open);

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = facing(context);
        boolean open = false;
        for (Direction side : Direction.values()) {
            BlockState next = level.getBlockState(pos.relative(side));
            open |= belongs(state, next, side) && next.getValue(OPEN);
        }
        return state.setValue(OPEN, open).setValue(TOP, isLast(state, level.getBlockState(pos.relative(rollSide(state)))));
    }

    protected final boolean belongs(BlockState state, BlockState next, Direction side) {
        return side.getAxis() != across(state) && next.is(this) && goesWith(state, next);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction side, BlockState neighbour, LevelAccessor level, BlockPos pos, BlockPos next) {
        return side == rollSide(state) ? state.setValue(TOP, isLast(state, neighbour)) : state;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
        if (!old.is(this) && level instanceof ServerLevel server) {
            join(state, server, pos);
            checkSignal(state, level, pos);
        }
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos from, boolean moved) {
        checkSignal(state, level, pos);
    }

    /** Between an open and a closed one: from now on they are one gate, and as open as the new part. */
    private void join(BlockState state, ServerLevel level, BlockPos pos) {
        for (Direction side : Direction.values()) {
            LevelChunk chunk = BlockNetworks.loadedChunk(level, pos.relative(side));
            BlockState next = chunk == null ? state : chunk.getBlockState(pos.relative(side));
            if (belongs(state, next, side) && next.getValue(OPEN) != state.getValue(OPEN)) {
                move(level, pos, gate(level, pos, state), state.getValue(OPEN));
                return;
            }
        }
    }

    /** It may have been the one with the signal. */
    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moved) {
        super.onRemove(state, level, pos, next, moved);
        if (!next.is(this) && state.getValue(POWERED) && level instanceof ServerLevel server) {
            for (Direction side : Direction.values()) {
                LevelChunk chunk = BlockNetworks.loadedChunk(server, pos.relative(side));
                if (chunk != null && belongs(state, chunk.getBlockState(pos.relative(side)), side)) {
                    Set<BlockPos> rest = gate(server, pos.relative(side), state);
                    if (rest.stream().noneMatch(p -> level.getBlockState(p).getValue(POWERED))) {
                        move(server, pos, rest, false);
                    }
                }
            }
        }
    }

    /** One signal is enough for the whole gate. */
    private void checkSignal(BlockState state, Level level, BlockPos pos) {
        boolean powered = level.hasNeighborSignal(pos);
        if (powered == state.getValue(POWERED) || !(level instanceof ServerLevel server)) {
            return;
        }
        level.setBlock(pos, state.setValue(POWERED, powered), Block.UPDATE_CLIENTS);
        Set<BlockPos> gate = gate(server, pos, state);
        for (BlockPos other : gate) {
            if (!other.equals(pos) && level.getBlockState(other).getValue(POWERED)) {
                return; // it stays as it is
            }
        }
        move(server, pos, gate, powered);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel server) {
            move(server, pos, gate(server, pos, state), !state.getValue(OPEN));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private void move(ServerLevel level, BlockPos pos, Set<BlockPos> gate, boolean open) {
        boolean moved = false;
        for (BlockPos part : gate) {
            BlockState state = level.getBlockState(part);
            if (state.getValue(OPEN) != open) {
                level.setBlock(part, moved(state, open), Block.UPDATE_CLIENTS);
                moved = true;
            }
        }
        if (moved) {
            playSound(level, pos, open);
            level.gameEvent(null, open ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);
        }
    }

    /** Everything that opens together with this one, as far as it is loaded. */
    private Set<BlockPos> gate(ServerLevel level, BlockPos start, BlockState state) {
        Set<BlockPos> gate = new LinkedHashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        gate.add(start);
        queue.add(start);
        while (!queue.isEmpty() && gate.size() < MOST) {
            BlockPos pos = queue.remove();
            for (Direction side : Direction.values()) {
                BlockPos next = pos.relative(side);
                LevelChunk chunk = gate.contains(next) ? null : BlockNetworks.loadedChunk(level, next);
                if (chunk != null && belongs(state, chunk.getBlockState(next), side)) {
                    gate.add(next);
                    queue.add(next);
                }
            }
        }
        return gate;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return state.getValue(OPEN);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(OPEN, POWERED, TOP);
    }
}
