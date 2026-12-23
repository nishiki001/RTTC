package io.github.nishiki001.rttc.content.food;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Four slices, eaten off the table as a cake is. */
public class PizzaBlock extends Block {
    public static final int WHOLE = 4;
    public static final IntegerProperty SLICES = IntegerProperty.create("slices", 1, WHOLE);
    /** Clockwise from the north-west; the last ones are eaten first. */
    private static final VoxelShape[] SLICE = {box(1, 0, 1, 8, 2, 8), box(8, 0, 1, 15, 2, 8), box(8, 0, 8, 15, 2, 15), box(1, 0, 8, 8, 2, 15)};
    private static final VoxelShape[] SHAPES = new VoxelShape[WHOLE + 1];
    static {
        SHAPES[0] = Shapes.empty();
        for (int i = 0; i < WHOLE; i++) {
            SHAPES[i + 1] = Shapes.or(SHAPES[i], SLICE[i]);
        }
    }
    private static final int FOOD = 5;
    private static final float SATURATION = 0.8F;

    public PizzaBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(SLICES, WHOLE));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return simpleCodec(PizzaBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SLICES);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[state.getValue(SLICES)];
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.canEat(false)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            player.getFoodData().eat(FOOD, SATURATION);
            level.playSound(null, pos, SoundEvents.GENERIC_EAT, SoundSource.PLAYERS, 0.6F, 1);
            level.gameEvent(player, GameEvent.EAT, pos);
            int left = state.getValue(SLICES) - 1;
            if (left > 0) {
                level.setBlockAndUpdate(pos, state.setValue(SLICES, left));
            } else {
                level.removeBlock(pos, false);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction side, BlockState neighbour, LevelAccessor level, BlockPos pos, BlockPos from) {
        return side == Direction.DOWN && !canSurvive(state, level, pos) ? Blocks.AIR.defaultBlockState() : super.updateShape(state, side, neighbour, level, pos, from);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return level.getBlockState(pos.below()).isSolid();
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return state.getValue(SLICES);
    }
}
