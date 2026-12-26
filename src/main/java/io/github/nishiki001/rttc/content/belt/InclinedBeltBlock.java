package io.github.nishiki001.rttc.content.belt;

import io.github.nishiki001.rttc.kinetic.KineticBlock;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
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
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

/**
 * A {@link ConveyorBeltBlock} that rises by one block, up or down. The next one of a slope lies diagonally above it. Whoever stands on it climbs steps
 * so low that nobody notices them; items can't climb, so they are guided along the slope. Where a flat belt lies before or behind it, it rises only by
 * half, from or to the top of that.
 */
public class InclinedBeltBlock extends KineticBlock {
    /** Uphill, whichever way it runs. */
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final BooleanProperty DOWN = BooleanProperty.create("down");
    public static final EnumProperty<Part> PART = EnumProperty.create("part", Part.class);
    /** The most of a slope that is turned around at once, each way. */
    private static final int LONGEST = 64;
    private static final int STEPS = 8;
    /** How far above the slope items are, or their front would hit the floor at its upper end. */
    private static final double OVER = 0.15;
    /** Where the last belt of a slope looks for an inventory, and how high items stay there. */
    private static final double AT_END = 0.6;
    /** How far above the next block they leave the slope. */
    private static final double CLEAR = 0.03;
    /** Of an item: its gravity, what the air leaves of its speed in a tick, and how fast it gets back to the slope. */
    private static final double GRAVITY = 0.04, AIR = 0.98, STRAIGHTEN = 0.25;
    private static final VoxelShape FLOOR = Block.box(0, 0, 0, 16, 1, 16);
    private static final Map<Part, Map<Direction, VoxelShape>> SHAPES = new EnumMap<>(Part.class);

    /** How high a belt starts and ends, in blocks. */
    public enum Part implements StringRepresentable {
        MIDDLE(0, 1), FOOT(0.5, 1), TOP(0, 0.5);

        public final double from, to;

        Part(double from, double to) {
            this.from = from;
            this.to = to;
        }

        /** along goes from 0 to 1, uphill. */
        double height(double along) {
            return this.from + (this.to - this.from) * along;
        }

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    static {
        for (Part part : Part.values()) {
            Map<Direction, VoxelShape> shapes = new EnumMap<>(Direction.class);
            Direction.Plane.HORIZONTAL.forEach(facing -> shapes.put(facing, shape(part, facing)));
            SHAPES.put(part, shapes);
        }
    }

    private static VoxelShape shape(Part part, Direction facing) {
        VoxelShape shape = Shapes.empty();
        for (int step = 0; step < STEPS; step++) {
            double from = 16.0 * step / STEPS, top = 16 * part.height((double) step / STEPS) + 1;
            shape = Shapes.or(shape, switch (facing) {
                case NORTH -> Block.box(0, 0, 0, 16, top, 16 - from);
                case SOUTH -> Block.box(0, 0, from, 16, top, 16);
                case WEST -> Block.box(0, 0, 0, 16 - from, top, 16);
                default -> Block.box(from, 0, 0, 16, top, 16);
            });
        }
        return shape;
    }

    public InclinedBeltBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(DOWN, false).setValue(PART, Part.MIDDLE).setValue(SPEED, 1));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING, DOWN, PART, SPEED);
    }

    @Override
    public boolean connects(BlockState state, Direction side) {
        return side != Direction.UP;
    }

    @Override
    public int load() {
        return ConveyorBeltBlock.POWER;
    }

    static BlockPos above(BlockPos pos, Direction facing) {
        return pos.relative(facing).above();
    }

    static BlockPos below(BlockPos pos, Direction facing) {
        return pos.relative(facing, -1).below();
    }

    private boolean isSlope(BlockState state, Direction facing) {
        return state.is(this) && state.getValue(FACING) == facing;
    }

    /** The rest of the slope. */
    @Override
    public List<BlockPos> farParts(BlockPos pos, BlockState state, Function<BlockPos, BlockState> loaded) {
        Direction facing = state.getValue(FACING);
        BlockPos above = above(pos, facing), below = below(pos, facing);
        List<BlockPos> parts = new ArrayList<>(2);
        BlockState up = loaded.apply(above), down = loaded.apply(below);
        if (up == null || isSlope(up, facing)) {
            parts.add(above);
        }
        if (down == null || isSlope(down, facing)) {
            parts.add(below);
        }
        return parts;
    }

    @Override
    public boolean linksLike(BlockState state, BlockState other) {
        return state.getValue(FACING) == other.getValue(FACING);
    }

    /** Continues the slope that it is placed at the end of. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            BlockState below = context.getLevel().getBlockState(below(context.getClickedPos(), facing));
            if (isSlope(below, facing)) {
                return fitted(defaultBlockState().setValue(FACING, facing).setValue(DOWN, below.getValue(DOWN)), context.getLevel(), context.getClickedPos());
            }
        }
        return fitted(defaultBlockState().setValue(FACING, context.getHorizontalDirection()), context.getLevel(), context.getClickedPos());
    }

    /** To the flat belts at its ends. */
    private static BlockState fitted(BlockState state, BlockGetter level, BlockPos pos) {
        Direction facing = state.getValue(FACING);
        return state.setValue(PART, isFlat(level, pos.relative(facing, -1)) ? Part.FOOT : isFlat(level, pos.relative(facing)) ? Part.TOP : Part.MIDDLE);
    }

    private static boolean isFlat(BlockGetter level, BlockPos pos) {
        return level.getBlockState(pos).getBlock() instanceof ConveyorBeltBlock;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction side, BlockState neighbour, LevelAccessor level, BlockPos pos, BlockPos neighbourPos) {
        BlockState updated = super.updateShape(state, side, neighbour, level, pos, neighbourPos);
        return updated.is(this) && side.getAxis() == state.getValue(FACING).getAxis() ? fitted(updated, level, pos) : updated;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(PART)).get(state.getValue(FACING));
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (context instanceof EntityCollisionContext who && who.getEntity() instanceof ItemEntity) {
            return state.getValue(TURNING) ? Shapes.empty() : FLOOR;
        }
        return getShape(state, level, pos, context);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!state.getValue(TURNING) || entity.isShiftKeyDown() || entity.isPassenger()) {
            return;
        }
        Direction uphill = state.getValue(FACING), ahead = state.getValue(DOWN) ? uphill.getOpposite() : uphill;
        double speed = ConveyorBeltBlock.SPEED_PER_RAD * state.getValue(SPEED);
        if (entity instanceof ItemEntity item) {
            if (pos.equals(item.blockPosition())) {
                guide(level, pos, state.getValue(PART), uphill, ahead, speed, item);
            }
        } else if (entity.onGround() && carries(level, pos, uphill, entity)) {
            ConveyorBeltBlock.push(level, BlockPos.containing(entity.position().add(0, -0.5, 0)), ahead, speed, entity);
        }
    }

    /** The highest belt that somebody touches, because their front stands on the next one long before they do. Only one of those beside each other, and no flat one. */
    private boolean carries(Level level, BlockPos pos, Direction uphill, Entity entity) {
        BlockPos at = entity.blockPosition(), above = above(pos, uphill);
        return at.get(uphill.getClockWise().getAxis()) == pos.get(uphill.getClockWise().getAxis()) && !(level.getBlockState(at).getBlock() instanceof ConveyorBeltBlock)
                && !(entity.getBoundingBox().intersects(new AABB(above)) && isSlope(level.getBlockState(above), uphill));
    }

    private void guide(Level level, BlockPos pos, Part part, Direction uphill, Direction ahead, double speed, ItemEntity item) {
        Vec3 fromMiddle = item.position().subtract(Vec3.atBottomCenterOf(pos));
        double along = fromMiddle.x * uphill.getStepX() + fromMiddle.z * uphill.getStepZ() + 0.5; // from 0 to 1
        double height = part.height(along + (ahead == uphill ? speed : -speed)) + OVER;
        double gone = ahead == uphill ? along : 1 - along; // it must know the end one tick before
        if (gone + speed > AT_END && !isSlope(level.getBlockState(ahead == uphill ? above(pos, uphill) : below(pos, uphill)), uphill)) {
            BlockPos next = pos.relative(ahead);
            boolean full = level instanceof ServerLevel server && ConveyorBeltBlock.insert(server, next, ahead.getOpposite(), item);
            // no higher than what is there, or fast ones would fly over it; and if that is full, they wait in front of it
            double over = full ? 0 : level.getBlockState(next).getCollisionShape(level, next).max(Direction.Axis.Y) + CLEAR;
            height = Math.min(height, Math.max(AT_END, over));
        }
        double up = Mth.clamp(height - fromMiddle.y, -STRAIGHTEN, STRAIGHTEN);
        double kept = AIR * (item.onGround() ? level.getBlockState(pos.below()).getFriction(level, pos.below(), item) : 1);
        double toMiddle = Mth.clamp(-(uphill.getAxis() == Direction.Axis.X ? fromMiddle.z : fromMiddle.x), -speed, speed);
        double x = uphill.getAxis() == Direction.Axis.X ? ahead.getStepX() * speed : toMiddle, z = uphill.getAxis() == Direction.Axis.X ? toMiddle : ahead.getStepZ() * speed;
        item.setDeltaMovement(x / kept, (up + GRAVITY) / AIR, z / kept);
    }

    /** For hoppers, pipes and machines. */
    @Nullable
    public static IItemHandler inlet(Level level, BlockPos pos, BlockState state, @Nullable Direction side) {
        return BeltInlet.of(level, pos, state.getValue(PART).height(0.5) + OVER, side);
    }

    /** Sneaking turns the whole slope around. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.isSecondaryUseActive() || !player.getMainHandItem().isEmpty()) {
            return super.useWithoutItem(state, level, pos, player, hit);
        }
        if (!level.isClientSide) {
            turnAround(level, pos, state.getValue(FACING), !state.getValue(DOWN));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private void turnAround(Level level, BlockPos start, Direction facing, boolean down) {
        for (boolean upwards : new boolean[] {true, false}) {
            BlockPos pos = start;
            for (int i = 0; i < LONGEST && level.isLoaded(pos) && isSlope(level.getBlockState(pos), facing); i++) {
                level.setBlockAndUpdate(pos, level.getBlockState(pos).setValue(DOWN, down));
                pos = upwards ? above(pos, facing) : below(pos, facing);
            }
        }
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
