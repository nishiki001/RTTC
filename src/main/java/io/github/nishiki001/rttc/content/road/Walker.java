package io.github.nishiki001.rttc.content.road;

import io.github.nishiki001.rttc.mixin.LivingEntityAccessor;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/** On two legs, for one. It turns where its driver looks, steps over two blocks, jumps, walks on the ground of the sea, and has a fist. */
public class Walker extends RoadCar {
    public static final float WIDTH = 1.9F, HEIGHT = 3.8F;
    /** Of the hips, in blocks, and how far apart the feet get. */
    public static final double HIP = 1.8, STRIDE = 1.5;
    /** Blocks a tick: 7 a second, and less backwards, to the side and under water. */
    static final double FAST = 0.35;
    private static final double BACKWARDS = 0.5, WET = 0.5, GAIN = 0.25;
    /** Up 4 blocks. */
    static final double JUMP = 0.8;
    private static final float TURN = 12;
    /** A fall as deep as this hurts monsters where it lands; and how far around, how much. */
    private static final float DEEP = 2.5F;
    private static final double STOMP = 4;
    private static final float STOMP_DAMAGE = 8, FIST_DAMAGE = 14;
    /** Of its fist, from its middle, and how wide that hits; and how far it throws them. */
    private static final double REACH = 4, FIST = 1.4, THROW = 1.6;
    /** What comes through to the driver. */
    private static final float SHIELD = 0.25F;
    private static final byte PUNCH = 70;
    /** Ticks. */
    private static final int PUNCH_TIME = 10;
    private static final Vec3 SEAT = new Vec3(0, 2.05, -0.1);

    private boolean wasPressed;
    /** On the client: blocks that it has walked, how much its legs move, from 0 to 1, and what is left of a punch. */
    private float walked, oldWalked, pace, oldPace;
    private int punch;

    public Walker(EntityType<? extends Walker> type, Level level) {
        super(type, level);
    }

    /** Only where that is decided, as for all of them. */
    @Override
    protected void drive(@Nullable Player driver) {
        if (driver == null) {
            if (!isAtRest()) {
                walk(0, 0, false);
            }
            return;
        }
        if (isFuelled()) {
            setYRot(Mth.approachDegrees(getYRot(), driver.getYRot(), TURN));
        }
        boolean pressed = ((LivingEntityAccessor) driver).rttc$isJumping();
        walk(driver.zza, driver.xxa, pressed && !this.wasPressed);
        this.wasPressed = pressed;
    }

    /** One tick. ahead and left are the keys, from -1 to 1. */
    void walk(float ahead, float left, boolean jump) {
        Vec3 motion = getDeltaMovement();
        boolean runs = isFuelled();
        double most = runs ? FAST * (isInWater() ? WET : 1) : 0;
        Vec3 keys = new Vec3(left * BACKWARDS, 0, ahead < 0 ? ahead * BACKWARDS : ahead);
        Vec3 wanted = (keys.lengthSqr() > 1 ? keys.normalize() : keys).scale(most).yRot(-getYRot() * Mth.DEG_TO_RAD);
        double gain = onGround() ? GAIN : GAIN / 4;
        double up = runs && jump && onGround() ? JUMP : (motion.y - GRAVITY) * AIR;
        setDeltaMovement(Mth.lerp(gain, motion.x, wanted.x), up, Mth.lerp(gain, motion.z, wanted.z));
        move(MoverType.SELF, getDeltaMovement());
    }

    @Override
    public float maxUpStep() {
        return 2;
    }

    @Override
    protected boolean runsUnderWater() {
        return true;
    }

    /** The water neither carries it nor pushes it. */
    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    protected Vec3 exhaust() {
        return new Vec3(this.random.nextBoolean() ? 0.5 : -0.5, 3.95, -1.35);
    }

    @Override
    protected int thirst() {
        return 2;
    }

    @Override
    protected int seats() {
        return 1;
    }

    /** Its driver has air as long as the engine runs. */
    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide) {
            if (isFuelled() && getControllingPassenger() instanceof Player driver) {
                driver.setAirSupply(driver.getMaxAirSupply());
            }
            return;
        }
        double moved = position().subtract(this.xo, this.yo, this.zo).horizontalDistance();
        boolean back = position().subtract(this.xo, this.yo, this.zo).dot(heading()) < 0;
        int steps = Mth.floor(this.walked / STRIDE);
        this.oldWalked = this.walked;
        this.walked += (float) (back ? -moved : moved);
        this.oldPace = this.pace;
        this.pace = Mth.approach(this.pace, onGround() && moved > 0.01 ? 1 : 0, 0.15F);
        if (onGround() && Mth.floor(this.walked / STRIDE) != steps) {
            level().playLocalSound(this, SoundEvents.IRON_GOLEM_STEP, SoundSource.NEUTRAL, 0.8F, 0.6F);
        }
        if (this.punch > 0) {
            this.punch--;
        }
    }

    /** Of the right leg, from -1 behind to 1 in front; the left one is on the other side. */
    public float step(float partialTick) {
        return (float) Math.sin(Mth.lerp(partialTick, this.oldWalked, this.walked) * Math.PI / STRIDE) * Mth.lerp(partialTick, this.oldPace, this.pace);
    }

    /** Of the fist: 1 is as far out as it gets. */
    public float punch(float partialTick) {
        return this.punch <= 0 ? 0 : Mth.sin((float) Math.PI * (PUNCH_TIME - this.punch + partialTick) / PUNCH_TIME);
    }

    @Override
    public SoundEvent horn() {
        return SoundEvents.PISTON_EXTEND;
    }

    /** The fist. It flies as far as the driver looks up or down, too. */
    @Override
    public void onHorn() {
        if (getControllingPassenger() instanceof Player driver && isFuelled()) {
            punch((ServerLevel) level(), driver);
        }
    }

    /** Returns how many it has hit. */
    int punch(ServerLevel level, Player driver) {
        level.broadcastEntityEvent(this, PUNCH);
        Vec3 ahead = heading(), from = position().add(0, HIP, 0);
        List<LivingEntity> hit = level.getEntitiesOfClass(LivingEntity.class, new AABB(from, from.add(ahead.scale(REACH))).inflate(FIST), other -> isFair(other, driver));
        for (LivingEntity other : hit) {
            other.hurt(damageSources().playerAttack(driver), FIST_DAMAGE);
            other.knockback(THROW, -ahead.x, -ahead.z);
        }
        if (!hit.isEmpty()) {
            playSound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1, 0.6F);
        }
        return hit.size();
    }

    /** Neither other players nor what belongs to somebody. */
    private boolean isFair(LivingEntity other, Player driver) {
        return other != driver && other.isAlive() && !(other instanceof Player) && !(other instanceof TamableAnimal pet && pet.isTame()) && other.getVehicle() != this;
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == PUNCH) {
            this.punch = PUNCH_TIME;
        } else {
            super.handleEntityEvent(id);
        }
    }

    /** Neither it nor its driver minds a fall, but monsters where it lands do. */
    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        if (distance >= DEEP && level() instanceof ServerLevel level) {
            stomp(level);
        }
        return false;
    }

    private void stomp(ServerLevel level) {
        BlockState ground = level.getBlockState(getOnPos());
        if (ground.getRenderShape() != RenderShape.INVISIBLE) {
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), getX(), getY() + 0.1, getZ(), 80, 1.5, 0.1, 1.5, 0.2);
        }
        playSound(SoundEvents.MACE_SMASH_GROUND, 1, 0.8F);
        DamageSource source = getControllingPassenger() instanceof Player driver ? damageSources().playerAttack(driver) : damageSources().generic();
        for (LivingEntity other : level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(STOMP, 1, STOMP), e -> e instanceof Enemy && e.isAlive())) {
            other.hurt(source, STOMP_DAMAGE);
            Vec3 away = other.position().subtract(position()).multiply(1, 0, 1).normalize();
            other.push(away.x * 0.5, 0.4, away.z * 0.5);
        }
    }

    /** The cab takes most of what is meant for the driver. */
    public static void onHurt(LivingIncomingDamageEvent event) {
        if (event.getEntity().getVehicle() instanceof Walker && !event.getSource().is(DamageTypeTags.BYPASSES_ARMOR)) {
            event.setAmount(event.getAmount() * SHIELD);
        }
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity entity, EntityDimensions dimensions, float partialTick) {
        return SEAT.yRot(-getYRot() * Mth.DEG_TO_RAD);
    }

    @Override
    protected Item getDropItem() {
        return ModItems.WALKER.get();
    }
}
