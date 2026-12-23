package io.github.nishiki001.rttc.content.alarm;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.machine.HangingBlock;
import io.github.nishiki001.rttc.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

/** Howls as long as it gets a signal. A click changes the sound. */
public class AlarmBlock extends HangingBlock {
    public static final MapCodec<AlarmBlock> CODEC = simpleCodec(AlarmBlock::new);
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    /** Which of {@link ModSounds#ALARMS}. */
    public static final IntegerProperty SOUND = IntegerProperty.create("sound", 0, ModSounds.ALARMS.size() - 1);
    /** All its sounds are as long as this, so that one follows the other. */
    static final int TICKS = 40;

    public AlarmBlock(Properties properties) {
        super(properties, 4, 7);
        registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(POWERED, false).setValue(SOUND, 0));
    }

    @Override
    protected MapCodec<AlarmBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, POWERED, SOUND);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
        if (!old.is(this)) {
            listen(state, level, pos);
        }
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbour, BlockPos from, boolean moved) {
        listen(state, level, pos);
    }

    private void listen(BlockState state, Level level, BlockPos pos) {
        boolean powered = level.hasNeighborSignal(pos);
        if (powered != state.getValue(POWERED)) {
            level.setBlock(pos, state.setValue(POWERED, powered), Block.UPDATE_CLIENTS);
            if (powered) {
                level.scheduleTick(pos, this, 1); // does nothing if the last sound is still to end
            }
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(POWERED)) {
            howl(state, level, pos);
            level.scheduleTick(pos, this, TICKS);
        }
    }

    private static void howl(BlockState state, ServerLevel level, BlockPos pos) {
        level.playSound(null, pos, ModSounds.ALARMS.get(state.getValue(SOUND)).get(), SoundSource.BLOCKS, 1, 1);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel server) {
            BlockState next = state.cycle(SOUND);
            level.setBlock(pos, next, Block.UPDATE_CLIENTS);
            if (!state.getValue(POWERED)) {
                howl(next, server, pos);
            }
            player.displayClientMessage(Component.translatable("message.rttc.alarm." + next.getValue(SOUND)), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
