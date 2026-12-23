package io.github.nishiki001.rttc.content.steam;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.kinetic.MachineFilling;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Shoots whoever stands on it, or else what is in it, with steam. Redstone or an empty hand fires it. */
public class SteamCannonBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final MapCodec<SteamCannonBlock> CODEC = simpleCodec(SteamCannonBlock::new);
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    /** How steep it is, in steps of 22.5 degrees; 4 is straight up. */
    public static final IntegerProperty AIM = IntegerProperty.create("aim", 1, 4);
    public static final double STEP = 22.5;

    public SteamCannonBlock(Properties properties) {
        super(properties);
        registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(POWERED, false).setValue(AIM, 2));
    }

    @Override
    protected MapCodec<SteamCannonBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, POWERED, AIM);
    }

    /** It shoots the way one looks. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection()).setValue(POWERED, context.getLevel().hasNeighborSignal(context.getClickedPos()));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SteamCannonBlockEntity(pos, state);
    }

    static Vec3 way(BlockState state) {
        double angle = Math.toRadians(STEP * state.getValue(AIM));
        return Vec3.atLowerCornerOf(state.getValue(FACING).getNormal()).scale(Math.cos(angle)).add(0, Math.sin(angle), 0);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos from, boolean moved) {
        boolean powered = level.hasNeighborSignal(pos);
        if (level instanceof ServerLevel server && powered != state.getValue(POWERED)) {
            level.setBlock(pos, state.setValue(POWERED, powered), Block.UPDATE_CLIENTS);
            if (powered && level.getBlockEntity(pos) instanceof SteamCannonBlockEntity cannon) {
                cannon.fire(server, null);
            }
        }
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        return stack.isEmpty() || player.isSecondaryUseActive() || !(level.getBlockEntity(pos) instanceof SteamCannonBlockEntity cannon)
                ? ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION : MachineFilling.use(stack, level, player, hand, cannon.inlet, cannon.items);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty()) {
            return InteractionResult.PASS;
        }
        if (!(level instanceof ServerLevel server) || !(level.getBlockEntity(pos) instanceof SteamCannonBlockEntity cannon)) {
            return InteractionResult.SUCCESS;
        }
        if (player.isShiftKeyDown()) {
            BlockState aimed = state.cycle(AIM);
            level.setBlock(pos, aimed, Block.UPDATE_CLIENTS);
            level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.3F, 0.7F + 0.1F * aimed.getValue(AIM));
            player.displayClientMessage(Component.translatable("message.rttc.steam_cannon.aim", Math.round(STEP * aimed.getValue(AIM))), true);
        } else {
            Component problem = cannon.fire(server, player);
            if (problem != null) {
                player.displayClientMessage(problem, true);
            }
        }
        return InteractionResult.CONSUME;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moved) {
        if (!next.is(this) && level.getBlockEntity(pos) instanceof SteamCannonBlockEntity cannon) {
            popResource(level, pos, cannon.items.getStackInSlot(0));
        }
        super.onRemove(state, level, pos, next, moved);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }
}
