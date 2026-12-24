package io.github.nishiki001.rttc.machine;

import javax.annotation.Nullable;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** Nothing one can see: it takes a rider along a way that the server knows, and is gone when they get off. It is never saved. */
public abstract class Carrier extends Entity {
    private Vec3 target = Vec3.ZERO;
    private int lerpSteps;
    /** Who has just been thrown off. Vanilla puts a player who gets off in place at the end of that tick, which stops them, so their game hears of the push in the next one. */
    @Nullable
    private LivingEntity thrown;
    private Vec3 push = Vec3.ZERO;

    protected Carrier(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    /** Every tick on the server. */
    protected abstract void carry(ServerLevel level, LivingEntity rider);

    /** The rider logs out and has been let go. When they come back there is no carrier any more, so they must be somewhere safe now. */
    protected abstract void bringToSafety(Player rider);

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel level)) {
            if (this.lerpSteps > 0) {
                setPos(position().lerp(this.target, 1.0 / this.lerpSteps--));
            }
        } else {
            if (this.thrown != null) {
                this.thrown.setDeltaMovement(this.push);
                this.thrown.hurtMarked = true;
                this.thrown = null;
            }
            serverTick(level);
        }
    }

    protected void serverTick(ServerLevel level) {
        if (getFirstPassenger() instanceof LivingEntity rider) {
            carry(level, rider);
        } else {
            discard();
        }
    }

    /** Before the player is saved. */
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity().getVehicle() instanceof Carrier carrier) {
            carrier.release(event.getEntity());
            carrier.bringToSafety(event.getEntity());
        }
    }

    /** The carrier is gone before it could tell the rider's own game where they got off, so that happens here. */
    protected final void letGo(LivingEntity rider) {
        release(rider);
        if (rider instanceof ServerPlayer player) {
            player.connection.teleport(player.getX(), player.getY(), player.getZ(), player.getYRot(), player.getXRot());
        }
    }

    /** They get off and fly on. It must still be there in the next tick. */
    protected final void throwOff(LivingEntity rider, Vec3 push) {
        rider.stopRiding();
        rider.resetFallDistance();
        rider.setDeltaMovement(push);
        this.thrown = rider;
        this.push = push;
    }

    protected void release(LivingEntity rider) {
        rider.stopRiding();
        rider.resetFallDistance();
        discard();
    }

    @Override
    public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps) {
        this.target = new Vec3(x, y, z);
        this.lerpSteps = steps;
    }

    @Override
    public boolean shouldRiderSit() {
        return false;
    }

    @Override
    protected void positionRider(Entity passenger, MoveFunction move) {
        move.accept(passenger, getX(), getY(), getZ());
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {}

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {}

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {}
}
