package io.github.nishiki001.rttc.content.tube;

import javax.annotation.Nullable;
import io.github.nishiki001.rttc.machine.Carrier;
import io.github.nishiki001.rttc.network.BlockNetworks;
import io.github.nishiki001.rttc.registry.ModEntities;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;

/** Takes somebody through the tubes, from the middle of one to the middle of the next. Where they part, it goes where the rider looks. */
public class TubeRide extends Carrier {
    /** In blocks a tick. */
    static final double SPEED = 0.6;
    /** So many tubes far the air carries somebody, and one that goes up counts as so many. For high up there is the lift. */
    static final int AIR = 64, CLIMB = 4;
    /** From the middle of a tube down to somebody who lies in it. */
    private static final double BELOW = 0.3;
    private static final double POP = 0.5;

    /** Where the rider got in, and what came last. */
    private BlockPos start = BlockPos.ZERO, last = BlockPos.ZERO;
    private Direction startWay = Direction.NORTH, way = Direction.NORTH;
    /** From the last one to the next. */
    private double part;
    private int spent;

    public TubeRide(EntityType<?> type, Level level) {
        super(type, level);
    }

    TubeRide(ServerLevel level, BlockPos start, Direction way) {
        this(ModEntities.TUBE_RIDE.get(), level);
        this.start = start;
        this.last = start;
        this.startWay = way;
        this.way = way;
        setPos(place());
    }

    private Vec3 place() {
        return Vec3.atCenterOf(this.last).add(Vec3.atLowerCornerOf(this.way.getNormal()).scale(this.part)).subtract(0, BELOW, 0);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide && getFirstPassenger() instanceof Player rider) {
            rider.setForcedPose(Pose.SWIMMING); // each player works out their own
        }
    }

    @Override
    protected void addPassenger(Entity passenger) {
        super.addPassenger(passenger);
        if (passenger instanceof Player rider) {
            rider.setForcedPose(Pose.SWIMMING);
        }
    }

    @Override
    protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        if (passenger instanceof Player rider) {
            rider.setForcedPose(null);
        }
    }

    @Override
    protected void carry(ServerLevel level, LivingEntity rider) {
        BlockPos next = this.last.relative(this.way);
        LevelChunk chunk = BlockNetworks.loadedChunk(level, next);
        if (chunk == null) {
            return; // it will come
        }
        BlockState state = chunk.getBlockState(next);
        if (!(state.getBlock() instanceof PassengerTubeBlock)) {
            letGo(rider); // somebody has broken it
            return;
        }
        this.part += SPEED;
        if (this.part >= 1) {
            this.part -= 1;
            this.last = next;
            this.spent += this.way == Direction.UP ? CLIMB : 1;
            Direction back = this.way.getOpposite();
            Vec3 look = rider.getLookAngle();
            List<Direction> ways = PassengerTubeBlock.ways(state).stream().filter(side -> side != back).toList();
            if (ways.isEmpty()) {
                leave(level, rider);
                return;
            }
            if (this.spent >= AIR) {
                fallBack(level, rider);
                return;
            }
            this.way = ways.stream().max(Comparator.comparingDouble(side -> look.dot(Vec3.atLowerCornerOf(side.getNormal())))).orElseThrow();
        }
        setPos(place());
        rider.resetFallDistance();
    }

    /** Out of the open end, with a little push. */
    private void leave(ServerLevel level, LivingEntity rider) {
        this.part = 0;
        setPos(place()); // where they get out depends on it
        letGo(rider);
        rider.setDeltaMovement(Vec3.atLowerCornerOf(this.way.getNormal()).scale(POP));
        rider.hurtMarked = true;
        level.playSound(null, this.last, SoundEvents.WIND_CHARGE_BURST.value(), SoundSource.BLOCKS, 0.6F, 1.3F);
    }

    /** The air is used up: out at the entrance. */
    private void fallBack(ServerLevel level, LivingEntity rider) {
        this.last = this.start;
        this.way = this.startWay.getOpposite();
        this.part = 0;
        setPos(place());
        letGo(rider);
        if (rider instanceof Player player) {
            player.displayClientMessage(Component.translatable("message.rttc.passenger_tube.too_far"), true);
        }
        level.playSound(null, this.start, SoundEvents.WIND_CHARGE_BURST.value(), SoundSource.BLOCKS, 0.6F, 0.6F);
    }

    /** Out of a tube that ends that way, or back at the entrance if it is walled in, or at worst inside the glass, where nobody suffocates. */
    private Vec3 outside(LivingEntity rider, BlockPos tube, Direction way) {
        Vec3 place = free(rider, tube, way);
        place = place != null ? place : free(rider, this.start, this.startWay.getOpposite());
        return place != null ? place : Vec3.atBottomCenterOf(tube);
    }

    /** Room for somebody who stands: in front of it, or beside it, or on top of it. */
    @Nullable
    private Vec3 free(LivingEntity rider, BlockPos tube, Direction way) {
        if (!level().isLoaded(tube)) {
            return null;
        }
        BlockPos front = tube.relative(way);
        for (BlockPos pos : List.of(front, front.below(), front.relative(way), tube.north(), tube.east(), tube.south(), tube.west(), tube.above(), tube.below(2))) {
            Vec3 place = Vec3.atBottomCenterOf(pos);
            if (isFree(rider, place)) {
                return place;
            }
        }
        return null;
    }

    private boolean isFree(LivingEntity rider, Vec3 place) {
        return level().noCollision(rider, rider.getDimensions(Pose.STANDING).makeBoundingBox(place));
    }

    /** Somebody who sneaks gets out where they are. */
    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        return outside(passenger, BlockPos.containing(position().add(0, BELOW, 0)), this.way);
    }

    @Override
    protected void bringToSafety(Player rider) {
        rider.moveTo(outside(rider, this.start, this.startWay.getOpposite()));
    }
}
