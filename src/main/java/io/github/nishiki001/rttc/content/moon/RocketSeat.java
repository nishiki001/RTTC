package io.github.nishiki001.rttc.content.moon;

import io.github.nishiki001.rttc.machine.Carrier;
import io.github.nishiki001.rttc.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Takes one player along inside the rocket until it is out of sight, and then to the moon. */
public class RocketSeat extends Carrier {
    /** Behind the window. */
    private static final double CABIN = 2;
    private BlockPos control = BlockPos.ZERO;

    public RocketSeat(EntityType<?> type, Level level) {
        super(type, level);
    }

    RocketSeat(ServerLevel level, BlockPos control, BlockPos pad) {
        this(ModEntities.ROCKET_SEAT.get(), level);
        this.control = control;
        setPos(Vec3.atBottomCenterOf(pad.above()).add(0, CABIN, 0));
    }

    @Override
    protected void carry(ServerLevel level, LivingEntity rider) {
        if (rider.isAlive() && level.getBlockEntity(this.control) instanceof MissionControlBlockEntity mission) {
            switch (mission.phase()) {
                case COUNTDOWN -> {
                    return;
                }
                case RISING -> {
                    setPos(getX(), this.control.getY() + 1 + CABIN + mission.height(0), getZ());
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
        return level() instanceof ServerLevel level ? Moon.spot(level, this.control) : super.getDismountLocationForPassenger(rider);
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
