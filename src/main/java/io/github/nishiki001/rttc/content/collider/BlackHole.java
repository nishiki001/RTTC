package io.github.nishiki001.rttc.content.collider;

import io.github.nishiki001.rttc.registry.ModEntities;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;

/**
 * Flies until it hits something or for {@link #FLIGHT}, then opens for {@link #LIFE}: monsters, loose items and experience fall into it. Monsters are crushed in its
 * middle, everything else lies there in a heap afterwards. It leaves blocks, people, animals and bosses alone.
 */
public class BlackHole extends ThrowableItemProjectile {
    private static final EntityDataAccessor<Boolean> OPEN = SynchedEntityData.defineId(BlackHole.class, EntityDataSerializers.BOOLEAN);
    /** In ticks. */
    static final int FLIGHT = 40, LIFE = 120;
    private static final int GROWS = 10, HURTS = 10, HUM = 20;
    /** How far it pulls and where it crushes, in blocks. */
    static final double REACH = 12, CRUSHES = 2;
    private static final double SWIRL = 0.35;
    private static final float DAMAGE = 8;
    /** Above what it hit, so that it isn't half in the ground. */
    private static final double RISES = 1.5;

    /** How long it has been open. The client counts for itself. */
    private int age;

    public BlackHole(EntityType<? extends BlackHole> type, Level level) {
        super(type, level);
    }

    BlackHole(Level level, double x, double y, double z, ItemStack item) {
        super(ModEntities.BLACK_HOLE.get(), x, y, z, level);
        setItem(item);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.BLACK_HOLE.get();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(OPEN, false);
    }

    public boolean isOpen() {
        return this.entityData.get(OPEN);
    }

    /** From 0 to 1: it grows quickly and shrinks at its end. */
    public float size(float partialTick) {
        float now = this.age + partialTick;
        return Mth.clamp(Math.min(now, LIFE - now) / GROWS, 0, 1);
    }

    @Override
    public void tick() {
        if (!isOpen()) {
            super.tick();
            if (!level().isClientSide && !isRemoved() && !isOpen() && this.tickCount >= FLIGHT) {
                open(position());
            }
            return;
        }
        baseTick();
        this.age++;
        if (level() instanceof ServerLevel level) {
            if (this.age >= LIFE) {
                close(level);
            } else {
                pull(level);
            }
        }
    }

    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (!level().isClientSide && !isOpen()) {
            Vec3 up = hit.getLocation().add(0, RISES, 0);
            open(level().noCollision(getType().getDimensions().makeBoundingBox(up)) ? up : position());
        }
    }

    private void open(Vec3 at) {
        setDeltaMovement(Vec3.ZERO);
        setNoGravity(true);
        setPos(at);
        this.entityData.set(OPEN, true);
        level().playSound(null, at.x, at.y, at.z, SoundEvents.RESPAWN_ANCHOR_DEPLETE.value(), SoundSource.NEUTRAL, 2, 0.5F);
    }

    private static boolean falls(Entity entity) {
        return entity instanceof ItemEntity || entity instanceof ExperienceOrb || entity instanceof LivingEntity living && living.isAlive() && entity instanceof Enemy && !entity.getType().is(Tags.EntityTypes.BOSSES);
    }

    private void pull(ServerLevel level) {
        if (this.age % HUM == 0) {
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.PORTAL_AMBIENT, SoundSource.NEUTRAL, 1, 0.5F);
        }
        for (Entity entity : level.getEntities(this, new AABB(position(), position()).inflate(REACH), BlackHole::falls)) {
            Vec3 way = position().subtract(entity.getBoundingBox().getCenter());
            double far = way.length();
            if (far > REACH) {
                continue;
            }
            if (far < CRUSHES && entity instanceof LivingEntity && this.age % HURTS == 0) {
                entity.hurt(damageSources().indirectMagic(this, getOwner()), DAMAGE);
            }
            // straight in when close, or it would fly past
            Vec3 in = far < 0.1 ? Vec3.ZERO : way.scale(Math.min(far * 0.4, 0.25 + 0.6 * (1 - far / REACH)) / far), around = new Vec3(-in.z, 0, in.x).scale(far > CRUSHES ? SWIRL : 0);
            entity.setDeltaMovement(in.add(around));
            entity.resetFallDistance();
            entity.hasImpulse = true;
        }
    }

    private void close(ServerLevel level) {
        for (Entity entity : level.getEntities(this, new AABB(position(), position()).inflate(CRUSHES), BlackHole::falls)) {
            entity.setDeltaMovement(Vec3.ZERO);
            entity.hasImpulse = true;
        }
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.CHORUS_FRUIT_TELEPORT, SoundSource.NEUTRAL, 1.5F, 0.6F);
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, getX(), getY(), getZ(), 60, 0.2, 0.2, 0.2, 0.3);
        discard();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("open", isOpen());
        tag.putInt("age", this.age);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(OPEN, tag.getBoolean("open"));
        this.age = tag.getInt("age");
    }
}
