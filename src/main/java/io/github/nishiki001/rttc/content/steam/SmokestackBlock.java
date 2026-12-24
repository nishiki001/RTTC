package io.github.nishiki001.rttc.content.steam;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** One part of a chimney. The lowest one looks for a fire, the highest one smokes. */
public class SmokestackBlock extends BaseEntityBlock {
    public static final MapCodec<SmokestackBlock> CODEC = simpleCodec(SmokestackBlock::new);
    public static final BooleanProperty FOOT = BooleanProperty.create("foot"), TOP = BooleanProperty.create("top");
    /** Of the foot: whether there is a fire. */
    public static final BooleanProperty SMOKING = BooleanProperty.create("smoking");
    public static final int HIGHEST = 32;
    private static final VoxelShape SHAFT = box(2, 0, 2, 14, 16, 14), PLINTH = box(0, 0, 0, 16, 6, 16), RIM = box(1, 11, 1, 15, 16, 15);

    public SmokestackBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FOOT, true).setValue(TOP, true).setValue(SMOKING, false));
    }

    @Override
    protected MapCodec<SmokestackBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FOOT, TOP, SMOKING);
    }

    private BlockState joined(BlockGetter level, BlockPos pos, BlockState state) {
        boolean foot = !level.getBlockState(pos.below()).is(this);
        return state.setValue(FOOT, foot).setValue(TOP, !level.getBlockState(pos.above()).is(this)).setValue(SMOKING, foot && state.getValue(SMOKING));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return joined(context.getLevel(), context.getClickedPos(), defaultBlockState());
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction side, BlockState neighbour, LevelAccessor level, BlockPos pos, BlockPos neighbourPos) {
        return side.getAxis() == Direction.Axis.Y ? joined(level, pos, state) : state;
    }

    /** The place above the highest part of the one that this belongs to. */
    static BlockPos opening(BlockGetter level, BlockPos pos) {
        BlockPos.MutableBlockPos at = pos.mutable();
        for (int i = 0; i < HIGHEST && level.getBlockState(at).getBlock() instanceof SmokestackBlock; i++) {
            at.move(Direction.UP);
        }
        return at.immutable();
    }

    static BlockPos foot(BlockGetter level, BlockPos pos) {
        BlockPos.MutableBlockPos at = pos.mutable();
        while (level.getBlockState(at.below()).getBlock() instanceof SmokestackBlock) {
            at.move(Direction.DOWN);
        }
        return at.immutable();
    }

    /** Another one goes on top, wherever one clicks. */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(asItem()) || player.isSecondaryUseActive()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        BlockPos top = opening(level, pos);
        if (top.getY() - foot(level, pos).getY() < HIGHEST && level.getBlockState(top).canBeReplaced()) {
            ((BlockItem) stack.getItem()).place(new BlockPlaceContext(player, hand, stack, new BlockHitResult(top.getCenter(), Direction.UP, top, true)));
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(foot(level, pos)) instanceof SmokestackBlockEntity stack) {
            player.displayClientMessage(stack.describe(), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        VoxelShape shape = state.getValue(FOOT) ? Shapes.or(SHAFT, PLINTH) : SHAFT;
        return state.getValue(TOP) ? Shapes.or(shape, RIM) : shape;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SmokestackBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (!state.getValue(FOOT) || level.isClientSide && !state.getValue(SMOKING)) {
            return null;
        }
        return createTickerHelper(type, ModBlockEntities.SMOKESTACK.get(), level.isClientSide ? SmokestackBlockEntity::clientTick : SmokestackBlockEntity::serverTick);
    }
}
