package io.github.nishiki001.rttc.content.leather;

import io.github.nishiki001.rttc.kinetic.KineticBlock;
import io.github.nishiki001.rttc.kinetic.KineticPart;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.fluids.FluidUtil;
import org.jetbrains.annotations.Nullable;

/** A wooden tub with a propeller at the bottom. Open, things go in and out; with its lid on, it works for as long as it turns. */
public class AgitatedVatBlock extends KineticBlock implements EntityBlock {
    public static final BooleanProperty SEALED = BooleanProperty.create("sealed");
    private static final VoxelShape OPEN = Shapes.join(Shapes.block(), box(2, 2, 2, 14, 16, 14), BooleanOp.ONLY_FIRST);

    public AgitatedVatBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(SEALED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(SEALED);
    }

    @Override
    public boolean connects(BlockState state, Direction side) {
        return side != Direction.UP;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(SEALED) ? Shapes.block() : OPEN;
    }

    /** So that it can be clicked anywhere, also through the opening. */
    @Override
    protected VoxelShape getInteractionShape(BlockState state, BlockGetter level, BlockPos pos) {
        return Shapes.block();
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new AgitatedVatBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (type != ModBlockEntities.AGITATED_VAT.get()) {
            return null;
        }
        return level.isClientSide ? (l, pos, s, be) -> ((AgitatedVatBlockEntity) be).clientTick()
                : state.getValue(SEALED) ? (l, pos, s, be) -> ((AgitatedVatBlockEntity) be).serverTick() : null;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof AgitatedVatBlockEntity vat)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (FluidUtil.getFluidHandler(stack.copyWithCount(1)).isPresent()) {
            if (!level.isClientSide) {
                FluidUtil.interactWithFluidHandler(player, hand, vat.tank);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide); // even when full, or the water would be poured over it
        }
        ItemStack rest = vat.insert(stack, true);
        if (rest.getCount() == stack.getCount()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide) {
            rest = vat.insert(stack, false);
            if (!player.hasInfiniteMaterials()) {
                player.setItemInHand(hand, rest);
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    /** Sneaking puts the lid on or takes it off; otherwise takes out what is done, or tells how it is going. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player.getMainHandItem().isEmpty() && level.getBlockEntity(pos) instanceof AgitatedVatBlockEntity vat) {
            if (player.isSecondaryUseActive() && (state.getValue(SEALED) || vat.canSeal())) {
                if (!level.isClientSide) {
                    vat.setSealed(!state.getValue(SEALED));
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
            if (vat.hasResult()) {
                if (!level.isClientSide) {
                    player.getInventory().placeItemBackInInventory(vat.takeResult());
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
        }
        return super.useWithoutItem(state, level, pos, player, hit);
    }

    /** Things can be thrown in. */
    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!level.isClientSide && !state.getValue(SEALED) && entity instanceof ItemEntity item && item.isAlive()
                && level.getBlockEntity(pos) instanceof AgitatedVatBlockEntity vat) {
            ItemStack rest = vat.insert(item.getItem(), false);
            if (rest.isEmpty()) {
                item.discard();
            } else if (rest.getCount() != item.getItem().getCount()) {
                item.setItem(rest);
            }
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof AgitatedVatBlockEntity vat) {
            vat.dropContents(level, pos);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    /** It gurgles and splashes under the lid. */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(SEALED) && state.getValue(KineticPart.TURNING)) {
            level.addParticle(ParticleTypes.SPLASH, pos.getX() + random.nextDouble(), pos.getY() + 1.05, pos.getZ() + random.nextDouble(), 0, 0.02, 0);
            if (random.nextInt(6) == 0) {
                level.playLocalSound(pos, SoundEvents.PLAYER_SWIM, SoundSource.BLOCKS, 0.15F, 0.6F + random.nextFloat() * 0.2F, false);
            }
        }
    }
}
