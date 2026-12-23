package io.github.nishiki001.rttc.content.moon;

import io.github.nishiki001.rttc.machine.Carrier;
import io.github.nishiki001.rttc.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Takes one player along inside the rocket until it is out of sight, and then to the moon. Each seat is its own entity. */
public class RocketSeat extends Carrier {
    /** Known to the client as well, which works out by itself how high the rocket is. */
    private static final EntityDataAccessor<BlockPos> CONTROL = SynchedEntityData.defineId(RocketSeat.class, EntityDataSerializers.BLOCK_POS);
    /** The client moves entities before its clock, and draws them between their last two places; the rocket is drawn ahead of the clock. */
    private static final float AHEAD = 2;

    private int seat;

    public RocketSeat(EntityType<?> type, Level level) {
        super(type, level);
    }

    RocketSeat(ServerLevel level, BlockPos control, BlockPos pad, Direction facing, Rocket rocket, int seat) {
        this(ModEntities.ROCKET_SEAT.get(), level);
        this.entityData.set(CONTROL, control);
        this.seat = seat;
        Direction side = facing.getClockWise();
        double offset = rocket.seatOffset(seat), back = rocket.seatBack(seat);
        setPos(Vec3.atBottomCenterOf(pad.above()).add(side.getStepX() * offset - facing.getStepX() * back, rocket.cabin(), side.getStepZ() * offset - facing.getStepZ() * back));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(CONTROL, BlockPos.ZERO);
    }

    private BlockPos control() {
        return this.entityData.get(CONTROL);
    }

    boolean belongsTo(BlockPos control) {
        return control().equals(control);
    }

    int seat() {
        return this.seat;
    }

    /** Positions from the server come too late at this speed: the rider would hang below the rocket. */
    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide && level().getBlockEntity(control()) instanceof MissionControlBlockEntity mission && mission.phase() == MissionControlBlockEntity.Phase.RISING) {
            rise(mission, AHEAD);
        }
    }

    private void rise(MissionControlBlockEntity mission, float ahead) {
        setPos(getX(), control().getY() + 1 + mission.rocket().cabin() + mission.height(ahead), getZ());
    }

    @Override
    protected void carry(ServerLevel level, LivingEntity rider) {
        if (rider.isAlive() && level.getBlockEntity(control()) instanceof MissionControlBlockEntity mission) {
            switch (mission.phase()) {
                case COUNTDOWN -> {
                    return;
                }
                case RISING -> {
                    rise(mission, 0);
                    return;
                }
                case AWAY, LANDING -> {
                    if (rider instanceof ServerPlayer player && Moon.land(player, mission)) {
                        discard();
                        return;
                    }
                }
                default -> {}
            }
        }
        letGo(rider);
    }

    /** Also for somebody who climbs out on the way: back to where it began. */
    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity rider) {
        return level() instanceof ServerLevel level ? Moon.spot(level, control()) : super.getDismountLocationForPassenger(rider);
    }

    @Override
    protected void bringToSafety(Player rider) {
        rider.moveTo(getDismountLocationForPassenger(rider));
    }

    @Override
    public boolean shouldRiderSit() {
        return true;
    }
}
