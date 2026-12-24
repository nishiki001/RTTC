package io.github.nishiki001.rttc.content.rail;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.kinetic.KineticNetworks;
import io.github.nishiki001.rttc.kinetic.KineticPart;
import io.github.nishiki001.rttc.kinetic.KineticStatus;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** A rail with a chain that pulls carts uphill, as fast as its shaft turns, and never lets them roll back. Level ones only pass the power on. */
public class ChainLiftRailBlock extends StraightRailBlock implements KineticPart {
    /** In Nm, for each rail. */
    public static final int POWER = 20;
    /** Blocks a tick at 1 rad/s: 2 a second. */
    private static final double SPEED_PER_RAD = 0.1;
    /** What vanilla takes from a cart's speed on a slope in water. */
    private static final double IN_WATER = 0.2;
    private static final int CLICK = 6;

    public ChainLiftRailBlock(Properties properties) {
        super(NORMAL, properties);
        registerDefaultState(defaultBlockState().setValue(TURNING, false).setValue(SPEED, 1));
    }

    @Override
    protected MapCodec<? extends BaseRailBlock> codec() {
        return simpleCodec(ChainLiftRailBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(TURNING, SPEED);
    }

    @Override
    public boolean connects(BlockState state, Direction side) {
        return side != Direction.UP;
    }

    @Override
    public int load() {
        return POWER;
    }

    /** Where a rail climbs to, or null if it is level. */
    private static Direction uphill(BlockState state) {
        return switch (state.getValue(SHAPE)) {
            case ASCENDING_NORTH -> Direction.NORTH;
            case ASCENDING_EAST -> Direction.EAST;
            case ASCENDING_SOUTH -> Direction.SOUTH;
            case ASCENDING_WEST -> Direction.WEST;
            default -> null;
        };
    }

    /** The next rails of the track where it goes up or down. */
    @Override
    public List<BlockPos> farParts(BlockPos pos, BlockState state, Function<BlockPos, BlockState> loaded) {
        List<BlockPos> parts = new ArrayList<>(2);
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (Rails.leads(state.getValue(SHAPE), side)) {
                boolean climbs = uphill(state) == side;
                BlockPos next = climbs ? pos.relative(side).above() : pos.relative(side).below();
                BlockState there = loaded.apply(next);
                if (there == null || there.is(this) && Rails.leads(there.getValue(SHAPE), side.getOpposite()) && (uphill(there) == side.getOpposite()) != climbs) {
                    parts.add(next);
                }
            }
        }
        return parts;
    }

    @Override
    public boolean linksLike(BlockState state, BlockState other) {
        return state.getValue(SHAPE) == other.getValue(SHAPE);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        KineticNetworks.onPlace(state, level, pos, oldState);
        super.onPlace(state, level, pos, oldState, movedByPiston);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        KineticNetworks.onRemove(level, pos, newState);
        if (!newState.is(this) || !linksLike(state, newState)) { // not every time that the chain starts or stops
            super.onRemove(state, level, pos, newState, movedByPiston);
        }
    }

    @Override
    public void onMinecartPass(BlockState state, Level level, BlockPos pos, AbstractMinecart cart) {
        Direction uphill = uphill(state);
        if (level.isClientSide || uphill == null) {
            return;
        }
        Vec3 motion = cart.getDeltaMovement();
        double now = motion.x * uphill.getStepX() + motion.z * uphill.getStepZ();
        // standing still: just as much as the slope will take from it in the next tick
        double least = state.getValue(TURNING) ? SPEED_PER_RAD * state.getValue(SPEED) : cart.getSlopeAdjustment() * (cart.isInWater() ? IN_WATER : 1);
        if (now < least) {
            cart.setDeltaMovement(uphill.getStepX() * least, motion.y, uphill.getStepZ() * least);
            if (state.getValue(TURNING) && cart.tickCount % CLICK == 0) {
                level.playSound(null, cart, SoundEvents.CHAIN_STEP, SoundSource.NEUTRAL, 0.5F, 1.4F);
            }
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return KineticStatus.use(level, pos, player);
    }
}
