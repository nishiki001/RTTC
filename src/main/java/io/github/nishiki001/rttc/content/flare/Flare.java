package io.github.nishiki001.rttc.content.flare;

import io.github.nishiki001.rttc.registry.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Shoots up, and then sinks slowly while it burns. Only the server moves it. */
public class Flare extends Entity {
    /** In ticks. */
    static final int CLIMB = 25, BURN = 800;
    private static final double SPEED = 3, CLIMB_DRAG = 0.94, BURN_DRAG = 0.8, SINK = 0.03;
    private static final EntityDataAccessor<Integer> COLOUR = SynchedEntityData.defineId(Flare.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> BURNING = SynchedEntityData.defineId(Flare.class, EntityDataSerializers.BOOLEAN);

    /** Since it was shot, or since it began to burn. */
    private int time;

    public Flare(EntityType<?> type, Level level) {
        super(type, level);
        this.noCulling = true; // it looks much larger than it is
    }

    /** direction is as long as 1. */
    public static void shoot(ServerLevel level, Vec3 from, Vec3 direction, int colour, SoundSource source) {
        Flare flare = new Flare(ModEntities.FLARE.get(), level);
        flare.setPos(from);
        flare.setDeltaMovement(direction.scale(SPEED));
        flare.entityData.set(COLOUR, colour);
        level.addFreshEntity(flare);
        level.playSound(null, from.x, from.y, from.z, SoundEvents.FIREWORK_ROCKET_LAUNCH, source, 2, 0.8F);
    }

    /** RGB. */
    public int colour() {
        return this.entityData.get(COLOUR);
    }

    public boolean isBurning() {
        return this.entityData.get(BURNING);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            if (!isBurning()) { // later it would only hide the light
                level().addAlwaysVisibleParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, true, getX(), getY(), getZ(), 0, 0.01, 0);
            }
            return;
        }
        this.time++;
        if (!isBurning()) {
            setDeltaMovement(getDeltaMovement().scale(CLIMB_DRAG));
        } else {
            setDeltaMovement(getDeltaMovement().multiply(BURN_DRAG, 0, BURN_DRAG).add(0, Math.max(-SINK, getDeltaMovement().y * BURN_DRAG - SINK), 0));
        }
        move(MoverType.SELF, getDeltaMovement());
        if (!isBurning() && (this.time >= CLIMB || this.horizontalCollision || this.verticalCollision)) {
            this.entityData.set(BURNING, true);
            this.time = 0;
            level().playSound(null, this, SoundEvents.FIREWORK_ROCKET_TWINKLE_FAR, SoundSource.PLAYERS, 6, 0.7F);
        } else if (isBurning() && (this.time >= BURN || onGround()) || isInWater() || getY() < level().getMinBuildHeight()) {
            discard();
        }
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return true;
    }

    @Override
    public boolean isAttackable() {
        return false;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(COLOUR, FlareItem.RED).define(BURNING, false);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.entityData.set(COLOUR, tag.getInt("colour"));
        this.entityData.set(BURNING, tag.getBoolean("burning"));
        this.time = tag.getInt("time");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("colour", colour());
        tag.putBoolean("burning", isBurning());
        tag.putInt("time", this.time);
    }
}
