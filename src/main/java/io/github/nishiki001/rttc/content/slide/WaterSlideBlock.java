package io.github.nishiki001.rttc.content.slide;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.content.paint.DyedBlock;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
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
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** An open channel with water in it. It finds its shape by itself, from where the water comes. Whoever steps into its beginning slides down. */
public class WaterSlideBlock extends DyedBlock {
    /** What the water does, looking along with it: it comes from behind, from above behind, or from one side. */
    public enum Shape implements StringRepresentable {
        FLAT, SLOPE, LEFT, RIGHT;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    /** Where the water leaves it. */
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final EnumProperty<Shape> SHAPE = EnumProperty.create("shape", Shape.class);
    /** Of the floor, in blocks. */
    static final double FLOOR = 2 / 16.0;
    private static final int STEPS = 8;
    /** So many parts further on somebody can still build. */
    private static final int NEAR = 16;
    private static final VoxelShape BOTTOM = box(0, 0, 0, 16, 2, 16);
    private static final Map<Direction, VoxelShape> WALLS = new EnumMap<>(Direction.class), SLOPES = new EnumMap<>(Direction.class);

    static {
        WALLS.put(Direction.NORTH, box(0, 0, 0, 16, 9, 2));
        WALLS.put(Direction.SOUTH, box(0, 0, 14, 16, 9, 16));
        WALLS.put(Direction.WEST, box(0, 0, 0, 2, 9, 16));
        WALLS.put(Direction.EAST, box(14, 0, 0, 16, 9, 16));
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            SLOPES.put(facing, slope(facing));
        }
    }

    public WaterSlideBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(SHAPE, Shape.FLAT));
    }

    /** High where the water comes from. */
    private static VoxelShape slope(Direction facing) {
        VoxelShape shape = Shapes.empty();
        for (int step = 0; step < STEPS; step++) {
            double to = 16.0 * (step + 1) / STEPS, top = 16 - 16.0 * step / STEPS;
            shape = Shapes.or(shape, switch (facing) {
                case SOUTH -> box(0, 0, 0, 16, top, to);
                case NORTH -> box(0, 0, 16 - to, 16, top, 16);
                case EAST -> box(0, 0, 0, to, top, 16);
                default -> box(16 - to, 0, 0, 16, top, 16);
            });
        }
        return shape;
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return simpleCodec(WaterSlideBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING, SHAPE);
    }

    /** Which way the water flows where it comes in. */
    static Direction entry(BlockState state) {
        Direction facing = state.getValue(FACING);
        return switch (state.getValue(SHAPE)) {
            case LEFT -> facing.getClockWise();
            case RIGHT -> facing.getCounterClockWise();
            default -> facing;
        };
    }

    private static boolean flows(BlockState state, Direction way) {
        return state.getBlock() instanceof WaterSlideBlock && state.getValue(FACING) == way;
    }

    private static Shape shape(BlockGetter level, BlockPos pos, Direction facing) {
        BlockPos behind = pos.relative(facing, -1);
        return flows(level.getBlockState(behind.above()), facing) ? Shape.SLOPE : flows(level.getBlockState(behind), facing) ? Shape.FLAT
                : flows(level.getBlockState(pos.relative(facing.getCounterClockWise())), facing.getClockWise()) ? Shape.LEFT
                : flows(level.getBlockState(pos.relative(facing.getClockWise())), facing.getCounterClockWise()) ? Shape.RIGHT : Shape.FLAT;
    }

    /** Whether no other one brings water here. */
    private static boolean isStart(BlockGetter level, BlockPos pos, BlockState state) {
        BlockPos before = pos.relative(entry(state), -1);
        return !flows(level.getBlockState(state.getValue(SHAPE) == Shape.SLOPE ? before.above() : before), entry(state));
    }

    /** Whether somebody who comes out of one that faces that way can go on in this one, at the same height or below. */
    static boolean leadsOn(BlockState next, Direction way, boolean below) {
        return next.getBlock() instanceof WaterSlideBlock && next.getValue(SHAPE) == Shape.SLOPE == below && entry(next) == way;
    }

    /** A place in the channel, from 0 where the water comes in to 1. */
    static Vec3 place(BlockPos pos, BlockState state, double part) {
        Vec3 ahead = Vec3.atLowerCornerOf(state.getValue(FACING).getNormal()), in = Vec3.atLowerCornerOf(entry(state).getNormal()), middle = Vec3.atBottomCenterOf(pos).add(0, FLOOR, 0);
        return switch (state.getValue(SHAPE)) {
            case FLAT -> middle.add(ahead.scale(part - 0.5));
            case SLOPE -> middle.add(ahead.scale(part - 0.5)).add(0, 1 - part, 0);
            // around the inner corner
            case LEFT, RIGHT -> middle.add(ahead.scale(0.5 - 0.5 * Math.cos(part * Mth.HALF_PI))).add(in.scale(0.5 * Math.sin(part * Mth.HALF_PI) - 0.5));
        };
    }

    /** One that is placed below the end of another continues it. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Direction facing = Direction.Plane.HORIZONTAL.stream().filter(way -> flows(level.getBlockState(pos.relative(way, -1).above()), way)).findFirst().orElse(context.getHorizontalDirection());
        return defaultBlockState().setValue(FACING, facing).setValue(SHAPE, shape(level, pos, facing));
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction side, BlockState neighbour, LevelAccessor level, BlockPos pos, BlockPos neighbourPos) {
        return state.setValue(SHAPE, shape(level, pos, state.getValue(FACING)));
    }

    /** The one below its end is no neighbour. */
    private static void updateBelow(Level level, BlockPos pos, BlockState state) {
        BlockPos below = pos.relative(state.getValue(FACING)).below();
        BlockState next = level.getBlockState(below);
        if (next.getBlock() instanceof WaterSlideBlock) {
            level.setBlockAndUpdate(below, next.setValue(SHAPE, shape(level, below, next.getValue(FACING))));
        }
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        if (!oldState.is(this)) {
            updateBelow(level, pos, state);
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        super.onRemove(state, level, pos, newState, movedByPiston);
        if (!newState.is(this)) {
            updateBelow(level, pos, state);
        }
    }

    /** Where a slope would go on from the end of this slide, or null if that is too far. */
    @Nullable
    private static BlockPos belowEnd(Level level, BlockPos pos, BlockState state) {
        for (int i = 0; i < NEAR; i++) {
            Direction way = state.getValue(FACING);
            BlockPos ahead = pos.relative(way), below = ahead.below();
            if (!level.isLoaded(ahead)) {
                return null;
            }
            boolean on = leadsOn(level.getBlockState(ahead), way, false);
            if (!on && !leadsOn(level.getBlockState(below), way, true)) {
                return below;
            }
            pos = on ? ahead : below;
            state = level.getBlockState(pos);
        }
        return null;
    }

    /** Another one on top of it goes below the end of the slide instead, where one could hardly click. */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.is(ModItems.WATER_SLIDE.get()) && hit.getDirection() == Direction.UP) {
            BlockPos below = belowEnd(level, pos, state);
            if (below != null && player.canInteractWithBlock(below, 1) && level.getBlockState(below).canBeReplaced()) {
                ((BlockItem) stack.getItem()).place(new BlockPlaceContext(player, hand, stack, new BlockHitResult(below.getCenter(), Direction.UP, below, true)));
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty() || player.isPassenger()) {
            return InteractionResult.PASS;
        }
        if (level instanceof ServerLevel server) {
            slide(server, pos, player);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (level instanceof ServerLevel server && entity instanceof LivingEntity rider && !rider.isPassenger() && !rider.isVehicle() && !rider.isShiftKeyDown() && !rider.isSpectator()
                && pos.equals(rider.blockPosition()) && isStart(level, pos, state)) {
            slide(server, pos, rider);
        }
    }

    static void slide(ServerLevel level, BlockPos pos, LivingEntity rider) {
        SlideRide ride = new SlideRide(level, pos);
        level.addFreshEntity(ride);
        if (rider.startRiding(ride, true)) {
            level.playSound(null, pos, SoundEvents.PLAYER_SPLASH, SoundSource.BLOCKS, 0.4F, 1.3F);
        } else {
            ride.discard();
        }
    }

    /** It splashes where it ends. */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        Direction way = state.getValue(FACING);
        BlockPos next = pos.relative(way);
        if (!leadsOn(level.getBlockState(next), way, false) && !leadsOn(level.getBlockState(next.below()), way, true)) {
            Vec3 end = place(pos, state, 1), aside = Vec3.atLowerCornerOf(way.getClockWise().getNormal()).scale(0.7 * (random.nextDouble() - 0.5));
            level.addParticle(ParticleTypes.FALLING_WATER, end.x + aside.x, end.y, end.z + aside.z, 0, 0, 0);
        }
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Direction facing = state.getValue(FACING);
        return switch (state.getValue(SHAPE)) {
            case SLOPE -> SLOPES.get(facing);
            case FLAT -> Shapes.or(BOTTOM, WALLS.get(facing.getClockWise()), WALLS.get(facing.getCounterClockWise()));
            case LEFT, RIGHT -> Shapes.or(BOTTOM, WALLS.get(facing.getOpposite()), WALLS.get(entry(state)));
        };
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        Shape shape = state.getValue(SHAPE);
        return state.setValue(FACING, mirror.mirror(state.getValue(FACING))).setValue(SHAPE, mirror == Mirror.NONE ? shape : shape == Shape.LEFT ? Shape.RIGHT : shape == Shape.RIGHT ? Shape.LEFT : shape);
    }
}
