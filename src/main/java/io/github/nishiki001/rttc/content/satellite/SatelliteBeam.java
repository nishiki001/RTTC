package io.github.nishiki001.rttc.content.satellite;

import io.github.nishiki001.rttc.ServerSettings;
import io.github.nishiki001.rttc.content.field.ForceFields;
import io.github.nishiki001.rttc.kinetic.Digging;
import io.github.nishiki001.rttc.registry.ModEntities;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The beam of a satellite. A thin line first, as a warning, and then it burns its way down, one layer a tick. What it hits is gone; what is as
 * hard as obsidian or has something inside stops it there. Not saved: a shot that is interrupted is over.
 */
public class SatelliteBeam extends Entity {
    /** In ticks. */
    public static final int WARNING = 40, BURNING = 120;
    /** Of the beam, in blocks. */
    public static final float RADIUS = 2.5F;
    private static final EntityDataAccessor<Integer> BOTTOM = SynchedEntityData.defineId(SatelliteBeam.class, EntityDataSerializers.INT);
    private static final int REACH = 2, SIZE = 2 * REACH + 1, HURTS_EVERY = 10;
    private static final float HARDEST = 1200, DAMAGE = 20, FIRE_SECONDS = 5;

    @Nullable
    private ServerPlayer owner;
    private final boolean[] stopped = new boolean[SIZE * SIZE];

    public SatelliteBeam(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.noCulling = true;
    }

    SatelliteBeam(ServerLevel level, BlockPos target, ServerPlayer owner) {
        this(ModEntities.SATELLITE_BEAM.get(), level);
        this.owner = owner;
        int top = level.getMinBuildHeight();
        for (BlockPos pos : BlockPos.betweenClosed(target.offset(-REACH, 0, -REACH), target.offset(REACH, 0, REACH))) {
            if (level.isLoaded(pos)) {
                top = Math.max(top, level.getHeight(Heightmap.Types.MOTION_BLOCKING, pos.getX(), pos.getZ()));
            }
        }
        setPos(target.getX() + 0.5, top, target.getZ() + 0.5);
        this.entityData.set(BOTTOM, top);
    }

    /** The lowest layer that is burnt away. */
    public int bottom() {
        return this.entityData.get(BOTTOM);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(BOTTOM, 0);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel level)) {
            if (this.tickCount > WARNING) {
                sparks();
            }
            return;
        }
        if (this.owner == null || this.owner.isRemoved() || this.tickCount > WARNING + BURNING) {
            discard();
            return;
        }
        if (this.tickCount == 1) {
            level.playSound(null, blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.AMBIENT, 6, 2);
        }
        if (this.tickCount <= WARNING) {
            return;
        }
        if (this.tickCount == WARNING + 1) {
            level.playSound(null, blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.AMBIENT, 10, 1.4F);
        }
        if (ServerSettings.BLASTS_BREAK_BLOCKS.get() && bottom() > level.getMinBuildHeight() && burn(level, bottom() - 1)) {
            this.entityData.set(BOTTOM, bottom() - 1);
        }
        if ((this.tickCount - WARNING) % HURTS_EVERY == 1) {
            hurt(level);
            level.playSound(null, getX(), bottom(), getZ(), SoundEvents.FIRECHARGE_USE, SoundSource.AMBIENT, 4, 0.5F);
        }
    }

    /** One layer. Returns whether any of the beam gets through. */
    private boolean burn(ServerLevel level, int y) {
        boolean through = false;
        for (int x = -REACH; x <= REACH; x++) {
            for (int z = -REACH; z <= REACH; z++) {
                int i = (x + REACH) * SIZE + z + REACH;
                BlockPos pos = new BlockPos(getBlockX() + x, y, getBlockZ() + z);
                if (!this.stopped[i] && Math.abs(x) + Math.abs(z) < 2 * REACH) { // without the corners it is round
                    this.stopped[i] = !level.isLoaded(pos) || !burn(level, pos);
                    through |= !this.stopped[i];
                }
            }
        }
        return through;
    }

    private boolean burn(ServerLevel level, BlockPos pos) {
        if (ForceFields.covers(level, Vec3.atCenterOf(pos))) {
            return false;
        }
        BlockState state = level.getBlockState(pos);
        if (state.isAir() || !state.getFluidState().isEmpty() && !state.blocksMotion()) { // liquids would only flow back
            return true;
        }
        return Digging.isDiggable(level, pos, state) && state.getExplosionResistance(level, pos, null) < HARDEST && Digging.isAllowed(level, pos, state, this.owner)
                && level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
    }

    private void hurt(ServerLevel level) {
        AABB beam = new AABB(getX() - RADIUS, bottom() - 1, getZ() - RADIUS, getX() + RADIUS, Math.max(level.getMaxBuildHeight(), getY()), getZ() + RADIUS);
        for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, beam, victim -> !victim.isSpectator() && !ForceFields.covers(level, victim.position()))) {
            if (victim.hurt(damageSources().indirectMagic(this, this.owner), DAMAGE)) {
                victim.igniteForSeconds(FIRE_SECONDS);
            }
        }
    }

    private void sparks() {
        for (int i = 0; i < 6; i++) {
            double x = getX() + (this.random.nextDouble() - 0.5) * 2 * RADIUS, z = getZ() + (this.random.nextDouble() - 0.5) * 2 * RADIUS;
            level().addAlwaysVisibleParticle(i == 0 ? ParticleTypes.LAVA : i < 4 ? ParticleTypes.FLAME : ParticleTypes.LARGE_SMOKE, true, x, bottom() + 0.2, z,
                    (x - getX()) * 0.06, 0.15 + this.random.nextDouble() * 0.2, (z - getZ()) * 0.06);
        }
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return true;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {}

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {}
}
