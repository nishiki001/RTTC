package io.github.nishiki001.rttc.content.mischief;

import io.github.nishiki001.rttc.registry.ModParticles;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Works on its {@link Crater} on the server, and draws the cloud on the client. If the world is closed in between, it goes on later. */
public class NukeBlast extends Entity implements TraceableEntity {
    /** Through stone it gets about 26 blocks far, through the air 45. */
    private static final float STRENGTH = 45;
    private static final double REACH = 64;
    private static final float DAMAGE = 250;
    private static final int LIFE = 120;
    private static final int HAT = 20, STEM = 110;
    private static final double RISE = 0.45;

    @Nullable
    private Crater crater;
    @Nullable
    private CompoundTag saved; // the crater, until it can go on
    @Nullable
    private LivingEntity owner;
    private boolean done;

    public NukeBlast(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    void setOwner(@Nullable LivingEntity owner) {
        this.owner = owner;
    }

    @Nullable
    @Override
    public Entity getOwner() {
        return this.owner;
    }

    @Override
    public boolean ignoreExplosion(Explosion explosion) {
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (!(this.level() instanceof ServerLevel level)) {
            cloud();
            return;
        }
        if (!this.done) {
            if (this.crater == null) {
                this.crater = new Crater(level, this, position(), STRENGTH);
                if (this.saved != null) {
                    this.crater.load(this.saved);
                    this.saved = null;
                } else if (this.crater.isAllowed()) {
                    hit(level);
                }
            }
            this.done = !this.crater.step();
        }
        if (this.done && this.tickCount > LIFE) {
            discard();
        }
    }

    /** Before anything breaks, so walls still protect whoever is behind them. */
    private void hit(ServerLevel level) {
        level.playSound(null, blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 16, 0.5F);
        level.playSound(null, blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.BLOCKS, 16, 0.5F);
        DamageSource source = damageSources().explosion(this, this.owner);
        for (Entity entity : this.crater.victims(level.getEntities(this, getBoundingBox().inflate(REACH), EntitySelector.NO_SPECTATORS), REACH)) {
            double distance = entity.position().distanceTo(position()) / REACH;
            if (distance >= 1) {
                continue;
            }
            double force = (1 - distance) * (1 - distance) * Explosion.getSeenPercent(position(), entity);
            if (force > 0) {
                entity.hurt(source, (float) (DAMAGE * force));
                if (entity instanceof Player player && player.getAbilities().flying) {
                    continue;
                }
                entity.push(entity.position().add(0, 1, 0).subtract(position()).normalize().scale(4 * force));
                entity.hurtMarked = true;
            }
        }
    }

    /** A flash, a ring that runs over the ground, and a mushroom: first its hat, then the stem behind it, all of it rising as fast. */
    private void cloud() {
        int age = this.tickCount;
        if (age == 1) {
            show(ParticleTypes.FLASH, Vec3.ZERO, Vec3.ZERO);
        }
        if (age < HAT) {
            show(ParticleTypes.EXPLOSION_EMITTER, around(age * 1.5, 0), Vec3.ZERO);
            for (int i = 0; i < 12; i++) {
                double out = 0.05 + 0.11 * this.random.nextDouble();
                Vec3 at = around(2, 4 * this.random.nextDouble());
                show(ModParticles.BLAST_SMOKE.get(), at, new Vec3(at.x / 2 * out, RISE, at.z / 2 * out));
                Vec3 ring = around(3, 1);
                show(ModParticles.BLAST_SMOKE.get(), ring, new Vec3(ring.x / 3 * 0.3, 0.02, ring.z / 3 * 0.3));
            }
        } else if (age < STEM) {
            for (int i = 0; i < 4; i++) {
                show(ModParticles.BLAST_SMOKE.get(), around(2.5 * this.random.nextDouble(), 0), new Vec3(0, RISE, 0));
            }
        }
    }

    private Vec3 around(double radius, double height) {
        double angle = 2 * Math.PI * this.random.nextDouble();
        return new Vec3(radius * Math.cos(angle), height, radius * Math.sin(angle));
    }

    private void show(ParticleOptions particle, Vec3 at, Vec3 motion) {
        this.level().addAlwaysVisibleParticle(particle, true, getX() + at.x, getY() + at.y, getZ() + at.z, motion.x, motion.y, motion.z);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {}

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.done = tag.getBoolean("done");
        this.saved = tag.contains("crater") ? tag.getCompound("crater") : null;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putBoolean("done", this.done);
        if (this.crater != null && !this.done) {
            tag.put("crater", this.crater.save());
        } else if (this.saved != null) {
            tag.put("crater", this.saved);
        }
    }
}
