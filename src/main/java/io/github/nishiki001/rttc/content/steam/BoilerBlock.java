package io.github.nishiki001.rttc.content.steam;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.content.gear.RockDrillItem;
import io.github.nishiki001.rttc.kinetic.MachineFilling;
import io.github.nishiki001.rttc.multiblock.FireboxBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/** Burns coal to boil water. What uses the steam stands right next to it, or is connected to its top with fluid pipes. */
public class BoilerBlock extends FireboxBlock {
    public static final MapCodec<BoilerBlock> CODEC = simpleCodec(BoilerBlock::new);

    public BoilerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BoilerBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : (l, pos, s, be) -> ((BoilerBlockEntity) be).serverTick();
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand,
            BlockHitResult hit) {
        if (stack.getItem() instanceof RockDrillItem && level.getBlockEntity(pos) instanceof BoilerBlockEntity boiler) {
            if (!level.isClientSide) {
                RockDrillItem.fill(stack, boiler, player);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return level.getBlockEntity(pos) instanceof BoilerBlockEntity boiler ? MachineFilling.use(stack, level, player, hand, boiler.tank, boiler.fuel)
                : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    /** Tells how it is doing. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof BoilerBlockEntity boiler) {
            player.displayClientMessage(boiler.status(), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof BoilerBlockEntity boiler) {
            popResource(level, pos, boiler.fuel.getStackInSlot(0));
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    /** Where clouds of steam appear. */
    protected BlockPos vent(BlockState state, BlockPos pos) {
        return pos.above();
    }

    @Override
    protected void animateTop(BlockState state, Level level, BlockPos pos, RandomSource random) {
        BlockPos vent = vent(state, pos);
        level.addParticle(ParticleTypes.CLOUD, vent.getX() + 0.5, vent.getY() + 0.05, vent.getZ() + 0.5, 0, 0.06, 0);
    }
}
