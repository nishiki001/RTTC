package io.github.nishiki001.rttc.content.road;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.machine.TurnableBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Under another one it is just a post, and the uppermost has the lamp. That shines while it is dark outside, and always where there is no day. */
public class StreetLampBlock extends TurnableBlock {
    public static final BooleanProperty LIT = BlockStateProperties.LIT, POST = BooleanProperty.create("post");
    public static final int LIGHT = 15;
    /** Ticks from one look at the sky to the next, and up to so many more, so that not all lamps look at once. */
    static final int INTERVAL = 80, SPREAD = 60;
    private static final VoxelShape TUBE = box(6, 0, 6, 10, 16, 10), ALONG_Z = Shapes.or(TUBE, box(5, 11, 0, 11, 16, 16)), ALONG_X = Shapes.or(TUBE, box(0, 11, 5, 16, 16, 11));

    public StreetLampBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(LIT, false).setValue(POST, false));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(StreetLampBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, LIT, POST);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(POST) ? TUBE : state.getValue(FACING).getAxis() == Direction.Axis.X ? ALONG_X : ALONG_Z;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return super.getStateForPlacement(context).setValue(POST, context.getLevel().getBlockState(context.getClickedPos().above()).is(this));
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction side, BlockState neighbour, LevelAccessor level, BlockPos pos, BlockPos neighbourPos) {
        if (side != Direction.UP || state.getValue(POST) == neighbour.is(this)) {
            return state;
        }
        level.scheduleTick(pos, this, 1);
        return state.cycle(POST).setValue(LIT, false);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState before, boolean moved) {
        if (!before.is(this)) {
            level.scheduleTick(pos, this, 1);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(POST)) {
            return;
        }
        if (state.getValue(LIT) == level.isDay()) {
            level.setBlock(pos, state.cycle(LIT), Block.UPDATE_CLIENTS);
        }
        level.scheduleTick(pos, this, INTERVAL + random.nextInt(SPREAD));
    }
}
