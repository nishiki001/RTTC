package io.github.nishiki001.rttc.content.logic;

import io.github.nishiki001.rttc.machine.TurnableBlock;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.redstone.Redstone;
import net.minecraft.world.phys.BlockHitResult;

/** Goes through a {@link Program}: each step gives signals to some of the left, back, right and top, until a time is over or a signal comes from below or from the front. */
public class StepControllerBlock extends TurnableBlock implements EntityBlock {
    /** Whether it runs. */
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    public StepControllerBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(LIT, false));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(StepControllerBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, LIT);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new StepControllerBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof StepControllerBlockEntity controller) {
            player.openMenu(controller);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** Also when a builder puts up one that runs. */
    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        if (state.getValue(LIT) && !(oldState.is(this) && oldState.getValue(LIT))) {
            level.scheduleTick(pos, this, 1);
        }
    }

    /** Only while it runs. */
    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getBlockEntity(pos) instanceof StepControllerBlockEntity controller) {
            controller.run(level);
        }
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    /** side is seen from the neighbour. */
    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
        Direction out = side.getOpposite(), front = state.getValue(FACING);
        if (!state.getValue(LIT) || out == front || out == Direction.DOWN || !(level.getBlockEntity(pos) instanceof StepControllerBlockEntity controller)) {
            return 0;
        }
        return controller.isOn(out == Direction.UP ? 3 : out == front.getClockWise() ? 0 : out == front.getOpposite() ? 1 : 2) ? Redstone.SIGNAL_MAX : 0;
    }
}
