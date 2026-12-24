package io.github.nishiki001.rttc.content.rail;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.machine.Described;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Gives a redstone signal if the last train over it was one of those it looks for: with a locomotive of its colour, or, without a colour,
 * with something in its carts. The signal stays until another train comes, so it can hold a vanilla junction.
 */
public class RoutingRailBlock extends StraightRailBlock implements Described.ByPlace {
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    /** 0 is none, then as in {@link DyeColor}. */
    public static final IntegerProperty COLOR = IntegerProperty.create("color", 0, 16);

    public RoutingRailBlock(Properties properties) {
        super(NORMAL, properties);
        registerDefaultState(defaultBlockState().setValue(POWERED, false).setValue(COLOR, 0));
    }

    @Override
    protected MapCodec<? extends BaseRailBlock> codec() {
        return simpleCodec(RoutingRailBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(POWERED, COLOR);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        DyeColor dye = DyeColor.getColor(stack);
        int color = dye == null ? 0 : dye.getId() + 1;
        if (dye == null || state.getValue(COLOR) == color) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide) {
            level.setBlock(pos, state.setValue(COLOR, color), Block.UPDATE_CLIENTS);
            stack.consume(1, player);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public Component describe(ServerLevel level, BlockPos pos) {
        int color = level.getBlockState(pos).getValue(COLOR);
        return color == 0 ? Component.translatable("message.rttc.routing_rail.loaded")
                : Component.translatable("message.rttc.routing_rail.color", Component.translatable("color.minecraft." + DyeColor.byId(color - 1).getName()));
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty()) {
            return InteractionResult.PASS; // a cart, for example
        }
        if (level instanceof ServerLevel server) {
            player.displayClientMessage(describe(server, pos), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** Called every tick for every cart on it; only the first one of a train counts. */
    @Override
    public void onMinecartPass(BlockState state, Level level, BlockPos pos, AbstractMinecart cart) {
        List<AbstractMinecart> train = Trains.trainOf(cart);
        if (level.isClientSide || !train.isEmpty() && train.getFirst() != cart) {
            return;
        }
        List<AbstractMinecart> carts = train.isEmpty() ? List.of(cart) : train;
        int color = state.getValue(COLOR);
        boolean wanted = color == 0 ? carts.stream().anyMatch(Cargo::isLoaded)
                : carts.stream().anyMatch(c -> c instanceof Locomotive engine && engine.color() == color);
        if (wanted != state.getValue(POWERED)) {
            level.setBlock(pos, state.setValue(POWERED, wanted), Block.UPDATE_ALL);
            level.updateNeighborsAt(pos.below(), this);
        }
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
        return state.getValue(POWERED) ? 15 : 0;
    }

    @Override
    protected int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
        return state.getValue(POWERED) && side == Direction.UP ? 15 : 0;
    }
}
