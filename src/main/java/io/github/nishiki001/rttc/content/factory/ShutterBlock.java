package io.github.nishiki001.rttc.content.factory;

import io.github.nishiki001.rttc.network.BlockNetworks;
import java.util.ArrayDeque;
import java.util.LinkedHashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A gate of any size: all shutters that touch each other in one plane open together, and then only the roll at the top is left. */
public class ShutterBlock extends Block {
    /** Across the gate, the way one walks through it. */
    public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN, POWERED = BlockStateProperties.POWERED;
    /** Whether none is above it, so that the roll is here. */
    public static final BooleanProperty TOP = BooleanProperty.create("top");
    private static final int MOST = 1024;
    private static final VoxelShape PLATE_X = Block.box(7, 0, 0, 9, 16, 16), PLATE_Z = Block.box(0, 0, 7, 16, 16, 9);
    private static final VoxelShape ROLL_X = Block.box(4, 8, 0, 12, 16, 16), ROLL_Z = Block.box(0, 8, 4, 16, 16, 12);
    private static final VoxelShape BOTH_X = Shapes.or(PLATE_X, ROLL_X), BOTH_Z = Shapes.or(PLATE_Z, ROLL_Z);

    public ShutterBlock(Properties properties) {
        super(properties);
        registerDefaultState(this.stateDefinition.any().setValue(AXIS, Direction.Axis.Z).setValue(OPEN, false).setValue(POWERED, false).setValue(TOP, true));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        boolean x = state.getValue(AXIS) == Direction.Axis.X, top = state.getValue(TOP);
        if (state.getValue(OPEN)) {
            return !top ? Shapes.empty() : x ? ROLL_X : ROLL_Z;
        }
        return top ? x ? BOTH_X : BOTH_Z : x ? PLATE_X : PLATE_Z;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = defaultBlockState().setValue(AXIS, context.getHorizontalDirection().getAxis());
        boolean open = false;
        for (Direction side : Direction.values()) {
            BlockState next = level.getBlockState(pos.relative(side));
            open |= belongs(state, next, side) && next.getValue(OPEN);
        }
        return state.setValue(OPEN, open).setValue(TOP, !belongs(state, level.getBlockState(pos.above()), Direction.UP));
    }

    private boolean belongs(BlockState state, BlockState next, Direction side) {
        return side.getAxis() != state.getValue(AXIS) && next.is(this) && next.getValue(AXIS) == state.getValue(AXIS);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction side, BlockState neighbour, LevelAccessor level, BlockPos pos, BlockPos next) {
        return side == Direction.UP ? state.setValue(TOP, !belongs(state, neighbour, side)) : state;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
        if (!old.is(this)) {
            checkSignal(state, level, pos);
        }
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos from, boolean moved) {
        checkSignal(state, level, pos);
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
                level.setBlock(part, state.setValue(OPEN, open), Block.UPDATE_CLIENTS);
                moved = true;
            }
        }
        if (moved) {
            level.playSound(null, pos, open ? SoundEvents.IRON_DOOR_OPEN : SoundEvents.IRON_DOOR_CLOSE, SoundSource.BLOCKS, 1, 0.6F);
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
    protected BlockState rotate(BlockState state, Rotation rotation) {
        boolean turn = rotation == Rotation.CLOCKWISE_90 || rotation == Rotation.COUNTERCLOCKWISE_90;
        return turn ? state.setValue(AXIS, state.getValue(AXIS) == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X) : state;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return state.getValue(OPEN);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AXIS, OPEN, POWERED, TOP);
    }
}
