package io.github.nishiki001.rttc.content.belt;

import io.github.nishiki001.rttc.kinetic.KineticBlock;
import io.github.nishiki001.rttc.kinetic.KineticNetworks;
import java.util.List;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * Moves whatever lies or stands on it, and puts items into the inventory at its end. Belts pass the power of a shaft on to each other.
 * There is no block entity: the things on it are ordinary entities, which call {@link #entityInside} on both sides.
 */
public class ConveyorBeltBlock extends KineticBlock {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    /** In Nm, for each belt. */
    public static final int POWER = 10;
    private static final double HEIGHT = 0.5;
    /** Blocks a tick at 1 rad/s: 1 a second. */
    static final double SPEED_PER_RAD = 0.05;
    /** What a tick leaves of the speed of something on the ground, besides the ground's own friction. */
    private static final double DRAG = 0.91, ITEM_DRAG = 0.98;
    private static final int INSERT_INTERVAL = 4;
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 16 * HEIGHT, 16);

    public ConveyorBeltBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(SPEED, 1));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING, SPEED);
    }

    @Override
    public boolean connects(BlockState state, Direction side) {
        return side != Direction.UP;
    }

    @Override
    public int load() {
        return POWER;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!state.getValue(TURNING) || !pos.equals(entity.blockPosition()) || !entity.onGround() || entity.isShiftKeyDown() || entity.isPassenger()) {
            return; // on two belts at once, only the one under its middle counts
        }
        Direction ahead = state.getValue(FACING);
        double speed = SPEED_PER_RAD * state.getValue(SPEED);
        Vec3 fromMiddle = entity.position().subtract(Vec3.atBottomCenterOf(pos));
        Vec3 now = entity.getDeltaMovement();
        if (!(entity instanceof ItemEntity item)) {
            push(level, pos.below(), ahead, speed, entity);
            return;
        }
        double kept = kept(level, pos.below(), entity) * ITEM_DRAG;
        double toMiddleX = Mth.clamp(-fromMiddle.x, -speed, speed) * Math.abs(ahead.getStepZ()), toMiddleZ = Mth.clamp(-fromMiddle.z, -speed, speed) * Math.abs(ahead.getStepX());
        item.setDeltaMovement((ahead.getStepX() * speed + toMiddleX) / kept, now.y, (ahead.getStepZ() * speed + toMiddleZ) / kept);
        boolean atEnd = fromMiddle.x * ahead.getStepX() + fromMiddle.z * ahead.getStepZ() > 0.2;
        if (atEnd && level instanceof ServerLevel server && (item.tickCount + item.getId()) % INSERT_INTERVAL == 0) {
            insert(server, pos.relative(ahead), ahead.getOpposite(), item);
        }
    }

    /** What the ground leaves of an entity's speed in a tick. On something as low as a belt, vanilla uses what is under it. */
    private static double kept(Level level, BlockPos ground, Entity entity) {
        BlockState below = level.getBlockState(ground);
        return below.getFriction(level, ground, entity) * below.getBlock().getSpeedFactor();
    }

    /** Whoever stands still on it gets this fast, in blocks a tick. */
    static void push(Level level, BlockPos ground, Direction ahead, double speed, Entity entity) {
        double push = speed / (kept(level, ground, entity) * DRAG) - speed;
        entity.setDeltaMovement(entity.getDeltaMovement().add(ahead.getStepX() * push, 0, ahead.getStepZ() * push));
    }

    /** The end of the slope that runs down to it. */
    @Override
    public List<BlockPos> farParts(BlockPos pos, BlockState state, Function<BlockPos, BlockState> loaded) {
        Direction uphill = state.getValue(FACING).getOpposite();
        BlockPos slope = InclinedBeltBlock.above(pos, uphill);
        BlockState there = loaded.apply(slope);
        return there == null || there.getBlock() instanceof InclinedBeltBlock && there.getValue(InclinedBeltBlock.FACING) == uphill ? List.of(slope) : List.of();
    }

    @Override
    public boolean linksLike(BlockState state, BlockState other) {
        return state.getValue(FACING) == other.getValue(FACING);
    }

    /** Returns whether there is an inventory at all. */
    static boolean insert(ServerLevel level, BlockPos pos, Direction side, ItemEntity item) {
        IItemHandler inventory = KineticNetworks.loadedChunk(level, pos) == null ? null : level.getCapability(Capabilities.ItemHandler.BLOCK, pos, side);
        if (inventory == null || item.isRemoved()) {
            return false;
        }
        ItemStack stack = item.getItem(), rest = ItemHandlerHelper.insertItemStacked(inventory, stack.copy(), false);
        if (rest.isEmpty()) {
            item.discard();
        } else if (rest.getCount() != stack.getCount()) {
            item.setItem(rest);
        }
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
