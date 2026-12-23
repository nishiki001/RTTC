package io.github.nishiki001.rttc.content.logic;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DiodeBlock;
import net.minecraft.world.level.block.RedStoneWireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.ticks.TickPriority;
import org.jetbrains.annotations.Nullable;

/**
 * All the redstone gates in one block, a {@link LogicMode} each. Like vanilla's repeater it always changes a little later, so that loops can't run
 * away with the server. As with the repeater, FACING is the side behind it, and the signal comes out opposite.
 */
public class LogicPlateBlock extends DiodeBlock {
    public static final MapCodec<LogicPlateBlock> CODEC = simpleCodec(LogicPlateBlock::new);
    public static final EnumProperty<LogicMode> MODE = EnumProperty.create("mode", LogicMode.class);
    /** Whether there was a signal behind it. */
    public static final BooleanProperty INPUT = BooleanProperty.create("input");
    public static final IntegerProperty TIME = IntegerProperty.create("time", 0, 3);
    /** In ticks: how long a pulse is, and how long a clock takes from one to the next. */
    static final int[] PULSES = {2, 10, 20, 100}, PERIODS = {10, 20, 100, 600};
    private static final int DELAY = 2;

    public LogicPlateBlock(Properties properties) {
        super(properties);
        registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(POWERED, false).setValue(MODE, LogicMode.AND).setValue(INPUT, false).setValue(TIME, 1));
    }

    @Override
    protected MapCodec<LogicPlateBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, POWERED, MODE, INPUT, TIME);
    }

    @Override
    protected int getDelay(BlockState state) {
        return DELAY;
    }

    /** From that side, as a repeater sees it. */
    private static boolean signal(Level level, BlockPos pos, Direction side) {
        BlockPos next = pos.relative(side);
        if (level.getSignal(next, side) > 0) {
            return true;
        }
        BlockState state = level.getBlockState(next);
        return state.is(Blocks.REDSTONE_WIRE) && state.getValue(RedStoneWireBlock.POWER) > 0;
    }

    /** How it should be now. A pulse and a clock are switched on and off by the time instead. */
    private static BlockState next(BlockState state, Level level, BlockPos pos) {
        LogicMode mode = state.getValue(MODE);
        Direction behind = state.getValue(FACING);
        boolean back = signal(level, pos, behind), before = state.getValue(INPUT);
        // seen from behind, looking to the front
        boolean on = mode.next(state.getValue(POWERED), signal(level, pos, behind.getClockWise()), signal(level, pos, behind.getCounterClockWise()), back, before);
        return state.setValue(POWERED, on).setValue(INPUT, mode.remembers() && back);
    }

    @Override
    protected void checkTickOnNeighbor(Level level, BlockPos pos, BlockState state) {
        BlockState next = next(state, level, pos);
        if (next == state) {
            return;
        }
        if (state.getValue(MODE) == LogicMode.CLOCK) { // its next tick may be far away, but it has to stop or start now
            level.setBlock(pos, next, Block.UPDATE_CLIENTS);
            schedule(level, pos, DELAY);
        } else if (!level.getBlockTicks().hasScheduledTick(pos, this)) {
            schedule(level, pos, DELAY);
        }
    }

    /** Instead of the tick that it waits for, if any. Before other blocks, or the pulse of an observer would be over when it looks. */
    private void schedule(Level level, BlockPos pos, int delay) {
        if (level instanceof ServerLevel server) {
            server.getBlockTicks().clearArea(new BoundingBox(pos));
            server.scheduleTick(pos, this, delay, TickPriority.EXTREMELY_HIGH);
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock()) && level instanceof ServerLevel server) {
            server.getBlockTicks().clearArea(new BoundingBox(pos)); // a clock's could be left for the next plate here
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        BlockState next = next(state, level, pos);
        boolean on = state.getValue(POWERED), signal = next.getValue(INPUT);
        int time = state.getValue(TIME), again = 0;
        switch (state.getValue(MODE)) {
            case PULSE -> {
                boolean starts = !on && signal && !state.getValue(INPUT);
                next = next.setValue(POWERED, starts);
                again = starts ? PULSES[time] : 0;
            }
            case CLOCK -> { // a signal behind it stops it
                next = next.setValue(POWERED, !on && !signal);
                again = signal ? 0 : on ? PERIODS[time] - PERIODS[time] / 5 : PERIODS[time] / 5;
            }
            default -> {}
        }
        if (next != state) {
            level.setBlock(pos, next, Block.UPDATE_CLIENTS); // onPlace tells what is in front
        }
        if (again > 0) {
            schedule(level, pos, again);
        } else {
            checkTickOnNeighbor(level, pos, next); // something may have changed again meanwhile
        }
    }

    /** Always, because the Builder puts down clocks, which have to start. */
    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        schedule(level, pos, DELAY);
    }

    /** The next mode, or with sneaking the next time. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.mayBuild()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            boolean time = player.isShiftKeyDown();
            if (!time) {
                state = state.cycle(MODE).setValue(POWERED, false).setValue(INPUT, false);
            } else if (state.getValue(MODE).hasTime()) {
                state = state.cycle(TIME);
            }
            level.setBlock(pos, state, Block.UPDATE_CLIENTS);
            schedule(level, pos, DELAY);
            level.playSound(null, pos, SoundEvents.COMPARATOR_CLICK, SoundSource.BLOCKS, 0.3F, 0.55F);
            player.displayClientMessage(describe(state), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static Component describe(BlockState state) {
        LogicMode mode = state.getValue(MODE);
        int ticks = mode == LogicMode.PULSE ? PULSES[state.getValue(TIME)] : PERIODS[state.getValue(TIME)];
        return Component.translatable("message.rttc.logic_plate." + mode.getSerializedName(), Float.toString(ticks / 20F));
    }
}
