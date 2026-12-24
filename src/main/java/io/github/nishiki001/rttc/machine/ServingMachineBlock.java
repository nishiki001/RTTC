package io.github.nishiki001.rttc.machine;

import io.github.nishiki001.rttc.kinetic.MachineFilling;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.fluids.capability.templates.EmptyFluidHandler;

/** Fills cups or bags, see {@link ServingMachineBlockEntity}. */
public abstract class ServingMachineBlock extends TurnableBlock implements EntityBlock {
    private static final VoxelShape SHAPE = box(1, 0, 1, 15, 16, 15);

    protected ServingMachineBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof ServingMachineBlockEntity machine)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!machine.cups.isItemValid(0, stack)) {
            return MachineFilling.use(stack, level, player, hand, EmptyFluidHandler.INSTANCE, machine.beans);
        }
        if (level instanceof ServerLevel server) {
            ItemStack drink = machine.brew();
            if (!drink.isEmpty()) {
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, drink));
                level.playSound(null, pos, machine.sound(), SoundSource.BLOCKS, 1, 1.2F);
                server.sendParticles(ParticleTypes.CLOUD, pos.getX() + 0.5, pos.getY() + 1.05, pos.getZ() + 0.5, 6, 0.1, 0, 0.1, 0.02);
            } else {
                player.displayClientMessage(machine.describe(), true);
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return Described.use(level, pos, player);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getBlockEntity(pos) instanceof ServingMachineBlockEntity machine) {
            machine.work(level);
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof ServingMachineBlockEntity machine) {
            machine.drop();
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
