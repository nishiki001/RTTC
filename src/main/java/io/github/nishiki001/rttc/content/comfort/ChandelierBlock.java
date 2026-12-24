package io.github.nishiki001.rttc.content.comfort;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Three blocks wide, but only its middle is a block, which hangs under something. The colour is that of its candles. */
public class ChandelierBlock extends TableLampBlock {
    /** Of its candles from the middle, in pixels: to the side, up from the floor of the block, and to the front. */
    public static final int[][] CANDLES = {{-6, 3, -17}, {6, 3, -17}, {-6, 3, 17}, {6, 3, 17}, {-17, 3, -6}, {-17, 3, 6}, {17, 3, -6}, {17, 3, 6}, {-12, 3, -12}, {12, 3, -12}, {-12, 3, 12}, {12, 3, 12},
            {-5, 11, -5}, {5, 11, -5}, {-5, 11, 5}, {5, 11, 5}};
    private static final int WICK = 6;
    private static final VoxelShape SHAPE = Shapes.or(box(0, 0, 0, 16, 2, 16), box(2, 8, 2, 14, 15, 14), box(7, 2, 7, 9, 16, 9));

    public ChandelierBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<TableLampBlock> codec() {
        return simpleCodec(ChandelierBlock::new);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(LIT)) {
            int[] candle = CANDLES[random.nextInt(CANDLES.length)];
            level.addParticle(random.nextInt(4) == 0 ? ParticleTypes.SMOKE : ParticleTypes.SMALL_FLAME, pos.getX() + 0.5 + candle[0] / 16.0, pos.getY() + (candle[1] + WICK) / 16.0, pos.getZ() + 0.5 + candle[2] / 16.0, 0, 0, 0);
        }
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        return state.canSurvive(context.getLevel(), context.getClickedPos()) ? state : null;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return Block.canSupportCenter(level, pos.above(), Direction.DOWN);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction side, BlockState neighbour, LevelAccessor level, BlockPos pos, BlockPos next) {
        return side == Direction.UP && !state.canSurvive(level, pos) ? Blocks.AIR.defaultBlockState() : state;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}
