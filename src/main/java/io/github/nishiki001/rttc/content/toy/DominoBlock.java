package io.github.nishiki001.rttc.content.toy;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.content.paint.DyedBlock;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Queue;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Two dominoes, one behind the other. Falling is only a few changes of the state, so a row that stands or lies costs nothing. */
public class DominoBlock extends DyedBlock {
    /** The way they fall, or would. */
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    /** 0 stands; 1 and 2 are on the way; the rest has fallen: onto the next ones, flat as the last of the row, or against something. */
    public static final IntegerProperty FALLEN = IntegerProperty.create("fallen", 0, 5);
    private static final int FALLING = 2, ON_NEXT = 3, FLAT = 4, AGAINST = 5;
    private static final int STEP = 2;
    /** So many are put up again at once. */
    private static final int MOST = 1024;
    private static final VoxelShape STANDING_X = Block.box(2, 0, 4, 14, 12, 12), STANDING_Z = Block.box(4, 0, 2, 12, 12, 14);
    private static final VoxelShape LYING_X = Block.box(0, 0, 4, 16, 8, 12), LYING_Z = Block.box(4, 0, 0, 12, 8, 16);

    public DominoBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(FALLEN, 0));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return simpleCodec(DominoBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING, FALLEN);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection());
    }

    /** Who goes on around a corner turns the last ones of the row there. */
    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        Direction way = state.getValue(FACING);
        BlockPos corner = next(level, pos, way.getOpposite());
        BlockState there = corner == null ? null : level.getBlockState(corner);
        if (!level.isClientSide && there != null && stands(there) && there.getValue(FACING).getAxis() != way.getAxis() && next(level, corner, there.getValue(FACING)) == null) {
            level.setBlock(corner, there.setValue(FACING, way), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        boolean x = state.getValue(FACING).getAxis() == Direction.Axis.X;
        return state.getValue(FALLEN) < ON_NEXT ? x ? STANDING_X : STANDING_Z : x ? LYING_X : LYING_Z;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction side, BlockState other, LevelAccessor level, BlockPos pos, BlockPos otherPos) {
        return side == Direction.DOWN && !canSurvive(state, level, pos) ? Blocks.AIR.defaultBlockState() : state;
    }

    private boolean stands(BlockState state) {
        return state.is(this) && state.getValue(FALLEN) == 0;
    }

    /** The dominoes on that side, also a step up or down. Null if there are none, or if they aren't loaded. */
    @Nullable
    private BlockPos next(Level level, BlockPos pos, Direction side) {
        BlockPos beside = pos.relative(side);
        if (level.isLoaded(beside)) {
            for (BlockPos at : new BlockPos[] {beside, beside.below(), beside.above()}) {
                if (level.getBlockState(at).is(this)) {
                    return at;
                }
            }
        }
        return null;
    }

    private boolean standsBeside(Level level, BlockPos pos, Direction side) {
        BlockPos next = next(level, pos, side);
        return next != null && stands(level.getBlockState(next));
    }

    /** Something pushes them that way. Those that stand across, or at the end of a row, fall to the side where it goes on; if it does on both, it branches. */
    private void push(Level level, BlockPos pos, Direction way) {
        BlockState state = level.getBlockState(pos);
        if (!stands(state)) {
            return;
        }
        boolean across = state.getValue(FACING).getAxis() != way.getAxis();
        Direction one = way.getClockWise(), other = way.getCounterClockWise();
        boolean toOne = standsBeside(level, pos, one), toOther = standsBeside(level, pos, other);
        if (across || next(level, pos, way) == null && (toOne || toOther)) {
            fall(level, pos, state, toOne ? one : other);
            if (toOne && toOther) {
                push(level, next(level, pos, other), other);
            }
        } else {
            fall(level, pos, state, way);
        }
    }

    private void fall(Level level, BlockPos pos, BlockState state, Direction way) {
        level.setBlock(pos, state.setValue(FACING, way).setValue(FALLEN, 1), Block.UPDATE_CLIENTS);
        level.scheduleTick(pos, this, STEP);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int fallen = state.getValue(FALLEN);
        Direction way = state.getValue(FACING);
        if (fallen == 1) {
            level.setBlock(pos, state.setValue(FALLEN, FALLING), Block.UPDATE_CLIENTS);
            level.scheduleTick(pos, this, STEP);
        } else if (fallen == FALLING) {
            BlockPos next = next(level, pos, way), ahead = pos.relative(way);
            boolean open = next == null && level.isLoaded(ahead) && level.getBlockState(ahead).getCollisionShape(level, ahead).isEmpty();
            level.setBlockAndUpdate(pos, state.setValue(FALLEN, next != null ? ON_NEXT : open ? FLAT : AGAINST));
            level.playSound(null, pos, SoundEvents.WOODEN_BUTTON_CLICK_ON, SoundSource.BLOCKS, 0.4F, 1.4F + 0.3F * random.nextFloat());
            if (next != null) {
                push(level, next, way);
            }
        }
    }

    /** A push away from whoever clicks. Sneaking puts the whole row up again. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty()) {
            return InteractionResult.PASS; // to go on with the row
        }
        if (!level.isClientSide) {
            if (player.isSecondaryUseActive()) {
                putUp(level, pos);
            } else {
                push(level, pos, along(state, player.getDirection(), player.getViewVector(1).get(state.getValue(FACING).getAxis()) >= 0));
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** The way that somebody looks, or the nearest that these can fall. */
    private static Direction along(BlockState state, Direction way, boolean positive) {
        Direction.Axis axis = state.getValue(FACING).getAxis();
        return way.getAxis() == axis ? way : Direction.fromAxisAndDirection(axis, positive ? Direction.AxisDirection.POSITIVE : Direction.AxisDirection.NEGATIVE);
    }

    private void putUp(Level level, BlockPos start) {
        Set<BlockPos> found = new HashSet<>(Set.of(start));
        Queue<BlockPos> open = new ArrayDeque<>(found);
        while (!open.isEmpty()) {
            BlockPos pos = open.remove();
            level.setBlockAndUpdate(pos, level.getBlockState(pos).setValue(FALLEN, 0));
            for (Direction side : Direction.Plane.HORIZONTAL) {
                BlockPos next = next(level, pos, side);
                if (next != null && found.size() < MOST && found.add(next)) {
                    open.add(next);
                }
            }
        }
        level.playSound(null, start, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 0.7F, 1.4F);
    }

    @Override
    protected void onProjectileHit(Level level, BlockState state, BlockHitResult hit, Projectile projectile) {
        if (!level.isClientSide) {
            push(level, hit.getBlockPos(), along(state, projectile.getDirection(), projectile.getDeltaMovement().get(state.getValue(FACING).getAxis()) >= 0));
        }
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos from, boolean movedByPiston) {
        if (!level.isClientSide && state.getValue(FALLEN) == 0 && level.hasNeighborSignal(pos)) {
            fall(level, pos, state, state.getValue(FACING));
        }
    }

    /** The end of the row gives a signal to what it falls against, or to where it lies. */
    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
        return state.getValue(FALLEN) >= FLAT && side == state.getValue(FACING).getOpposite() ? 15 : 0;
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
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
