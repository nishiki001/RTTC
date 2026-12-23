package io.github.nishiki001.rttc.content.gauge;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.machine.HangingBlock;
import io.github.nishiki001.rttc.network.BlockNetworks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

/** A dial on the side of any block. Its redstone signal is what it shows, or with a mark on the dial, all or nothing. */
public class GaugeBlock extends HangingBlock {
    public static final MapCodec<GaugeBlock> CODEC = simpleCodec(GaugeBlock::new);
    /** Where the needle stands. */
    public static final IntegerProperty LEVEL = BlockStateProperties.POWER;
    /** In quarters; 0 is no mark. */
    public static final IntegerProperty MARK = IntegerProperty.create("mark", 0, 4);
    private static final int INTERVAL = 10;

    public GaugeBlock(Properties properties) {
        super(properties, 2, 2);
        registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(LEVEL, 0).setValue(MARK, 0));
    }

    @Override
    protected MapCodec<GaugeBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, LEVEL, MARK);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
        if (!old.is(this)) {
            level.scheduleTick(pos, this, 1);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.scheduleTick(pos, this, INTERVAL);
        BlockPos behind = behind(state, pos);
        if (BlockNetworks.loadedChunk(level, behind) == null) {
            return;
        }
        Reading reading = Reading.of(level, behind, state.getValue(FACING));
        int value = reading == null ? 0 : Reading.level(reading.part());
        if (value != state.getValue(LEVEL) && level.getBlockState(pos) == state) { // reading a shaft can break it, and the gauge with it
            level.setBlock(pos, state.setValue(LEVEL, value), signal(state) == signal(state.setValue(LEVEL, value)) ? Block.UPDATE_CLIENTS : Block.UPDATE_ALL);
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level instanceof ServerLevel server)) {
            return InteractionResult.SUCCESS;
        }
        if (player.isShiftKeyDown()) {
            BlockState marked = state.cycle(MARK);
            int mark = marked.getValue(MARK);
            level.setBlock(pos, marked, Block.UPDATE_ALL);
            level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.3F, 0.8F + 0.1F * mark);
            player.displayClientMessage(mark == 0 ? Component.translatable("message.rttc.gauge.no_mark") : Component.translatable("message.rttc.gauge.mark", mark * 25), true);
        } else {
            Reading reading = Reading.of(server, behind(state, pos), state.getValue(FACING));
            player.displayClientMessage(reading == null ? Component.translatable("message.rttc.gauge.nothing") : reading.text(), true);
        }
        return InteractionResult.CONSUME;
    }

    private static int signal(BlockState state) {
        int value = state.getValue(LEVEL), mark = state.getValue(MARK);
        return mark == 0 ? value : value >= Reading.level(mark / 4.0) ? Reading.FULL : 0;
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    /** Not for what it hangs on, or it would switch off many a machine. */
    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
        return side == state.getValue(FACING) ? 0 : signal(state);
    }
}
