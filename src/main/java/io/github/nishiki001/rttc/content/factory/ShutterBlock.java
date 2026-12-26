package io.github.nishiki001.rttc.content.factory;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A gate of any size: all shutters that touch each other in one plane open together, and then only the roll at the top is left. */
public class ShutterBlock extends GateBlock {
    /** Across the gate, the way one walks through it. */
    public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;
    private static final VoxelShape PLATE_X = Block.box(7, 0, 0, 9, 16, 16), PLATE_Z = Block.box(0, 0, 7, 16, 16, 9);
    private static final VoxelShape ROLL_X = Block.box(4, 8, 0, 12, 16, 16), ROLL_Z = Block.box(0, 8, 4, 16, 16, 12);
    private static final VoxelShape BOTH_X = Shapes.or(PLATE_X, ROLL_X), BOTH_Z = Shapes.or(PLATE_Z, ROLL_Z);

    public ShutterBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(AXIS, Direction.Axis.Z));
    }

    @Override
    protected Direction.Axis across(BlockState state) {
        return state.getValue(AXIS);
    }

    @Override
    protected boolean goesWith(BlockState state, BlockState next) {
        return next.getValue(AXIS) == state.getValue(AXIS);
    }

    @Override
    protected BlockState facing(BlockPlaceContext context) {
        BlockState beside = context.getLevel().getBlockState(context.getClickedPos().relative(context.getClickedFace().getOpposite()));
        boolean goesOn = beside.is(this) && beside.getValue(AXIS) != context.getClickedFace().getAxis(); // a wall of them goes on as it is, from wherever one looks
        return defaultBlockState().setValue(AXIS, goesOn ? beside.getValue(AXIS) : context.getHorizontalDirection().getAxis());
    }

    @Override
    protected void playSound(Level level, BlockPos pos, boolean open) {
        level.playSound(null, pos, open ? SoundEvents.IRON_DOOR_OPEN : SoundEvents.IRON_DOOR_CLOSE, SoundSource.BLOCKS, 1, 0.6F);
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
    protected BlockState rotate(BlockState state, Rotation rotation) {
        boolean turn = rotation == Rotation.CLOCKWISE_90 || rotation == Rotation.COUNTERCLOCKWISE_90;
        return turn ? state.setValue(AXIS, state.getValue(AXIS) == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X) : state;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(AXIS);
    }
}
