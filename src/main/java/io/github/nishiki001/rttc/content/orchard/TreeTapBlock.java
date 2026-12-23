package io.github.nishiki001.rttc.content.orchard;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.machine.HangingBlock;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

/** On the trunk of a living maple syrup drips into it. A bottle takes it out when it is full. */
public class TreeTapBlock extends HangingBlock {
    public static final int FULL = 3;
    public static final IntegerProperty SYRUP = IntegerProperty.create("syrup", 0, FULL);
    /** One in so many random ticks brings some: about ten minutes until it is full, like fruit. */
    private static final int DRIPS = 3;
    private static final int TALLEST = 12;

    public TreeTapBlock(Properties properties) {
        super(properties, 4, 8);
        registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(SYRUP, 0));
    }

    @Override
    protected MapCodec<TreeTapBlock> codec() {
        return simpleCodec(TreeTapBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, SYRUP);
    }

    /** Only on the side of something. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return context.getClickedFace().getAxis().isVertical() ? null : super.getStateForPlacement(context);
    }

    /** Whether it hangs on a maple that has grown there: up along the trunk there are leaves that nobody has put there. */
    static boolean hasSap(BlockGetter level, BlockPos pos, BlockState state) {
        BlockPos trunk = behind(state, pos);
        for (int i = 0; i < TALLEST && level.getBlockState(trunk).is(ModBlocks.TIMBER.get(Timber.MAPLE).log()); i++) {
            trunk = trunk.above();
            BlockState above = level.getBlockState(trunk);
            if (above.is(ModBlocks.MAPLE_LEAVES)) {
                return !above.getValue(LeavesBlock.PERSISTENT);
            }
        }
        return false;
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return state.getValue(SYRUP) < FULL;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (random.nextInt(DRIPS) == 0) {
            drip(state, level, pos);
        }
    }

    static void drip(BlockState state, ServerLevel level, BlockPos pos) {
        if (state.getValue(SYRUP) < FULL && hasSap(level, pos, state)) {
            level.setBlock(pos, state.cycle(SYRUP), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(Items.GLASS_BOTTLE) || state.getValue(SYRUP) < FULL) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide) {
            level.setBlock(pos, state.setValue(SYRUP, 0), Block.UPDATE_CLIENTS);
            level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1, 1);
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, ModItems.MAPLE_SYRUP.toStack()));
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) {
            player.displayClientMessage(Component.translatable("message.rttc.tree_tap." + (state.getValue(SYRUP) == FULL ? "full" : hasSap(level, pos, state) ? "drips" : "dry")), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(4) == 0 && state.getValue(SYRUP) < FULL && hasSap(level, pos, state)) {
            Direction out = state.getValue(FACING);
            level.addParticle(ParticleTypes.FALLING_HONEY, pos.getX() + 0.5 - 0.2 * out.getStepX(), pos.getY() + 0.7, pos.getZ() + 0.5 - 0.2 * out.getStepZ(), 0, 0, 0);
        }
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return state.getValue(SYRUP) * 5;
    }
}
