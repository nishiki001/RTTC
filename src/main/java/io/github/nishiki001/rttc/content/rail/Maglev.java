package io.github.nishiki001.rttc.content.rail;

import io.github.nishiki001.rttc.network.BlockNetworks;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * What a train glides over Maglev Rails, on top of what its wheels do: a cart of vanilla's can't go further than one rail in a tick. Only on level,
 * straight track whose every rail it has looked at, so that it is slow again where that ends. It charges at the feeders below the track.
 */
final class Maglev {
    /** Blocks a tick, together with the wheels: 40 a second. */
    static final double MOST = 2;
    /** How far one charge lasts, in blocks, and what each costs in J. */
    static final int RANGE = 256, JOULES = 2000;
    private static final double ACCELERATION = 0.02, BRAKE = 0.05;
    /** How far ahead it looks, enough to stop from full speed, and how many rails it looks at in a tick. */
    private static final int AHEAD = 48, LOOK = 5;
    private static final double SPARKS = 0.3;
    private static final int HUM_INTERVAL = 40;

    private double glide, charge;
    /** The last rail that it knows is good, on this side of the train. */
    @Nullable
    private BlockPos end;
    private Direction side = Direction.NORTH;

    double glide() {
        return this.glide;
    }

    void stop() {
        this.glide = 0;
        this.end = null;
    }

    /** After the wheels have moved the first cart. Returns how much further it may be put along the rails. */
    double move(List<AbstractMinecart> carts, Vec3 ahead, double speed, boolean driven) {
        AbstractMinecart first = carts.getFirst();
        ServerLevel level = (ServerLevel) first.level();
        BlockPos pos = first.getCurrentRailPosition();
        Direction side = Direction.getNearest(ahead.x, 0, ahead.z);
        if (!isGood(level, pos, side)) {
            stop();
            return 0;
        }
        if (this.end == null || this.side != side || this.end.getY() != pos.getY() || left(first) < 0) {
            this.end = pos;
            this.side = side;
        }
        charge(level, pos);
        for (int i = 0; i < LOOK && this.end.distManhattan(pos) < AHEAD && isGood(level, this.end.relative(side), side); i++) {
            this.end = this.end.relative(side);
        }
        // braking from a glide g takes g / BRAKE ticks, in which the wheels go on
        double most = Math.min(MOST - speed, Math.sqrt(speed * speed + 2 * BRAKE * Math.max(0, left(first) - speed)) - speed);
        double wanted = driven && this.charge > 0 ? this.glide + ACCELERATION : this.glide - BRAKE;
        this.glide = Math.max(0, Math.min(wanted, most));
        double far = Math.min(this.glide, Math.max(0, left(first)));
        if (far <= 0) {
            return 0;
        }
        for (int i = 1; i <= Math.ceil(far); i++) { // somebody may have taken one away since
            if (!isGood(level, pos.relative(side, i), side)) {
                stop();
                return 0;
            }
            charge(level, pos.relative(side, i));
        }
        AABB sweep = first.getBoundingBox().expandTowards(side.getStepX() * (far + 1), 0, side.getStepZ() * (far + 1));
        if (!level.getEntitiesOfClass(AbstractMinecart.class, sweep, cart -> !carts.contains(cart)).isEmpty()) {
            stop();
            return 0;
        }
        this.charge = Math.max(0, this.charge - far);
        show(level, first);
        return far;
    }

    /** From the first cart to the middle of the last good rail. */
    private double left(AbstractMinecart first) {
        Vec3 way = Vec3.atBottomCenterOf(this.end).subtract(first.position());
        return way.x * this.side.getStepX() + way.z * this.side.getStepZ();
    }

    private static boolean isGood(ServerLevel level, BlockPos pos, Direction side) {
        LevelChunk chunk = BlockNetworks.loadedChunk(level, pos);
        BlockState state = chunk == null ? null : chunk.getBlockState(pos);
        return state != null && state.is(ModBlocks.MAGLEV_RAIL) && state.getValue(StraightRailBlock.SHAPE) == (side.getAxis() == Direction.Axis.X ? RailShape.EAST_WEST : RailShape.NORTH_SOUTH);
    }

    private void charge(ServerLevel level, BlockPos rail) {
        if (this.charge < RANGE - 1 && level.getBlockState(rail.below()).is(ModBlocks.MAGLEV_FEEDER) && level.getBlockEntity(rail.below()) instanceof MaglevFeederBlockEntity feeder) {
            this.charge += feeder.take((RANGE - this.charge) * JOULES) / JOULES;
        }
    }

    private void show(ServerLevel level, AbstractMinecart first) {
        if (this.glide > SPARKS) {
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, first.getX(), first.getY() + 0.1, first.getZ(), 2, 0.4, 0, 0.4, 0.05);
            if (first.tickCount % HUM_INTERVAL == 0) {
                level.playSound(null, first, SoundEvents.BEACON_AMBIENT, SoundSource.NEUTRAL, 1.5F, 1.6F);
            }
        }
    }
}
