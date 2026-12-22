package io.github.nishiki001.rttc.content.factory;

import com.google.common.collect.ImmutableMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A grate to walk on. It gets a railing where one could fall off, and an empty hand opens and closes that. */
public class CatwalkBlock extends Block {
    public static final Map<Direction, EnumProperty<Side>> SIDES = ImmutableMap.of(
            Direction.NORTH, EnumProperty.create("north", Side.class), Direction.EAST, EnumProperty.create("east", Side.class),
            Direction.SOUTH, EnumProperty.create("south", Side.class), Direction.WEST, EnumProperty.create("west", Side.class));
    private static final int FLOOR = 2, RAILING = 16, FENCE = 24; // nobody jumps over it

    private final Map<BlockState, VoxelShape> shapes, collisions;

    public CatwalkBlock(Properties properties) {
        super(properties);
        BlockState state = this.stateDefinition.any();
        for (EnumProperty<Side> side : SIDES.values()) {
            state = state.setValue(side, Side.RAILING);
        }
        registerDefaultState(state);
        this.shapes = getShapeForEachState(s -> shape(s, RAILING));
        this.collisions = getShapeForEachState(s -> shape(s, FENCE));
    }

    private static VoxelShape shape(BlockState state, int height) {
        VoxelShape shape = Block.box(0, 0, 0, 16, FLOOR, 16);
        for (Direction side : SIDES.keySet()) {
            if (state.getValue(SIDES.get(side)) == Side.RAILING) {
                shape = Shapes.or(shape, switch (side) {
                    case NORTH -> Block.box(0, FLOOR, 0, 16, height, 1);
                    case SOUTH -> Block.box(0, FLOOR, 15, 16, height, 16);
                    case WEST -> Block.box(0, FLOOR, 0, 1, height, 16);
                    default -> Block.box(15, FLOOR, 0, 16, height, 16);
                });
            }
        }
        return shape;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return this.shapes.get(state);
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return this.collisions.get(state);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState();
        for (Direction side : SIDES.keySet()) {
            BlockPos next = context.getClickedPos().relative(side);
            state = state.setValue(SIDES.get(side), closed(context.getLevel(), next, context.getLevel().getBlockState(next), side));
        }
        return state;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction side, BlockState neighbour, LevelAccessor level, BlockPos pos, BlockPos next) {
        EnumProperty<Side> property = SIDES.get(side);
        return property == null || state.getValue(property) == Side.OPEN ? state : state.setValue(property, closed(level, next, neighbour, side));
    }

    /** What is on a side that nobody has opened. */
    private Side closed(BlockGetter level, BlockPos next, BlockState neighbour, Direction side) {
        return neighbour.is(this) || neighbour.isFaceSturdy(level, next, side.getOpposite()) ? Side.NONE : Side.RAILING;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty() || !player.mayBuild()) {
            return InteractionResult.PASS;
        }
        Vec3 at = hit.getLocation().subtract(Vec3.atCenterOf(pos));
        Direction side = Direction.getNearest(at.x, 0, at.z);
        EnumProperty<Side> property = SIDES.get(side);
        BlockPos next = pos.relative(side);
        Side closed = closed(level, next, level.getBlockState(next), side);
        boolean open = state.getValue(property) == Side.OPEN;
        if (!open && closed == Side.NONE) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            level.setBlock(pos, state.setValue(property, open ? closed : Side.OPEN), Block.UPDATE_ALL);
            level.playSound(null, pos, open ? SoundEvents.IRON_TRAPDOOR_CLOSE : SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.BLOCKS, 0.6F, 1.4F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        BlockState turned = state;
        for (Direction side : SIDES.keySet()) {
            turned = turned.setValue(SIDES.get(rotation.rotate(side)), state.getValue(SIDES.get(side)));
        }
        return turned;
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        BlockState turned = state;
        for (Direction side : SIDES.keySet()) {
            turned = turned.setValue(SIDES.get(mirror.mirror(side)), state.getValue(SIDES.get(side)));
        }
        return turned;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        SIDES.values().forEach(builder::add);
    }

    public enum Side implements StringRepresentable {
        /** Nothing to fall off. */
        NONE("none"), RAILING("railing"),
        /** By hand, and it stays so. */
        OPEN("open");

        private final String name;

        Side(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }
    }
}
