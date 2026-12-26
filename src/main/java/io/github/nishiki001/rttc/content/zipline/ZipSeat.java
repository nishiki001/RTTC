package io.github.nishiki001.rttc.content.zipline;

import io.github.nishiki001.rttc.machine.Carrier;
import io.github.nishiki001.rttc.network.BlockNetworks;
import io.github.nishiki001.rttc.registry.ModEntities;
import io.github.nishiki001.rttc.rope.RopeLine;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Slides down a rope with whoever holds on to it, and is gone when they are. Never saved. */
public class ZipSeat extends Carrier {
    /** Of the seat below the rope: hands up, feet in the air. */
    private static final double BELOW = 1.9;
    /** In blocks a tick. */
    private static final double SLOWEST = 0.3, FASTEST = 1.4, PULL = 0.06, DRAG = 0.98;
    private static final int RATTLE = 5;

    private BlockPos from = BlockPos.ZERO, to = BlockPos.ZERO;
    private double way, speed = SLOWEST;

    public ZipSeat(EntityType<?> type, Level level) {
        super(type, level);
    }

    ZipSeat(ServerLevel level, BlockPos from, BlockPos to) {
        this(ModEntities.ZIP_SEAT.get(), level);
        this.from = from;
        this.to = to;
        setPos(place(0));
    }

    private Vec3 place(double part) {
        return RopeLine.between(this.from, this.to).at(part).subtract(0, BELOW, 0);
    }

    @Override
    protected void carry(ServerLevel level, LivingEntity rider) {
        if (BlockNetworks.loadedChunk(level, this.to) == null || !(level.getBlockEntity(this.to) instanceof ZipPostBlockEntity post) || !post.leadsTo(this.from)) {
            letGo(rider); // somebody has taken the rope away
            return;
        }
        double length = RopeLine.between(this.from, this.to).length(), slope = (this.from.getY() - this.to.getY()) / length;
        this.speed = Mth.clamp(this.speed * DRAG + slope * PULL, SLOWEST, FASTEST);
        this.way += this.speed;
        if (this.way >= length - 1) { // the post is in the way
            BlockPos next = ZipPostBlock.lookedAlong(post, rider);
            if (next == null || next.equals(this.from) || next.getY() > this.to.getY()) {
                setPos(place(Math.max(0, length - 1) / length));
                letGo(rider);
                return;
            }
            this.from = this.to;
            this.to = next;
            this.way = 0;
            setPos(place(0));
            return;
        }
        Vec3 next = place(this.way / length), last = place(Math.max(1, this.way - this.speed) / length);
        // only the upper half: near the posts the feet may drag over the ground
        AABB body = new AABB(next.add(-0.2, 1.1, -0.2), next.add(0.2, 1.7, 0.2)).expandTowards(last.subtract(next)); // all the way, or thin walls would be skipped
        if (this.way > 1 && !level.noBlockCollision(this, body)) {
            letGo(rider);
            return;
        }
        setPos(next);
        rider.resetFallDistance();
        if (this.tickCount % RATTLE == 0) {
            level.playSound(null, this, SoundEvents.CHAIN_STEP, SoundSource.NEUTRAL, 0.5F, 0.8F + (float) this.speed);
        }
    }

    /** They arrive now, or are back at the start if something is in the way. */
    @Override
    protected void bringToSafety(Player rider) {
        boolean free = RopeLine.between(this.from, this.to).isFree(rider.level());
        for (BlockPos post : free ? List.of(this.to, this.from) : List.of(this.from)) {
            Vec3 top = Vec3.atBottomCenterOf(post.above());
            if (rider.level().noCollision(rider, rider.getDimensions(Pose.STANDING).makeBoundingBox(top))) {
                rider.moveTo(top);
                return;
            }
        }
    }

    /** Where they hang, or on top of the ground if that is higher. */
    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        Vec3 here = position();
        for (int up = 0; up <= 4; up++) {
            Vec3 place = here.add(0, up * 0.5, 0);
            if (level().noCollision(passenger, passenger.getDimensions(passenger.getPose()).makeBoundingBox(place))) {
                return place;
            }
        }
        return here.add(0, 2, 0);
    }
}
