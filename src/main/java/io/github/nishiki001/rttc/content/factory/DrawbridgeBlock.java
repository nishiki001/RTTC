package io.github.nishiki001.rttc.content.factory;

import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/** The deck of a bridge that folds up. Two that meet in the middle go up together. Only its axle stays; what swings is drawn. */
public class DrawbridgeBlock extends GateBlock implements EntityBlock {
    /** From the bank to the tip. */
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    /** While it swings nobody can stand on it. */
    public static final BooleanProperty MOVING = BooleanProperty.create("moving");
    public static final int LONGEST = 16;
    static final int TIME = 40;
    private static final VoxelShape DECK = Block.box(0, 12, 0, 16, 16, 16);
    private static final Map<Direction, VoxelShape> AXLES = new EnumMap<>(Map.of(Direction.NORTH, Block.box(0, 9, 12, 16, 13, 16), Direction.SOUTH, Block.box(0, 9, 0, 16, 13, 4),
            Direction.WEST, Block.box(12, 9, 0, 16, 13, 16), Direction.EAST, Block.box(0, 9, 0, 4, 13, 16)));

    public DrawbridgeBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(MOVING, false));
    }

    @Override
    protected Direction.Axis across(BlockState state) {
        return Direction.Axis.Y;
    }

    @Override
    protected boolean goesWith(BlockState state, BlockState next) {
        return next.getValue(FACING).getAxis() == state.getValue(FACING).getAxis();
    }

    @Override
    protected Direction rollSide(BlockState state) {
        return state.getValue(FACING).getOpposite();
    }

    /** Away from the bank, or as the bridge that it is put against. */
    @Override
    protected BlockState facing(BlockPlaceContext context) {
        Direction face = context.getClickedFace();
        BlockState against = context.getLevel().getBlockState(context.getClickedPos().relative(face.getOpposite()));
        return defaultBlockState().setValue(FACING, against.is(this) ? against.getValue(FACING) : face.getAxis().isHorizontal() ? face : context.getHorizontalDirection());
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        Direction facing = state.getValue(FACING);
        int length = 1 + row(context.getLevel(), context.getClickedPos(), facing, facing) + row(context.getLevel(), context.getClickedPos(), facing, facing.getOpposite());
        if (length <= LONGEST) {
            return state;
        }
        if (context.getPlayer() != null && context.getLevel().isClientSide) {
            context.getPlayer().displayClientMessage(Component.translatable("message.rttc.drawbridge.long", LONGEST), true);
        }
        return null;
    }

    /** How many of the same leaf follow each other from here. */
    public int row(BlockGetter level, BlockPos pos, Direction facing, Direction way) {
        BlockPos.MutableBlockPos next = pos.mutable();
        int count = 0;
        while (count < LONGEST) {
            BlockState state = level.getBlockState(next.move(way));
            if (!state.is(this) || state.getValue(FACING) != facing) {
                break;
            }
            count++;
        }
        return count;
    }

    @Override
    protected BlockState moved(BlockState state, boolean open) {
        return super.moved(state, open).setValue(MOVING, true);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
        super.onPlace(state, level, pos, old, moved);
        if (state.getValue(MOVING)) {
            level.scheduleTick(pos, this, TIME);
        }
    }

    /** It has arrived. Who stands where the deck is now comes to stand on it. */
    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(MOVING)) {
            BlockState still = state.setValue(MOVING, false);
            level.setBlock(pos, still.getValue(OPEN) ? still : pushEntitiesUp(state, still, level, pos), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected void playSound(Level level, BlockPos pos, boolean open) {
        level.playSound(null, pos, SoundEvents.CHAIN_PLACE, SoundSource.BLOCKS, 1, 0.5F);
        level.playSound(null, pos, open ? SoundEvents.WOODEN_TRAPDOOR_OPEN : SoundEvents.WOODEN_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 1, 0.5F);
    }

    /** Whether the renderer draws the deck. */
    public static boolean isUp(BlockState state) {
        return state.getValue(OPEN) || state.getValue(MOVING);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return !isUp(state) ? DECK : state.getValue(TOP) ? AXLES.get(state.getValue(FACING)) : Shapes.empty();
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(TOP) ? new DrawbridgeBlockEntity(pos, state) : null;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING, MOVING);
    }
}
