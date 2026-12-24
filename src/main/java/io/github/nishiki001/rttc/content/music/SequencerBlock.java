package io.github.nishiki001.rttc.content.music;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.machine.TurnableBlock;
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

/** Plays a {@link Tune} with the instrument of the block below, as a note block would, and gives signals to its left, back and right in time. */
public class SequencerBlock extends TurnableBlock implements EntityBlock {
    /** Whether it plays. */
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    public SequencerBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(LIT, false));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(SequencerBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, LIT);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SequencerBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof SequencerBlockEntity sequencer) {
            player.openMenu(sequencer);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** Also when a builder puts up one that plays. */
    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        if (state.getValue(LIT) && !(oldState.is(this) && oldState.getValue(LIT))) {
            level.scheduleTick(pos, this, 1);
        }
    }

    /** Only while it plays. */
    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getBlockEntity(pos) instanceof SequencerBlockEntity sequencer) {
            sequencer.play(level);
        }
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    /** side is seen from the neighbour. */
    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
        if (!state.getValue(LIT) || side.getAxis().isVertical() || !(level.getBlockEntity(pos) instanceof SequencerBlockEntity sequencer)) {
            return 0;
        }
        Direction out = side.getOpposite(), front = state.getValue(FACING);
        return out != front && sequencer.isLight(out == front.getClockWise() ? 0 : out == front.getOpposite() ? 1 : 2) ? Redstone.SIGNAL_MAX : 0;
    }
}
