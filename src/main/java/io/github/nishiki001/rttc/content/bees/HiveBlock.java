package io.github.nishiki001.rttc.content.bees;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.machine.TurnableBlock;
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
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/** A home for one swarm: the Skep and the Beehouse. Works in a scheduled tick every ten seconds, and only with bees in it. */
public class HiveBlock extends TurnableBlock implements EntityBlock {
    /** Whether bees fly. */
    public static final BooleanProperty BUSY = BooleanProperty.create("busy");
    static final int STEP = 200;
    private final VoxelShape shape;
    /** How many combs fit, and how many flowers' visits one takes. */
    public final int slots, effort;

    public HiveBlock(int slots, int effort, VoxelShape shape, Properties properties) {
        super(properties);
        this.slots = slots;
        this.effort = effort;
        this.shape = shape;
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(BUSY, false));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(properties -> new HiveBlock(this.slots, this.effort, this.shape, properties));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, BUSY);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return this.shape;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new HiveBlockEntity(pos, state);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getBlockEntity(pos) instanceof HiveBlockEntity hive && hive.breed() != null) {
            hive.work(level, HiveBlockEntity.isDay(level), level.isRaining());
            level.scheduleTick(pos, this, STEP);
        }
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(stack.getItem() instanceof SwarmItem swarm) || !(level.getBlockEntity(pos) instanceof HiveBlockEntity hive)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (level instanceof ServerLevel) {
            if (hive.breed() == null) {
                hive.settle(swarm.breed);
                stack.consume(1, player);
            } else {
                player.displayClientMessage(hive.describe(), true);
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    /** First its combs, then what there is to say. Sneaking takes the bees. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player.getMainHandItem().isEmpty() && level instanceof ServerLevel && level.getBlockEntity(pos) instanceof HiveBlockEntity hive
                && (player.isShiftKeyDown() ? hive.giveSwarm(player) : hive.giveCombs(player))) {
            return InteractionResult.CONSUME;
        }
        return Described.use(level, pos, player);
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
        return level.getBlockEntity(pos) instanceof HiveBlockEntity hive ? ItemHandlerHelper.calcRedstoneFromInventory(hive.combs) : 0;
    }
}
