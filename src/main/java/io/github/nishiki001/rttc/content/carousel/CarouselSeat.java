package io.github.nishiki001.rttc.content.carousel;

import io.github.nishiki001.rttc.machine.Carrier;
import io.github.nishiki001.rttc.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** On a horse of a carousel. Each game works out by itself where that is, so the ride is smooth, and turns the rider with it. */
public class CarouselSeat extends Carrier {
    private static final EntityDataAccessor<BlockPos> HOME = SynchedEntityData.defineId(CarouselSeat.class, EntityDataSerializers.BLOCK_POS);
    private static final EntityDataAccessor<Integer> HORSE = SynchedEntityData.defineId(CarouselSeat.class, EntityDataSerializers.INT);
    /** The feet of somebody who sits are drawn this much above where they really are. */
    private static final double LOWER = 0.6;
    private static final double OFF = CarouselBlockEntity.RADIUS + 0.4;

    private double angle = Double.NaN;
    private float turned;

    public CarouselSeat(EntityType<?> type, Level level) {
        super(type, level);
    }

    static CarouselSeat on(ServerLevel level, CarouselBlockEntity carousel, int horse, LivingEntity rider) {
        CarouselSeat seat = new CarouselSeat(ModEntities.CAROUSEL_SEAT.get(), level);
        seat.entityData.set(HOME, carousel.getBlockPos());
        seat.entityData.set(HORSE, horse);
        seat.follow(carousel);
        level.addFreshEntity(seat);
        rider.setYRot((float) Math.toDegrees(seat.angle) + horse * 360F / CarouselBlockEntity.HORSES); // where the horse looks
        rider.setYHeadRot(rider.getYRot());
        rider.startRiding(seat, true);
        return seat;
    }

    private void follow(CarouselBlockEntity carousel) {
        double now = carousel.angle();
        double moved = Double.isNaN(this.angle) ? 0 : Math.IEEEremainder(now - this.angle, 2 * Math.PI); // it starts from 0 again now and then
        this.turned = (float) Math.toDegrees(moved);
        this.angle = now;
        setPos(carousel.seat(now, this.entityData.get(HORSE)));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(HOME, BlockPos.ZERO).define(HORSE, 0);
    }

    @Override
    public void tick() {
        super.tick();
        if (!isRemoved() && level().getBlockEntity(this.entityData.get(HOME)) instanceof CarouselBlockEntity carousel) {
            follow(carousel);
        }
    }

    @Override
    protected void carry(ServerLevel level, LivingEntity rider) {
        if (!(level.getBlockEntity(this.entityData.get(HOME)) instanceof CarouselBlockEntity)) {
            letGo(rider);
        }
    }

    /** It knows better where it is. */
    @Override
    public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps) {}

    @Override
    public boolean shouldRiderSit() {
        return true;
    }

    @Override
    protected void positionRider(Entity passenger, MoveFunction move) {
        move.accept(passenger, getX(), getY() - LOWER, getZ());
        passenger.setYRot(passenger.getYRot() + this.turned);
        passenger.setYHeadRot(passenger.getYHeadRot() + this.turned);
    }

    /** Outside, on the side where they are, also if the ground is a step lower there. */
    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        Vec3 middle = Vec3.atBottomCenterOf(this.entityData.get(HOME)), out = position().subtract(middle).multiply(1, 0, 1).normalize();
        BlockPos beside = BlockPos.containing(middle.add(out.scale(OFF)));
        for (int down = 0; down <= 1; down++) {
            Vec3 place = DismountHelper.findSafeDismountLocation(passenger.getType(), level(), beside.below(down), false);
            if (place != null) {
                return place;
            }
        }
        return middle.add(out.scale(CarouselBlockEntity.RING));
    }

    @Override
    protected void bringToSafety(Player rider) {
        rider.moveTo(getDismountLocationForPassenger(rider));
    }
}
