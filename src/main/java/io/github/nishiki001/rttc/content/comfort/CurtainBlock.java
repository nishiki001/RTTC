package io.github.nishiki001.rttc.content.comfort;

import io.github.nishiki001.rttc.content.factory.GateBlock;
import io.github.nishiki001.rttc.content.paint.DyedBlock;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Hangs in front of a window. All that hang together open together, and then they are gathered at both ends. */
public class CurtainBlock extends GateBlock {
    /** Into the room, away from the window. */
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    /** Whether an end is there, as seen from the room. */
    public static final BooleanProperty LEFT = BooleanProperty.create("left"), RIGHT = BooleanProperty.create("right");
    private static final Map<Direction, VoxelShape> CLOSED = new EnumMap<>(Map.of(Direction.NORTH, Block.box(0, 0, 13, 16, 16, 16), Direction.SOUTH, Block.box(0, 0, 0, 16, 16, 3),
            Direction.WEST, Block.box(13, 0, 0, 16, 16, 16), Direction.EAST, Block.box(0, 0, 0, 3, 16, 16)));

    public CurtainBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(LEFT, true).setValue(RIGHT, true).setValue(DyedBlock.COLOUR, DyeColor.WHITE));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING, LEFT, RIGHT, DyedBlock.COLOUR);
    }

    @Override
    protected Direction.Axis across(BlockState state) {
        return state.getValue(FACING).getAxis();
    }

    @Override
    protected boolean goesWith(BlockState state, BlockState next) {
        return next.getValue(FACING) == state.getValue(FACING);
    }

    /** At the wall or window that was clicked, or else away from the player. */
    @Override
    protected BlockState facing(BlockPlaceContext context) {
        Direction side = context.getClickedFace();
        return defaultBlockState().setValue(FACING, side.getAxis().isHorizontal() ? side : context.getHorizontalDirection().getOpposite());
    }

    /** One that is put beside or under another one belongs to it. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState clicked = context.getLevel().getBlockState(context.getClickedPos().relative(context.getClickedFace().getOpposite()));
        BlockState state = super.getStateForPlacement(context);
        if (clicked.is(this) && context.getClickedFace().getAxis() != across(clicked)) {
            state = state.setValue(FACING, clicked.getValue(FACING)).setValue(OPEN, clicked.getValue(OPEN))
                    .setValue(TOP, !belongs(clicked, context.getLevel().getBlockState(context.getClickedPos().above()), Direction.UP));
        }
        for (Direction side : Direction.Plane.HORIZONTAL) {
            state = ends(state, side, context.getLevel().getBlockState(context.getClickedPos().relative(side)));
        }
        return state;
    }

    private BlockState ends(BlockState state, Direction side, BlockState next) {
        Direction facing = state.getValue(FACING);
        return side == facing.getClockWise() ? state.setValue(LEFT, !belongs(state, next, side)) : side == facing.getCounterClockWise() ? state.setValue(RIGHT, !belongs(state, next, side)) : state;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction side, BlockState neighbour, LevelAccessor level, BlockPos pos, BlockPos next) {
        return ends(super.updateShape(state, side, neighbour, level, pos, next), side, neighbour);
    }

    @Override
    protected void playSound(Level level, BlockPos pos, boolean open) {
        level.playSound(null, pos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 0.8F, open ? 1.3F : 1);
    }

    /** Also where an open one has nothing to see, or nobody could close or take it any more. */
    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return CLOSED.get(state.getValue(FACING));
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        return stack.is(asItem()) ? ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION : DyedBlock.dye(stack, state, level, pos, player, hit); // so that one can hang more beside it
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return DyedBlock.stackOf(state);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }
}
