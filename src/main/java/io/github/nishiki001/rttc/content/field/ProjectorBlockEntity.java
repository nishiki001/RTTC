package io.github.nishiki001.rttc.content.field;

import io.github.nishiki001.rttc.electric.CableBlock;
import io.github.nishiki001.rttc.electric.ElectricBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.electric.StorePort;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.machine.Described;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;

/** Holds the field up as long as it has power, and throws out what doesn't belong there: monsters, and what they shoot. */
public class ProjectorBlockEntity extends ElectricBlockEntity implements Described {
    /** All the time while it is on. */
    public static final int WATTS = 40_000;
    private static final double PER_TICK = WATTS / 20.0;
    private static final int LOOK_INTERVAL = 2, HURT_INTERVAL = 20, DAMAGE = 2;
    private static final double PUSH = 0.6;
    /** Of the picture, so that it grows out of the projector. */
    private static final float GROWTH = 0.05F;

    public final StorePort port = new StorePort(this, ElectricPort.Role.MACHINE, Voltage.HIGH, this.energy, true);
    private float size, lastSize; // on the client, from 0 to 1

    public ProjectorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PROJECTOR.get(), pos, state, new EnergyStore(WATTS * 2, PER_TICK * 1.5));
    }

    @Override
    public void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        boolean lit = getBlockState().getValue(ProjectorBlock.LIT), wanted = !getBlockState().getValue(ProjectorBlock.POWERED);
        this.energy.setOpen(wanted);
        boolean on = wanted && this.energy.energy() >= (lit ? PER_TICK : this.energy.capacity() / 2); // or it would flicker
        if (on != lit) {
            ForceFields.set(level, this.worldPosition, on);
            level.setBlockAndUpdate(this.worldPosition, getBlockState().setValue(ProjectorBlock.LIT, on));
            level.playSound(null, this.worldPosition, on ? SoundEvents.BEACON_ACTIVATE : SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 1, 1.2F);
        }
        if (on) {
            this.energy.use(PER_TICK);
            level.blockEntityChanged(this.worldPosition);
            long time = level.getGameTime() + (this.worldPosition.hashCode() & 0xFF);
            if (time % LOOK_INTERVAL == 0) {
                throwOut(level, time % HURT_INTERVAL == 0);
            }
        }
    }

    private void throwOut(ServerLevel level, boolean hurt) {
        Vec3 middle = Vec3.atCenterOf(this.worldPosition);
        for (Entity entity : level.getEntitiesOfClass(Entity.class, new AABB(this.worldPosition).inflate(ForceFields.RADIUS), e -> isUnwanted(e) && ForceFields.covers(this.worldPosition, e.position()))) {
            if (entity instanceof Projectile) {
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, entity.getX(), entity.getY(), entity.getZ(), 8, 0.1, 0.1, 0.1, 0.1);
                entity.discard();
                continue;
            }
            Vec3 out = entity.position().subtract(middle).multiply(1, 0, 1);
            out = out.lengthSqr() < 0.01 ? new Vec3(1, 0, 0) : out.normalize();
            entity.setDeltaMovement(out.x * PUSH, Math.max(entity.getDeltaMovement().y, 0.1), out.z * PUSH);
            entity.hurtMarked = true;
            if (hurt) { // for those behind a wall
                entity.hurt(level.damageSources().source(CableBlock.SHOCK), DAMAGE);
            }
        }
    }

    /** Whoever gave a monster a name wants to keep it. */
    private static boolean isUnwanted(Entity entity) {
        return entity instanceof Projectile projectile ? projectile.getOwner() instanceof Enemy
                : entity instanceof Enemy && entity.isAlive() && !entity.hasCustomName() && !entity.getType().is(Tags.EntityTypes.BOSSES);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (this.level instanceof ServerLevel && getBlockState().getValue(ProjectorBlock.LIT)) {
            ForceFields.set(this.level, this.worldPosition, true);
        }
    }

    @Override
    public void setRemoved() { // also when the chunk unloads
        if (this.level instanceof ServerLevel) {
            ForceFields.set(this.level, this.worldPosition, false);
        }
        super.setRemoved();
    }

    @Override
    public Component describe() {
        return Component.translatable("message.rttc.projector." + (getBlockState().getValue(ProjectorBlock.LIT) ? "on" : getBlockState().getValue(ProjectorBlock.POWERED) ? "off" : "no_power"));
    }

    void clientTick() {
        this.lastSize = this.size;
        this.size = Mth.clamp(this.size + (getBlockState().getValue(ProjectorBlock.LIT) ? GROWTH : -GROWTH), 0, 1);
    }

    public float size(float partialTick) {
        return Mth.lerp(partialTick, this.lastSize, this.size);
    }
}
