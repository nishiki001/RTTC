package io.github.nishiki001.rttc.content.carousel;

import io.github.nishiki001.rttc.kinetic.KineticMachine;
import io.github.nishiki001.rttc.kinetic.KineticPart;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** The server says when it speeds up or slows down; how far it has turned follows from that and the time, for everybody. */
public class CarouselBlockEntity extends BlockEntity implements KineticMachine {
    public static final int HORSES = 6, POWER = 50;
    /** Of the whole thing and of the ring of horses, in blocks from the middle, and its height. */
    public static final int RADIUS = 3, HEIGHT = 5;
    public static final double RING = 2.2;
    /** Of a horse's back. */
    private static final double BACK = 1.05, BOB = 0.2;
    /** In radians: a rider sits behind the pole, not in it. */
    private static final double BEHIND = 0.4 / RING;
    /** In radians a tick: once around in 8 seconds. Ticks until it is as fast as that. */
    private static final double FAST = Mth.TWO_PI / 160;
    private static final int RAMP = 60;
    private static final int LOOK = 40;

    private final CarouselSeat[] seats = new CarouselSeat[HORSES];
    private boolean blocked;
    /** Its angle and speed when it last changed, when that was, and whether it goes. */
    private double angle, speed;
    private long since;
    private boolean goes;
    /** On the client: its own even clock, and the angles of the last three ticks. */
    private double clock;
    private final double[] shown = new double[3];

    public CarouselBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CAROUSEL.get(), pos, state);
    }

    @Override
    public int demand() {
        return this.blocked ? 0 : POWER;
    }

    @Nullable
    @Override
    public Component problem() {
        return this.blocked ? Component.translatable("message.rttc.carousel.blocked") : null;
    }

    private double angleAt(double time) {
        double gone = Math.max(0, time - this.since), end = this.goes ? FAST : 0, ramp = Math.min(gone, RAMP);
        return this.angle + this.speed * ramp + (end - this.speed) * ramp * ramp / (2 * RAMP) + end * (gone - ramp);
    }

    private double speedAt(double time) {
        return Mth.lerp(Mth.clamp((time - this.since) / RAMP, 0, 1), this.speed, this.goes ? FAST : 0);
    }

    /** In radians. For a seat, in its tick. */
    double angle() {
        return this.level.isClientSide ? this.shown[2] : angleAt(this.level.getGameTime());
    }

    /** For the renderer. As late as those who ride on it, whose tick comes before the one of this. */
    public double shownAngle(float partialTick) {
        return Mth.lerp(partialTick, this.shown[0], this.shown[1]);
    }

    /** How high a horse is just then, from its middle. */
    public static double bob(double angle, int horse) {
        return BOB * Math.sin(5 * angle + horse * 2.4);
    }

    /** Where somebody sits on a horse. */
    Vec3 seat(double angle, int horse) {
        double at = angle + horse * Mth.TWO_PI / HORSES - BEHIND;
        return Vec3.atBottomCenterOf(this.worldPosition).add(Math.cos(at) * RING, BACK + bob(angle, horse), Math.sin(at) * RING);
    }

    public void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        long now = level.getGameTime();
        if ((now + this.worldPosition.hashCode()) % LOOK == 0) {
            this.blocked = !isFree(level);
        }
        boolean on = !this.blocked && getBlockState().getValue(KineticPart.TURNING);
        if (on != this.goes) {
            this.angle = angleAt(now) % Mth.TWO_PI;
            this.speed = speedAt(now);
            this.since = now;
            this.goes = on;
            setChanged();
            level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
        if (on && now % Waltz.STEP == 0 && isRidden()) {
            Waltz.play(level, Vec3.atCenterOf(this.worldPosition), (int) (now / Waltz.STEP % Waltz.LENGTH));
        }
    }

    public void clientTick() {
        long now = this.level.getGameTime();
        this.clock = Math.abs(now - this.clock) > RAMP ? now : this.clock + 1 + (now - this.clock - 1) * 0.05; // the level's own jumps now and then
        this.shown[0] = this.shown[1];
        this.shown[1] = this.shown[2];
        this.shown[2] = angleAt(this.clock);
    }

    /** Nothing but its post. */
    private boolean isFree(ServerLevel level) {
        AABB all = new AABB(this.worldPosition).inflate(RADIUS, 0, RADIUS).expandTowards(0, HEIGHT - 1, 0).deflate(0.01);
        double west = this.worldPosition.getX(), north = this.worldPosition.getZ();
        return level.noBlockCollision(null, all.setMaxX(west)) && level.noBlockCollision(null, all.setMinX(west + 1))
                && level.noBlockCollision(null, all.setMaxZ(north)) && level.noBlockCollision(null, all.setMinZ(north + 1));
    }

    private boolean isRidden() {
        for (CarouselSeat seat : this.seats) {
            if (seat != null && !seat.isRemoved()) {
                return true;
            }
        }
        return false;
    }

    /** Returns whether there was a free horse. */
    boolean take(LivingEntity rider) {
        int nearest = -1;
        double distance = Double.MAX_VALUE;
        for (int horse = 0; horse < HORSES; horse++) {
            double far = seat(angle(), horse).distanceToSqr(rider.position());
            if ((this.seats[horse] == null || this.seats[horse].isRemoved()) && far < distance) {
                nearest = horse;
                distance = far;
            }
        }
        if (nearest < 0) {
            return false;
        }
        this.seats[nearest] = CarouselSeat.on((ServerLevel) this.level, this, nearest, rider);
        return true;
    }

    private CompoundTag motion() {
        CompoundTag tag = new CompoundTag();
        tag.putDouble("angle", this.angle);
        tag.putDouble("speed", this.speed);
        tag.putLong("since", this.since);
        tag.putBoolean("goes", this.goes);
        return tag;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.merge(motion());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.angle = tag.getDouble("angle");
        this.speed = tag.getDouble("speed");
        this.since = tag.getLong("since");
        this.goes = tag.getBoolean("goes");
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return motion();
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
