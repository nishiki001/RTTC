package io.github.nishiki001.rttc.content.field;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Solid light in front of a {@link LightEmitterBlock}. Each piece lays the next one a tick later and is gone as soon as the one behind it is, like a plant without
 * ground. So a beam at rest does nothing, and nobody has to remember it.
 */
public class LightBlock extends DirectionalBlock {
    public static final int LONGEST = 32;
    /** Counted from the emitter. */
    public static final IntegerProperty DISTANCE = IntegerProperty.create("distance", 1, LONGEST);
    /** When it stands at the edge of what is loaded. */
    private static final int LATER = 100;

    private final int reach;
    private final VoxelShape shape;

    public LightBlock(int reach, VoxelShape shape, Properties properties) {
        super(properties);
        this.reach = reach;
        this.shape = shape;
        registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(DISTANCE, 1));
    }

    @Override
    protected MapCodec<LightBlock> codec() {
        return simpleCodec(properties -> new LightBlock(this.reach, this.shape, properties));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, DISTANCE);
    }

    /** Lays one piece, if there is air. */
    static void lay(ServerLevel level, BlockPos pos, LightBlock light, Direction facing, int distance) {
        if (distance > light.reach || !level.isInWorldBounds(pos)) {
            return;
        }
        if (!level.isLoaded(pos)) {
            BlockPos last = pos.relative(facing.getOpposite());
            level.scheduleTick(last, level.getBlockState(last).getBlock(), LATER);
        } else if (level.isEmptyBlock(pos)) {
            level.setBlockAndUpdate(pos, light.defaultBlockState().setValue(FACING, facing).setValue(DISTANCE, distance));
        }
    }

    private boolean isHeld(BlockState state, BlockState behind) {
        int distance = state.getValue(DISTANCE);
        if (behind.is(this)) {
            return behind.getValue(FACING) == state.getValue(FACING) && behind.getValue(DISTANCE) == distance - 1;
        }
        return distance == 1 && behind.getBlock() instanceof LightEmitterBlock emitter && emitter.lights(behind, this) && behind.getValue(FACING) == state.getValue(FACING);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        level.scheduleTick(pos, this, 1);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbour, LevelAccessor level, BlockPos pos, BlockPos neighbourPos) {
        if (direction == state.getValue(FACING).getOpposite() && !isHeld(state, neighbour)) {
            return Blocks.AIR.defaultBlockState();
        }
        if (direction == state.getValue(FACING) && neighbour.isAir()) {
            level.scheduleTick(pos, this, 1);
        }
        return state;
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        Direction facing = state.getValue(FACING);
        if (!isHeld(state, level.getBlockState(pos.relative(facing.getOpposite())))) {
            level.removeBlock(pos, false);
        } else {
            lay(level, pos.relative(facing), this, facing, state.getValue(DISTANCE) + 1);
        }
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return this.shape;
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }

    @Override
    protected float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
        return 1;
    }

    @Override
    protected boolean skipRendering(BlockState state, BlockState neighbour, Direction side) {
        return neighbour.is(this);
    }
}
