package io.github.nishiki001.rttc.content.rail;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.Locale;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Holds a train as long as another one is on the rails ahead, up to the next signal; see {@link Signals}. Red while one waits, which is also a redstone signal.
 * With a wrench it can be made to let trains through only one way.
 */
public class SignalRailBlock extends StraightRailBlock {
    /** Seen from above, with north or east on top. */
    public enum Way implements StringRepresentable {
        BOTH, UP, DOWN;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    public static final BooleanProperty RED = BlockStateProperties.POWERED;
    public static final EnumProperty<Way> WAY = EnumProperty.create("way", Way.class);
    private static final int CHECK = 20;

    public SignalRailBlock(Properties properties) {
        super(NORMAL, properties);
        registerDefaultState(defaultBlockState().setValue(RED, false).setValue(WAY, Way.BOTH));
    }

    @Override
    protected MapCodec<? extends BaseRailBlock> codec() {
        return simpleCodec(SignalRailBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(RED, WAY);
    }

    /** Whether trains may go over it that way. */
    static boolean lets(BlockState state, Direction ahead) {
        Way way = state.getValue(WAY);
        return way == Way.BOTH || way == way(ahead);
    }

    private static Way way(Direction ahead) {
        return ahead == Direction.NORTH || ahead == Direction.EAST ? Way.UP : Way.DOWN;
    }

    /** Only the way the player looks, or both again. */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(ModItems.WRENCH)) {
            return super.useItemOn(stack, state, level, pos, player, hand, hit);
        }
        if (level instanceof ServerLevel server) {
            Direction.Axis axis = Rails.leads(state.getValue(SHAPE), Direction.NORTH) ? Direction.Axis.Z : Direction.Axis.X;
            Direction look = Stream.of(Direction.orderedByNearest(player)).filter(d -> d.getAxis() == axis).findFirst().orElseThrow();
            Way way = state.getValue(WAY) == way(look) ? Way.BOTH : way(look);
            level.setBlockAndUpdate(pos, state.setValue(WAY, way));
            RailMap.of(server.getServer()).forgetRoutes();
            level.playSound(null, pos, SoundEvents.ITEM_FRAME_ROTATE_ITEM, SoundSource.BLOCKS, 1, 0.8F);
            player.displayClientMessage(way == Way.BOTH ? Component.translatable("message.rttc.signal_rail.both")
                    : Component.translatable("message.rttc.signal_rail.one", Component.translatable("message.rttc.way." + look.getName())), true);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    /** What pointed east or north may point south or west now. */
    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        Direction before = Rails.leads(state.getValue(SHAPE), Direction.NORTH) ? Direction.NORTH : Direction.EAST;
        BlockState turned = super.rotate(state, rotation);
        return way(rotation.rotate(before)) == Way.UP ? turned : turned.setValue(WAY, opposite(state.getValue(WAY)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        Direction before = Rails.leads(state.getValue(SHAPE), Direction.NORTH) ? Direction.NORTH : Direction.EAST;
        BlockState mirrored = super.mirror(state, mirror);
        return mirror.mirror(before) == before ? mirrored : mirrored.setValue(WAY, opposite(state.getValue(WAY)));
    }

    private static Way opposite(Way way) {
        return way == Way.BOTH ? way : way == Way.UP ? Way.DOWN : Way.UP;
    }

    static void show(Level level, BlockPos pos, boolean red) {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof SignalRailBlock block && state.getValue(RED) != red) {
            level.setBlock(pos, state.setValue(RED, red), Block.UPDATE_ALL);
            level.updateNeighborsAt(pos.below(), block);
            if (red) {
                level.scheduleTick(pos, block, CHECK);
            }
        }
    }

    /** The train may have been taken away while it waited. */
    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(RED)) {
            if (level.getEntitiesOfClass(AbstractMinecart.class, new AABB(pos)).isEmpty()) {
                show(level, pos, false);
            } else {
                level.scheduleTick(pos, this, CHECK);
            }
        }
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moved) {
        super.onPlace(state, level, pos, oldState, moved);
        if (level instanceof ServerLevel server && !oldState.is(this)) {
            Signals.of(server).forgetLinks();
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        super.onRemove(state, level, pos, newState, moved);
        if (level instanceof ServerLevel server && !newState.is(this)) {
            Signals.of(server).forgetLinks();
            if (state.getValue(RED)) {
                level.updateNeighborsAt(pos.below(), this);
            }
        }
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
        return state.getValue(RED) ? 15 : 0;
    }

    @Override
    protected int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
        return state.getValue(RED) && side == Direction.UP ? 15 : 0;
    }
}
