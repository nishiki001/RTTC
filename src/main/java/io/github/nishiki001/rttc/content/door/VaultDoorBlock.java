package io.github.nishiki001.rttc.content.door;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.machine.TurnableBlock;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A round door of 3 by 3 blocks in one piece. From outside, where it faces, only a signal opens it, from inside a hand, too. The block entity is in its middle. */
public class VaultDoorBlock extends TurnableBlock implements EntityBlock {
    /** In rows of three from below; the columns go clockwise from where it faces. */
    public static final IntegerProperty PART = IntegerProperty.create("part", 0, 8);
    public static final int MIDDLE = 4;
    private static final int PLACED = 1;
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
    /** One can walk through while it swings, so that nobody gets caught in it. */
    public static final BooleanProperty MOVING = BooleanProperty.create("moving");
    private static final VoxelShape CLOSED_X = box(3, 0, 0, 13, 16, 16), CLOSED_Z = box(0, 0, 3, 16, 16, 13);
    /** What is left of the frame around the hole, in pixels. */
    private static final double RIM = 4;

    public VaultDoorBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(PART, PLACED).setValue(OPEN, false).setValue(MOVING, false));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(VaultDoorBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, PART, OPEN, MOVING);
    }

    /** Where another part of the same door is. */
    static BlockPos part(BlockPos pos, BlockState state, int part) {
        int from = state.getValue(PART);
        return pos.relative(state.getValue(FACING).getClockWise(), part % 3 - from % 3).above(part / 3 - from / 3);
    }

    /** It faces whoever builds it. */
    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
        Level level = context.getLevel();
        for (int i = 0; i < 9; i++) {
            BlockPos pos = part(context.getClickedPos(), state, i);
            if (level.isOutsideBuildHeight(pos) || !level.getWorldBorder().isWithinBounds(pos) || !level.getBlockState(pos).canBeReplaced(context)) {
                if (level.isClientSide && context.getPlayer() != null) {
                    context.getPlayer().displayClientMessage(Component.translatable("message.rttc.vault_door.room"), true);
                }
                return null;
            }
        }
        return state;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        if (!level.isClientSide) {
            for (int i = 0; i < 9; i++) {
                if (i != PLACED) {
                    level.setBlock(part(pos, state, i), state.setValue(PART, i), UPDATE_ALL);
                }
            }
            look(level, pos, state);
        }
    }

    /** Without one of its parts none stays. */
    @Override
    protected BlockState updateShape(BlockState state, Direction side, BlockState neighbour, LevelAccessor level, BlockPos pos, BlockPos next) {
        Direction right = state.getValue(FACING).getClockWise();
        int part = state.getValue(PART), column = part % 3 + (side == right ? 1 : side == right.getOpposite() ? -1 : 0), row = part / 3 + side.getStepY();
        if (side.getAxis() == state.getValue(FACING).getAxis() || column < 0 || column > 2 || row < 0 || row > 2) {
            return state;
        }
        return neighbour.is(this) && neighbour.getValue(FACING) == state.getValue(FACING) && neighbour.getValue(PART) == row * 3 + column ? state : Blocks.AIR.defaultBlockState();
    }

    /** The middle is what drops, and it would also do so for whoever gets nothing for it. */
    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        BlockPos middle = part(pos, state, MIDDLE);
        if (!level.isClientSide && !middle.equals(pos) && level.getBlockState(middle).is(this) && (player.isCreative() || !player.hasCorrectToolForDrops(state, level, pos))) {
            level.setBlock(middle, Blocks.AIR.defaultBlockState(), UPDATE_ALL | UPDATE_SUPPRESS_DROPS);
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos from, boolean moved) {
        if (!level.isClientSide && !block.equals(this)) {
            look(level, pos, state);
        }
    }

    private static void look(Level level, BlockPos pos, BlockState state) {
        if (level.getBlockEntity(part(pos, state, MIDDLE)) instanceof VaultDoorBlockEntity door) {
            door.checkSignal();
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(part(pos, state, MIDDLE)) instanceof VaultDoorBlockEntity door) {
            if (state.getValue(OPEN) || isInside(player.position(), pos, state)) {
                door.turn();
            } else {
                player.displayClientMessage(Component.translatable("message.rttc.vault_door.locked"), true);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static boolean isInside(Vec3 place, BlockPos pos, BlockState state) {
        return place.subtract(Vec3.atCenterOf(pos)).dot(Vec3.atLowerCornerOf(state.getValue(FACING).getNormal())) < 0;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Direction facing = state.getValue(FACING);
        VoxelShape closed = facing.getAxis() == Direction.Axis.X ? CLOSED_X : CLOSED_Z;
        if (!state.getValue(OPEN) && !state.getValue(MOVING)) {
            return closed;
        }
        VoxelShape rim = Shapes.empty();
        int column = state.getValue(PART) % 3 - 1, row = state.getValue(PART) / 3 - 1;
        if (row != 0) {
            rim = Shapes.or(rim, row < 0 ? box(0, 0, 0, 16, RIM, 16) : box(0, 16 - RIM, 0, 16, 16, 16));
        }
        if (column != 0) {
            rim = Shapes.or(rim, switch (column > 0 ? facing.getClockWise() : facing.getCounterClockWise()) {
                case EAST -> box(16 - RIM, 0, 0, 16, 16, 16);
                case WEST -> box(0, 0, 0, RIM, 16, 16);
                case SOUTH -> box(0, 0, 16 - RIM, 16, 16, 16);
                default -> box(0, 0, 0, 16, 16, RIM);
            });
        }
        return Shapes.join(rim, closed, BooleanOp.AND);
    }

    /** All of the frame is the model of the middle. */
    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return state.getValue(PART) == MIDDLE ? RenderShape.MODEL : RenderShape.INVISIBLE;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return state.getValue(OPEN);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(PART) == MIDDLE ? new VaultDoorBlockEntity(pos, state) : null;
    }

    /** Closed and still it needs none. */
    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide || type != ModBlockEntities.VAULT_DOOR.get() || !state.getValue(OPEN) && !state.getValue(MOVING) ? null : (l, pos, s, door) -> ((VaultDoorBlockEntity) door).serverTick();
    }
}
