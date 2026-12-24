package io.github.nishiki001.rttc.content.road;

import io.github.nishiki001.rttc.machine.Flyer;
import io.github.nishiki001.rttc.mixin.LivingEntityAccessor;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.Comparator;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;

/** Stays where it is in the air, and lifts animals and vehicles on a hook. What hangs there is a passenger like any other, so it is saved and seen by everybody without further ado. */
public class Helicopter extends RoadCar implements Flyer {
    public static final float WIDTH = 2.2F, HEIGHT = 2.2F;
    /** Blocks a tick: 15 a second. */
    static final double FAST = 0.75;
    private static final double BACKWARDS = 0.3, CLIMB = 0.3, LOADED = 0.6;
    /** The most that its motion changes in a tick, and how fast it comes down without the engine. */
    private static final double PUSH = 0.025, SINKS = 0.25;
    private static final float TURN = 3, TURN_FASTER = 0.4F;
    /** So far above the highest blocks the air gets too thin. */
    private static final int CEILING = 64;
    /** Of the hook, and of what it can lift. */
    private static final double REACH = 12;
    private static final float WIDEST = 3;
    private static final double SEAT = 0.5, SIDE = 0.33, AHEAD = 0.35;
    private static final float SPIN = 1.1F, SPIN_FASTER = 0.02F, NOSE = 20, BANK = 5;
    private static final int CHOP = 4, WASH = 6;
    /** In blocks from its floor to the feet of what hangs there. */
    private static final EntityDataAccessor<Float> ROPE = SynchedEntityData.defineId(Helicopter.class, EntityDataSerializers.FLOAT);

    private boolean sinking;
    private float turning;
    /** On the client: radians, and degrees that the nose is up and that it leans to the right. */
    private float spin, rotor, oldRotor, nose, oldNose, bank, oldBank;

    public Helicopter(EntityType<? extends Helicopter> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ROPE, 0F);
    }

    /** So that servers which forbid flying leave its pilot alone. */
    @Override
    public boolean isNoGravity() {
        return true;
    }

    @Override
    public void setSinking(boolean sinking) {
        this.sinking = sinking;
    }

    /** What hangs on the hook, or null. */
    @Nullable
    public Entity cargo() {
        for (Entity passenger : getPassengers()) {
            if (!(passenger instanceof Player)) {
                return passenger;
            }
        }
        return null;
    }

    public float rope() {
        return this.entityData.get(ROPE);
    }

    @Override
    public SoundEvent horn() {
        return SoundEvents.CHAIN_PLACE;
    }

    /** Hooks up what is below, or lets it go. */
    @Override
    public void onHorn() {
        Entity cargo = cargo();
        if (cargo != null) {
            cargo.stopRiding();
            return;
        }
        Entity below = level().getEntities(this, getBoundingBox().inflate(0.5, 0, 0.5).expandTowards(0, -REACH, 0), this::canLift).stream().min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
        if (below != null) {
            this.entityData.set(ROPE, (float) (getY() - below.getY()));
            below.startRiding(this, true);
        }
        if (getControllingPassenger() instanceof Player pilot) {
            pilot.displayClientMessage(below == null ? Component.translatable("message.rttc.helicopter.nothing") : Component.translatable("message.rttc.helicopter.hooked", below.getDisplayName()), true);
        }
    }

    /** Nothing with a player in it, nothing on rails or with a trailer, and no boss. */
    private boolean canLift(Entity other) {
        if (other.isPassenger() || other.getY() + other.getBbHeight() > getY() || other.getBbWidth() > WIDEST || other.hasPassenger(inside -> inside instanceof Player)) {
            return false;
        }
        if (other instanceof Mob ? other.getType().is(Tags.EntityTypes.BOSSES)
                : !(other instanceof VehicleEntity) || other instanceof AbstractMinecart || other instanceof Helicopter || !Hitch.towedBy(other).isEmpty() || other instanceof Trailer trailer && trailer.tower() != null) {
            return false;
        }
        Vec3 top = other.position().add(0, other.getBbHeight(), 0);
        return level().clip(new ClipContext(position(), top, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() == HitResult.Type.MISS;
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return passenger instanceof Player && getPassengers().stream().filter(other -> other instanceof Player).count() < seats();
    }

    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction move) {
        if (passenger instanceof Player) {
            super.positionRider(passenger, move);
        } else {
            move.accept(passenger, getX(), getY() - rope(), getZ());
        }
    }

    /** The pilot sits on the left. */
    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity entity, EntityDimensions dimensions, float partialTick) {
        return new Vec3(entity == getFirstPassenger() ? SIDE : -SIDE, SEAT, AHEAD).yRot(-getYRot() * Mth.DEG_TO_RAD);
    }

    /** The cargo stays where it hung. */
    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        return passenger instanceof Player ? super.getDismountLocationForPassenger(passenger) : passenger.position();
    }

    @Override
    protected boolean works(LivingEntity pilot) {
        return !onGround();
    }

    @Override
    protected void drive(@Nullable Player pilot) {
        if (pilot == null) {
            super.drive(null);
            return;
        }
        boolean up = ((LivingEntityAccessor) pilot).rttc$isJumping() && getY() < level().getMaxBuildHeight() + CEILING;
        fly(pilot.zza, pilot.xxa, up ? 1 : this.sinking ? -1 : 0, isFuelled());
    }

    @Override
    void drive(float ahead, float left) {
        fly(ahead, left, 0, false);
    }

    /** One tick. The first three are keys, from -1 to 1. */
    void fly(float ahead, float left, int climb, boolean runs) {
        this.turning = Mth.approach(this.turning, runs && !onGround() ? -left * TURN : 0, TURN_FASTER);
        this.turned = this.turning;
        setYRot(getYRot() + this.turned);
        Entity cargo = cargo();
        Vec3 motion = isInWater() && climb <= 0 ? getDeltaMovement().multiply(0.8, 0, 0.8).add(0, 0.05, 0) : next(getDeltaMovement(), heading(), ahead, climb, runs, onGround(), cargo != null);
        // what hangs there doesn't go through walls or the ground
        setDeltaMovement(cargo == null ? motion : collideBoundingBox(this, motion, cargo.getBoundingBox(), level(), List.of()));
        resetFallDistance();
        move(MoverType.SELF, getDeltaMovement());
    }

    /** How it moves in the next tick. */
    static Vec3 next(Vec3 motion, Vec3 heading, float ahead, int climb, boolean runs, boolean ground, boolean loaded) {
        if (ground && !(runs && climb > 0)) {
            return new Vec3(motion.x * 0.6, -GRAVITY, motion.z * 0.6);
        }
        Vec3 wanted = runs ? heading.scale(ahead * (ahead > 0 ? FAST : BACKWARDS) * (loaded ? LOADED : 1)).add(0, climb * CLIMB, 0) : new Vec3(motion.x * AIR, -SINKS, motion.z * AIR);
        Vec3 change = wanted.subtract(motion);
        return change.length() <= PUSH ? wanted : motion.add(change.normalize().scale(PUSH));
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide && getControllingPassenger() == null && cargo() != null) {
            cargo().stopRiding();
        }
    }

    @Override
    protected void animate(double moved) {
        super.animate(moved);
        this.oldRotor = this.rotor;
        this.oldNose = this.nose;
        this.oldBank = this.bank;
        this.spin = Mth.approach(this.spin, getControllingPassenger() != null && isFuelled() ? SPIN : 0, SPIN_FASTER);
        this.rotor += this.spin;
        this.nose += ((onGround() ? 0 : (float) -moved * NOSE) - this.nose) * 0.2F;
        this.bank += ((onGround() ? 0 : Mth.wrapDegrees(getYRot() - this.yRotO) * BANK) - this.bank) * 0.15F;
        if (this.spin < SPIN / 2) {
            return;
        }
        if (this.tickCount % CHOP == 0) {
            level().playLocalSound(this, SoundEvents.ENDER_DRAGON_FLAP, SoundSource.NEUTRAL, 0.25F, 1.4F + this.spin * 0.3F);
        }
        int ground = level().getHeight(Heightmap.Types.MOTION_BLOCKING, getBlockX(), getBlockZ());
        if (getY() >= ground - 0.5 && getY() < ground + WASH) {
            Vec3 out = new Vec3(1, 0, 0).yRot(this.random.nextFloat() * Mth.TWO_PI);
            level().addParticle(ParticleTypes.POOF, getX() + out.x * 2, ground + 0.1, getZ() + out.z * 2, out.x * 0.25, 0.02, out.z * 0.25);
        }
    }

    @Override
    protected Vec3 exhaust() {
        return new Vec3(0, 1.7, -1);
    }

    public float rotor(float partialTick) {
        return Mth.lerp(partialTick, this.oldRotor, this.rotor);
    }

    public float nose(float partialTick) {
        return Mth.lerp(partialTick, this.oldNose, this.nose);
    }

    public float bank(float partialTick) {
        return Mth.lerp(partialTick, this.oldBank, this.bank);
    }

    /** A hard landing hurts nobody. */
    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected Item getDropItem() {
        return ModItems.HELICOPTER.get();
    }

    /** The rotor, the tail and the rope are outside of what bumps into things. */
    @Override
    public AABB getBoundingBoxForCulling() {
        return getBoundingBox().inflate(3, 1, 3).expandTowards(0, -rope(), 0);
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putFloat("rope", rope());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(ROPE, tag.getFloat("rope"));
    }
}
