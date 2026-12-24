package io.github.nishiki001.rttc.content.swing;

import com.mojang.serialization.MapCodec;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The seat of a swing. Its ropes go up to the first thing above it. While nobody is on it, it does nothing. */
public class SwingBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    /** Of the seat above the bottom of the block, and how long the ropes must and may be, in blocks. */
    static final double SEAT = 0.5;
    public static final int LONGEST = 16;
    private static final double SHORTEST = 1.9;
    private static final VoxelShape SHAPE_X = Block.box(5, 6, 1, 11, 10, 15), SHAPE_Z = Block.box(1, 6, 5, 15, 10, 11);

    public SwingBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(SwingBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    /** From the seat to the first thing above it, or 0 if there is nothing in reach or no room for somebody between them. */
    public static double ropes(BlockGetter level, BlockPos pos) {
        for (int i = 1; i <= LONGEST; i++) {
            BlockPos above = pos.above(i);
            VoxelShape shape = level.getBlockState(above).getCollisionShape(level, above);
            if (!shape.isEmpty()) {
                double length = i + shape.min(Direction.Axis.Y) - SEAT;
                return length < SHORTEST ? 0 : length;
            }
        }
        return 0;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        if (ropes(context.getLevel(), context.getClickedPos()) == 0) {
            if (context.getPlayer() instanceof ServerPlayer player) {
                player.displayClientMessage(Component.translatable("message.rttc.swing.nothing", LONGEST), true);
            }
            return null;
        }
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(FACING).getAxis() == Direction.Axis.X ? SHAPE_X : SHAPE_Z;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player.isSecondaryUseActive() || player.isPassenger()) {
            return InteractionResult.PASS;
        }
        if (level instanceof ServerLevel server && player instanceof ServerPlayer rider) {
            double ropes = ropes(level, pos);
            if (ropes == 0) {
                rider.displayClientMessage(Component.translatable("message.rttc.swing.nothing", LONGEST), true);
                return InteractionResult.CONSUME;
            }
            SwingSeat seat = seat(server, pos);
            if (seat == null || !seat.isVehicle()) {
                rider.connection.teleport(rider.getX(), rider.getY(), rider.getZ(), state.getValue(FACING).toYRot(), 0);
                (seat == null ? SwingSeat.hang(server, pos, ropes, state.getValue(FACING)) : seat).take(rider);
                rider.displayClientMessage(Component.translatable("message.rttc.swing.how"), true);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** One that is still moving, with or without somebody on it. */
    private static SwingSeat seat(ServerLevel level, BlockPos pos) {
        List<SwingSeat> seats = level.getEntitiesOfClass(SwingSeat.class, new AABB(pos).inflate(LONGEST), seat -> seat.home().equals(pos));
        return seats.isEmpty() ? null : seats.getFirst();
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SwingBlockEntity(pos, state);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }
}
