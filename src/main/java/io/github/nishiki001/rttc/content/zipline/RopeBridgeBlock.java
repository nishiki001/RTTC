package io.github.nishiki001.rttc.content.zipline;

import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** One plank of a bridge that {@link RopeBridgeItem} has hung up, with a rope to hold on to where there is no other bridge beside it. */
public class RopeBridgeBlock extends Block {
    public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;
    /** Of its upper side: so many times 2 pixels, less one. */
    public static final int STEPS = 8;
    public static final IntegerProperty HEIGHT = IntegerProperty.create("height", 0, STEPS - 1);
    /** To the north or west, and to the south or east. */
    public static final BooleanProperty NEAR = BooleanProperty.create("near"), FAR = BooleanProperty.create("far");
    /** Of the rope, above the plank, in pixels. */
    public static final int ROPE = 14;

    private final Map<BlockState, VoxelShape> shapes = getShapeForEachState(RopeBridgeBlock::shape);

    public RopeBridgeBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(AXIS, Direction.Axis.X).setValue(HEIGHT, 0).setValue(NEAR, true).setValue(FAR, true));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AXIS, HEIGHT, NEAR, FAR);
    }

    private static VoxelShape shape(BlockState state) {
        int top = 2 * (state.getValue(HEIGHT) + 1);
        boolean x = state.getValue(AXIS) == Direction.Axis.X;
        VoxelShape shape = box(0, top - 2, 0, 16, top, 16);
        if (state.getValue(NEAR)) {
            shape = Shapes.or(shape, x ? box(0, top, 0, 16, top + ROPE, 1) : box(0, top, 0, 1, top + ROPE, 16));
        }
        if (state.getValue(FAR)) {
            shape = Shapes.or(shape, x ? box(0, top, 15, 16, top + ROPE, 16) : box(15, top, 0, 16, top + ROPE, 16));
        }
        return shape;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return this.shapes.get(state);
    }

    /** With the ropes that it needs in this place. */
    static BlockState at(BlockState state, LevelReader level, BlockPos pos) {
        boolean x = state.getValue(AXIS) == Direction.Axis.X;
        return state.setValue(NEAR, isOpen(state, level.getBlockState(pos.relative(x ? Direction.NORTH : Direction.WEST))))
                .setValue(FAR, isOpen(state, level.getBlockState(pos.relative(x ? Direction.SOUTH : Direction.EAST))));
    }

    private static boolean isOpen(BlockState state, BlockState beside) {
        return !beside.is(state.getBlock()) || beside.getValue(AXIS) != state.getValue(AXIS);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction side, BlockState neighbour, LevelAccessor level, BlockPos pos, BlockPos next) {
        return side.getAxis().isHorizontal() && side.getAxis() != state.getValue(AXIS) ? at(state, level, pos) : state;
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        boolean turns = rotation == Rotation.CLOCKWISE_90 || rotation == Rotation.COUNTERCLOCKWISE_90, x = state.getValue(AXIS) == Direction.Axis.X;
        // clockwise, north becomes east, but west becomes north
        boolean swaps = rotation == Rotation.CLOCKWISE_180 || rotation == (x ? Rotation.CLOCKWISE_90 : Rotation.COUNTERCLOCKWISE_90);
        BlockState turned = turns ? state.setValue(AXIS, x ? Direction.Axis.Z : Direction.Axis.X) : state;
        return swaps ? turned.setValue(NEAR, state.getValue(FAR)).setValue(FAR, state.getValue(NEAR)) : turned;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return type == PathComputationType.LAND && state.getValue(HEIGHT) < STEPS / 2;
    }
}
