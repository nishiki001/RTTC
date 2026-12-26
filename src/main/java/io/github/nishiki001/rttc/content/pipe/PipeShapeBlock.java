package io.github.nishiki001.rttc.content.pipe;

import io.github.nishiki001.rttc.content.cover.PipeCovers;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.capabilities.BlockCapability;

/** A pipe's arms: to other pipes of its kind, and to everything that has the capability it carries things to. */
public abstract class PipeShapeBlock extends PipeBlock {
    /** Of pipes. */
    protected static final int RADIUS = 4;

    @Nullable
    private final BlockCapability<?, Direction> capability;

    /** Whether it lies in a block of glass, to go through a wall. */
    private boolean inGlass;

    public static <B extends PipeShapeBlock> B inGlass(B pipe) {
        ((PipeShapeBlock) pipe).inGlass = true;
        return pipe;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (this.inGlass) {
            return Shapes.block();
        }
        Map<Direction, Block> covers = PipeCovers.at(level, pos);
        VoxelShape bare = super.getShape(state, level, pos, context);
        return covers.isEmpty() ? bare : Shapes.or(bare, PipeCovers.shape(covers));
    }

    /** Not those that are thicker, or not only a pipe. */
    public boolean takesCovers() {
        return !this.inGlass;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!PipeCovers.fitOn(newState)) {
            PipeCovers.drop(level, pos);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    /** For those that carry something else, and say with {@link #reaches} what they connect to. */
    protected PipeShapeBlock(int radius, Properties properties) {
        this(radius, null, properties);
    }

    /** radius is half of how thick it is, in pixels. */
    protected PipeShapeBlock(int radius, @Nullable BlockCapability<?, Direction> capability, Properties properties) {
        super(radius / 16F, properties);
        this.capability = capability;
        BlockState state = this.stateDefinition.any();
        for (Direction side : Direction.values()) {
            state = state.setValue(PROPERTY_BY_DIRECTION.get(side), false);
        }
        registerDefaultState(state);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NORTH, EAST, SOUTH, WEST, UP, DOWN);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return connected(context, defaultBlockState());
    }

    /** The same with arms to everything around it that it connects to. */
    protected final BlockState connected(BlockPlaceContext context, BlockState state) {
        for (Direction side : Direction.values()) {
            BlockPos next = context.getClickedPos().relative(side);
            state = state.setValue(PROPERTY_BY_DIRECTION.get(side), connects(context.getLevel(), state, context.getLevel().getBlockState(next), next, side));
        }
        return state;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction side, BlockState nextState, LevelAccessor accessor, BlockPos pos, BlockPos next) {
        return accessor instanceof Level level ? state.setValue(PROPERTY_BY_DIRECTION.get(side), connects(level, state, nextState, next, side)) : state;
    }

    /** Whether it is a pipe for the same things. */
    protected abstract boolean isPipe(Block block);

    /** Whether it connects to that pipe. */
    protected boolean joins(Block pipe) {
        return true;
    }

    /** Whether anything can be connected at that side. */
    protected boolean hasEnd(BlockState state, Direction side) {
        return true;
    }

    private boolean connects(Level level, BlockState state, BlockState nextState, BlockPos next, Direction side) {
        if (PipeCovers.isClosed(level, next.relative(side.getOpposite()), side) || PipeCovers.isClosed(level, next, side.getOpposite())) {
            return false;
        }
        return hasEnd(state, side) && (isPipe(nextState.getBlock()) ? joins(nextState.getBlock()) && ((PipeShapeBlock) nextState.getBlock()).hasEnd(nextState, side.getOpposite()) : reaches(level, nextState, next, side));
    }

    /** Whether it connects to a block that isn't a pipe. */
    protected boolean reaches(Level level, BlockState nextState, BlockPos next, Direction side) {
        return this.capability != null && level.getCapability(this.capability, next, side.getOpposite()) != null;
    }

    public static boolean isConnected(BlockState state, Direction side) {
        return state.getValue(PROPERTY_BY_DIRECTION.get(side));
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
