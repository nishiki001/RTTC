package io.github.nishiki001.rttc.content.telescope;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.machine.TurnableBlock;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModItems;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Above a {@link PeriscopeBlock}. The uppermost one has the lenses. */
public class PeriscopeTubeBlock extends TurnableBlock {
    public static final BooleanProperty HEAD = BooleanProperty.create("head");
    /** So many tubes can stand on each other. */
    public static final int MOST = 32;
    /** Of the lenses, above the floor of their block. */
    private static final double LENS = 0.8;
    private static final VoxelShape SHAPE = box(5, 0, 5, 11, 16, 11);

    public PeriscopeTubeBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(HEAD, true));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(PeriscopeTubeBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, HEAD);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return super.getStateForPlacement(context).setValue(HEAD, !context.getLevel().getBlockState(context.getClickedPos().above()).is(this));
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction side, BlockState neighbour, LevelAccessor level, BlockPos pos, BlockPos neighbourPos) {
        return side == Direction.UP ? state.setValue(HEAD, !neighbour.is(this)) : state;
    }

    /** How many tubes stand on this place. */
    private static int tubes(BlockGetter level, BlockPos below) {
        BlockPos.MutableBlockPos at = below.mutable();
        int tubes = 0;
        while (tubes < MOST && level.getBlockState(at.move(Direction.UP)).is(ModBlocks.PERISCOPE_TUBE)) {
            tubes++;
        }
        return tubes;
    }

    /** From where one looks out of the periscope here, or null without a tube. */
    @Nullable
    public static Vec3 eye(BlockGetter level, BlockPos periscope) {
        int tubes = tubes(level, periscope);
        return tubes == 0 ? null : Vec3.atBottomCenterOf(periscope.above(tubes)).add(0, LENS, 0);
    }

    /** With a tube in hand: one more on top, so that a periscope can be built from below. */
    static ItemInteractionResult add(ItemStack stack, Level level, BlockPos pos, Player player, InteractionHand hand) {
        if (!stack.is(ModItems.PERISCOPE_TUBE)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        BlockPos top = pos.above(tubes(level, pos) + 1);
        if (!level.getBlockState(top).canBeReplaced()) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.translatable("message.rttc.periscope.blocked"), true);
            }
            return ItemInteractionResult.CONSUME; // or else vanilla would put the tube beside it
        }
        BlockPlaceContext context = new BlockPlaceContext(level, player, hand, stack, new BlockHitResult(Vec3.atCenterOf(top), Direction.DOWN, top, false));
        return ((BlockItem) stack.getItem()).place(context).consumesAction() ? ItemInteractionResult.sidedSuccess(level.isClientSide) : ItemInteractionResult.CONSUME;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        return add(stack, level, pos, player, hand);
    }
}
