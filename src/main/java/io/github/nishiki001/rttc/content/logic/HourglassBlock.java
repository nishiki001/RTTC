package io.github.nishiki001.rttc.content.logic;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.machine.Described;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A click or a pulse from behind turns it over, and when the sand is through it gives a signal to the front, until it is turned again. */
public class HourglassBlock extends BaseEntityBlock implements Described.ByPlace {
    /** Where the signal comes out, as with a repeater. */
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    /** Whether the sand is through. */
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    /** Whether there is a signal behind it. */
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    private static final VoxelShape SHAPE = box(3, 0, 3, 13, 16, 13);
    private static final int MOST = 15;

    public HourglassBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(LIT, false).setValue(POWERED, false));
    }

    @Override
    protected MapCodec<HourglassBlock> codec() {
        return simpleCodec(HourglassBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, LIT, POWERED);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new HourglassBlockEntity(pos, state);
    }

    /** All of it turns, so the renderer draws it. */
    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState().setValue(FACING, context.getHorizontalDirection());
        return state.setValue(POWERED, isPulled(context.getLevel(), context.getClickedPos(), state));
    }

    private static boolean isPulled(Level level, BlockPos pos, BlockState state) {
        Direction behind = state.getValue(FACING).getOpposite();
        return level.hasSignal(pos.relative(behind), behind);
    }

    /** Sneaking takes more or less sand. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel server && level.getBlockEntity(pos) instanceof HourglassBlockEntity glass) {
            if (player.isSecondaryUseActive()) {
                glass.refill(server);
            } else {
                glass.turn(server);
            }
            player.displayClientMessage(glass.describe(), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos from, boolean moved) {
        if (level instanceof ServerLevel server) {
            boolean pulled = isPulled(level, pos, state);
            if (pulled != state.getValue(POWERED)) {
                level.setBlock(pos, state.setValue(POWERED, pulled), UPDATE_CLIENTS);
                if (pulled && level.getBlockEntity(pos) instanceof HourglassBlockEntity glass) {
                    glass.turn(server);
                }
            }
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getBlockEntity(pos) instanceof HourglassBlockEntity glass) {
            glass.run(level);
        }
    }

    static void light(ServerLevel level, BlockPos pos, boolean lit) {
        BlockState state = level.getBlockState(pos);
        if (state.getValue(LIT) != lit) {
            level.setBlockAndUpdate(pos, state.setValue(LIT, lit));
            tellFront(level, pos, state);
        }
    }

    /** What stands behind a block that gets the signal. */
    private static void tellFront(Level level, BlockPos pos, BlockState state) {
        BlockPos front = pos.relative(state.getValue(FACING));
        level.updateNeighborsAtExceptFromFacing(front, state.getBlock(), state.getValue(FACING).getOpposite());
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moved) {
        super.onRemove(state, level, pos, next, moved);
        if (!next.is(this) && state.getValue(LIT)) {
            tellFront(level, pos, state);
        }
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
        return state.getValue(LIT) && side == state.getValue(FACING).getOpposite() ? MOST : 0;
    }

    @Override
    protected int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
        return getSignal(state, level, pos, side);
    }

    @Override
    public boolean canConnectRedstone(BlockState state, BlockGetter level, BlockPos pos, @Nullable Direction side) {
        return side != null && side.getAxis() == state.getValue(FACING).getAxis();
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    /** How much sand is still at the top. */
    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof HourglassBlockEntity glass ? glass.signal() : 0;
    }

    @Override
    public Component describe(ServerLevel level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof HourglassBlockEntity glass ? glass.describe() : null;
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
