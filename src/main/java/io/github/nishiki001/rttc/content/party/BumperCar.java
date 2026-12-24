package io.github.nishiki001.rttc.content.party;

import io.github.nishiki001.rttc.content.factory.DiscoFloorBlock;
import io.github.nishiki001.rttc.machine.DrivenVehicle;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.Comparator;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Runs on a disco floor that is switched on, and nowhere else. Whoever runs into another one throws it back. The empty ones chase those with a driver. */
public class BumperCar extends DrivenVehicle {
    public static final float WIDTH = 1.4F, HEIGHT = 0.9F;
    /** Blocks a tick, each tick; and what is left of the speed ahead, of the speed sideways, and off the floor. */
    private static final double FASTER = 0.03, ROLL = 0.92, SLIP = 0.82, SCRAPE = 0.7, GRAVITY = 0.08, AIR = 0.98;
    /** Degrees a tick. */
    private static final float TURN = 5;
    private static final double SEAT = 0.3, BACK = -0.2;
    /** From this speed on it is a bump. The other one gets the speed and something on top, and this one a part of that back. */
    private static final double BUMP_SPEED = 0.1, FASTEST = 0.5, KICK = 0.25, RECOIL = 0.5, TOUCH = 0.15, KEPT = 0.8;
    private static final int BUMP_PAUSE = 10;
    /** For the empty ones: blocks that they see, ticks between two looks, and ticks that they go back when something is in the way. */
    private static final int SIGHT = 16, LOOK_INTERVAL = 20, BACK_TICKS = 12;

    /** How it moved, a little of the last ticks too: on the server, since a car stands still by the time that it touches something. */
    private Vec3 moved = Vec3.ZERO;
    /** Where it was a tick ago. Not xo: what a driver sends moves it before its tick begins. */
    @Nullable
    private Vec3 last;
    private int pause, back, bumps;
    @Nullable
    private BumperCar prey;

    public BumperCar(EntityType<? extends BumperCar> type, Level level) {
        super(type, level);
    }

    @Override
    public void tick() {
        super.tick();
        if (level() instanceof ServerLevel level) {
            Vec3 now = this.last == null ? Vec3.ZERO : position().subtract(this.last).multiply(1, 0, 1), before = this.moved.scale(KEPT);
            this.last = position();
            this.moved = now.lengthSqr() > before.lengthSqr() ? now : before;
            if (this.pause > 0) {
                this.pause--;
            } else if (this.moved.length() > BUMP_SPEED) {
                for (BumperCar other : level.getEntitiesOfClass(BumperCar.class, getBoundingBox().inflate(TOUCH), other -> other != this && other.pause == 0)) {
                    if (speedTowards(other) > BUMP_SPEED && speedTowards(other) >= other.speedTowards(this)) { // or it is the other one's turn
                        bump(level, other);
                        break;
                    }
                }
            }
        }
    }

    /** Never more than a car can do: after a hiccup of the server it may have moved far in one tick. */
    private double speedTowards(BumperCar other) {
        return Math.min(FASTEST, this.moved.dot(other.position().subtract(position()).multiply(1, 0, 1).normalize()));
    }

    private void bump(ServerLevel level, BumperCar other) {
        Vec3 way = other.position().subtract(position()).multiply(1, 0, 1).normalize();
        double force = speedTowards(other) + KICK;
        this.pause = other.pause = BUMP_PAUSE;
        other.kick(way.scale(force));
        kick(way.scale(-force * RECOIL));
        this.moved = other.moved = Vec3.ZERO;
        Vec3 touch = position().lerp(other.position(), 0.5);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, touch.x, touch.y + 0.4, touch.z, 12, 0.2, 0.2, 0.2, 0.2);
        level.playSound(null, touch.x, touch.y, touch.z, SoundEvents.SLIME_BLOCK_FALL, SoundSource.NEUTRAL, 1, 0.7F);
        this.bumps++;
        if (getControllingPassenger() instanceof Player driver) {
            driver.displayClientMessage(Component.translatable("message.rttc.bumper_car.bump", this.bumps), true);
        }
    }

    /** The driver's own game moves it, so that has to hear of it. */
    private void kick(Vec3 motion) {
        if (getControllingPassenger() instanceof ServerPlayer driver) {
            driver.connection.send(new ClientboundSetEntityMotionPacket(getId(), motion));
        } else {
            setDeltaMovement(motion);
        }
    }

    int bumps() {
        return this.bumps;
    }

    @Override
    protected void drive(@Nullable Player driver) {
        if (driver != null) {
            drive(driver.zza, driver.xxa);
        } else if (!chase() && !isAtRest()) {
            drive(0, 0);
        }
    }

    /** One tick. ahead and left are the keys, from -1 to 1. */
    void drive(float ahead, float left) {
        boolean runs = isLit(getBlockPosBelowThatAffectsMyMovement());
        if (runs) {
            this.turned = -left * TURN;
            setYRot(getYRot() + this.turned);
        }
        Vec3 heading = heading(), motion = getDeltaMovement();
        double speed = motion.dot(heading);
        Vec3 aside = motion.multiply(1, 0, 1).subtract(heading.scale(speed)).scale(runs ? SLIP : SCRAPE);
        Vec3 along = heading.scale(speed * (runs ? ROLL : SCRAPE) + (runs ? ahead * FASTER : 0)).add(aside);
        if (along.horizontalDistanceSqr() < 1e-5) {
            along = Vec3.ZERO;
        }
        setDeltaMovement(along.x, (motion.y - GRAVITY) * AIR, along.z);
        move(MoverType.SELF, getDeltaMovement());
    }

    private boolean isLit(BlockPos pos) {
        BlockState floor = level().getBlockState(pos);
        return floor.is(ModBlocks.DISCO_FLOOR) && floor.getValue(DiscoFloorBlock.LIT);
    }

    /** After the closest one with a driver, not too well. Returns whether there is one. */
    private boolean chase() {
        if ((this.tickCount + getId()) % LOOK_INTERVAL == 0) {
            List<BumperCar> driven = isLit(getBlockPosBelowThatAffectsMyMovement()) ? level().getEntitiesOfClass(BumperCar.class, getBoundingBox().inflate(SIGHT, 1, SIGHT), Entity::isVehicle) : List.of();
            this.prey = driven.stream().min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
        }
        if (this.prey == null || this.prey.isRemoved() || !this.prey.isVehicle()) {
            return false;
        }
        Vec3 to = this.prey.position().subtract(position());
        float off = Mth.wrapDegrees((float) (Mth.atan2(to.z, to.x) * Mth.RAD_TO_DEG) - 90 - getYRot() + 35 * Mth.sin(this.tickCount * 0.06F + getId()));
        if (this.back == 0 && (this.horizontalCollision && this.pause == 0 || !isLit(BlockPos.containing(position().add(heading().scale(WIDTH)).subtract(0, 0.5, 0))))) {
            this.back = BACK_TICKS;
        }
        if (this.back > 0) {
            this.back--;
            drive(-1, getId() % 2 == 0 ? 0.6F : -0.6F);
        } else {
            drive(0.8F, Mth.clamp(-off / 30, -0.7F, 0.7F));
        }
        return true;
    }

    @Override
    protected void addPassenger(Entity passenger) {
        super.addPassenger(passenger);
        this.bumps = 0;
    }

    @Override
    public SoundEvent horn() {
        return SoundEvents.NOTE_BLOCK_DIDGERIDOO.value();
    }

    /** Colour or a seat. */
    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (paint(player, player.getItemInHand(hand)) || level().isClientSide) {
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (player.isSecondaryUseActive() || !player.startRiding(this)) {
            return InteractionResult.PASS;
        }
        if (!isLit(getBlockPosBelowThatAffectsMyMovement())) {
            player.displayClientMessage(Component.translatable("message.rttc.bumper_car.no_floor"), true);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return passenger instanceof Player && getPassengers().isEmpty();
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity entity, EntityDimensions dimensions, float partialTick) {
        return new Vec3(0, SEAT, BACK).yRot(-getYRot() * Mth.DEG_TO_RAD);
    }

    @Override
    public boolean canBeCollidedWith() {
        return true;
    }

    @Override
    protected float getBlockSpeedFactor() {
        return 1;
    }

    @Override
    protected Item getDropItem() {
        return ModItems.BUMPER_CAR.get();
    }
}
