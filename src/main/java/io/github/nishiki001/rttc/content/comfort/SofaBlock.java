package io.github.nishiki001.rttc.content.comfort;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.content.paint.DyedBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** To sit on. Several side by side are one long one, with arms only at its ends. */
public class SofaBlock extends DyedBlock {
    /** Where somebody on it looks. */
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    /** Arms, as seen by somebody on it. */
    public static final BooleanProperty LEFT = BooleanProperty.create("left"), RIGHT = BooleanProperty.create("right");
    private static final VoxelShape SHAPE = box(0, 0, 0, 16, 8, 16);

    public SofaBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(LEFT, true).setValue(RIGHT, true));
    }

    @Override
    protected MapCodec<SofaBlock> codec() {
        return simpleCodec(SofaBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING, LEFT, RIGHT);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getHorizontalDirection().getOpposite();
        BlockState state = defaultBlockState().setValue(FACING, facing);
        return state.setValue(LEFT, !goesOn(state, context.getLevel().getBlockState(context.getClickedPos().relative(facing.getCounterClockWise()))))
                .setValue(RIGHT, !goesOn(state, context.getLevel().getBlockState(context.getClickedPos().relative(facing.getClockWise()))));
    }

    private static boolean goesOn(BlockState state, BlockState next) {
        return next.is(state.getBlock()) && next.getValue(FACING) == state.getValue(FACING);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction side, BlockState neighbour, LevelAccessor level, BlockPos pos, BlockPos next) {
        Direction facing = state.getValue(FACING);
        return side == facing.getCounterClockWise() ? state.setValue(LEFT, !goesOn(state, neighbour)) : side == facing.getClockWise() ? state.setValue(RIGHT, !goesOn(state, neighbour)) : state;
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        BlockState turned = state.setValue(FACING, mirror.mirror(state.getValue(FACING)));
        return mirror == Mirror.NONE ? turned : turned.setValue(LEFT, state.getValue(RIGHT)).setValue(RIGHT, state.getValue(LEFT));
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player.isSecondaryUseActive() || player.isPassenger()) {
            return InteractionResult.PASS;
        }
        if (level instanceof ServerLevel server && player instanceof ServerPlayer sitter && level.getEntitiesOfClass(SofaSeat.class, new AABB(pos)).isEmpty()) {
            sitter.connection.teleport(sitter.getX(), sitter.getY(), sitter.getZ(), state.getValue(FACING).toYRot(), 0); // or they would look at the back of it
            SofaSeat seat = new SofaSeat(server, pos);
            level.addFreshEntity(seat);
            sitter.startRiding(seat);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
