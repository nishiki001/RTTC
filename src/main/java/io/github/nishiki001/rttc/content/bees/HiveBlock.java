package io.github.nishiki001.rttc.content.bees;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.kinetic.MachineFilling;
import io.github.nishiki001.rttc.machine.TurnableBlock;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.fluids.capability.templates.EmptyFluidHandler;

/** A home for bees. Works in a scheduled tick every ten seconds, and only with bees in it. */
public class HiveBlock extends TurnableBlock implements EntityBlock {
    /** Whether bees fly. */
    public static final BooleanProperty BUSY = BooleanProperty.create("busy");
    static final int STEP = 200;
    public final HiveTier tier;

    public HiveBlock(HiveTier tier, Properties properties) {
        super(properties);
        this.tier = tier;
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(BUSY, false));
    }

    /** Null in the upper half of a high one that has lost its lower half. */
    @Nullable
    public HiveBlockEntity hive(BlockGetter level, BlockPos pos, BlockState state) {
        return level.getBlockEntity(pos) instanceof HiveBlockEntity hive ? hive : null;
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(properties -> new HiveBlock(this.tier, properties));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, BUSY);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new HiveBlockEntity(pos, state);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getBlockEntity(pos) instanceof HiveBlockEntity hive && hive.hasBees()) {
            hive.work(level, HiveBlockEntity.isDay(level), level.isRaining());
            level.scheduleTick(pos, this, STEP);
        }
    }

    /** A swarm or a frame goes in without the screen. */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        HiveBlockEntity hive = hive(level, pos, state);
        return hive == null ? ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION : MachineFilling.use(stack, level, player, hand, EmptyFluidHandler.INSTANCE, hive.outside);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        HiveBlockEntity hive = hive(level, pos, state);
        if (!level.isClientSide && hive != null) {
            player.openMenu(hive);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moved) {
        if (!next.is(this) && level.getBlockEntity(pos) instanceof HiveBlockEntity hive) {
            hive.dropContents();
        }
        super.onRemove(state, level, pos, next, moved);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(BUSY)) {
            WildNestBlock.swarm(level, pos, random);
        }
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        HiveBlockEntity hive = hive(level, pos, state);
        return hive == null ? 0 : hive.fill();
    }
}
