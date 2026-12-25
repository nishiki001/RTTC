package io.github.nishiki001.rttc.content.field;

import io.github.nishiki001.rttc.content.fluid.SavedTank;
import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.electric.CableBlock;
import io.github.nishiki001.rttc.electric.ElectricBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.electric.StorePort;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.registry.ModFluids;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/** Holds the field up as long as it has power, and throws out what doesn't belong there: monsters, and what they shoot. Turned around, it keeps them in. */
public class ProjectorBlockEntity extends ElectricBlockEntity implements Described {
    /** All the time while it is on. */
    public static final int WATTS = 40_000;
    private static final double PER_TICK = WATTS / 20.0;
    private static final int LOOK_INTERVAL = 2, HURT_INTERVAL = 20, DAMAGE = 2;
    private static final double PUSH = 0.6;
    /** How far from its edge the field catches who wants to leave, on both sides. */
    private static final double EDGE = 1.5;
    /** Of helium, in mB a second while a boss is near. */
    static final int DOSE = 10;
    /** Of the picture, so that it grows out of the projector. */
    private static final float GROWTH = 0.05F;

    public final StorePort port = new StorePort(this, ElectricPort.Role.MACHINE, Voltage.HIGH, this.energy, true);
    final SavedTank helium = new SavedTank(this, 8 * FluidType.BUCKET_VOLUME, fluid -> fluid.is(ModFluids.HELIUM));
    /** For pipes. */
    public final IFluidHandler inlet = TankAccess.fillOnly(this.helium);
    private boolean cage;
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
                if (this.cage) {
                    holdIn(level);
                } else {
                    throwOut(level, time % HURT_INTERVAL == 0);
                }
            }
            if (time % HURT_INTERVAL == 0 && holdsBosses() && !level.getEntitiesOfClass(LivingEntity.class, new AABB(this.worldPosition).inflate(ForceFields.RADIUS + EDGE), ProjectorBlockEntity::isBoss).isEmpty()) {
                this.helium.drain(DOSE, IFluidHandler.FluidAction.EXECUTE);
            }
        }
    }

    private void throwOut(ServerLevel level, boolean hurt) {
        Vec3 middle = Vec3.atCenterOf(this.worldPosition);
        for (Entity entity : level.getEntitiesOfClass(Entity.class, new AABB(this.worldPosition).inflate(ForceFields.RADIUS), e -> isUnwanted(e) && ForceFields.covers(this.worldPosition, e.position()))) {
            if (entity instanceof Projectile) {
                vanish(level, entity);
                continue;
            }
            push(entity, entity.position().subtract(middle));
            if (hurt) { // for those behind a wall
                entity.hurt(level.damageSources().source(CableBlock.SHOCK), DAMAGE);
            }
        }
    }

    /** Whoever comes to the edge is pushed back, and what they shoot vanishes there. */
    private void holdIn(ServerLevel level) {
        Vec3 middle = Vec3.atCenterOf(this.worldPosition);
        for (Entity entity : level.getEntitiesOfClass(Entity.class, new AABB(this.worldPosition).inflate(ForceFields.RADIUS + EDGE), this::isUnwanted)) {
            Vec3 in = middle.subtract(entity.position());
            double away = in.length();
            if (away < ForceFields.RADIUS - EDGE || away > ForceFields.RADIUS + EDGE) {
                continue;
            }
            if (entity instanceof Projectile) {
                vanish(level, entity);
            } else {
                push(entity, in);
                if (isBoss(entity)) { // they fly
                    entity.setDeltaMovement(in.normalize().scale(PUSH));
                }
            }
        }
    }

    private static void vanish(ServerLevel level, Entity shot) {
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, shot.getX(), shot.getY(), shot.getZ(), 8, 0.1, 0.1, 0.1, 0.1);
        shot.discard();
    }

    private static void push(Entity entity, Vec3 way) {
        Vec3 flat = way.multiply(1, 0, 1);
        flat = flat.lengthSqr() < 0.01 ? new Vec3(1, 0, 0) : flat.normalize();
        entity.setDeltaMovement(flat.x * PUSH, Math.max(entity.getDeltaMovement().y, 0.1), flat.z * PUSH);
        entity.hurtMarked = true;
    }

    /** Whoever gave a monster a name wants to keep it. Only helium makes the field strong enough for bosses. */
    boolean isUnwanted(Entity entity) {
        return entity instanceof Projectile projectile ? projectile.getOwner() instanceof Enemy
                : entity instanceof Enemy && entity.isAlive() && !entity.hasCustomName() && (!entity.getType().is(Tags.EntityTypes.BOSSES) || isBoss(entity) && holdsBosses());
    }

    /** The dragon goes where it likes: nothing pushes it. */
    static boolean isBoss(@Nullable Entity entity) {
        return entity != null && entity.getType().is(Tags.EntityTypes.BOSSES) && !(entity instanceof EnderDragon);
    }

    boolean holdsBosses() {
        return this.helium.getFluidAmount() >= DOSE;
    }

    /** Whether it keeps monsters in instead of out. */
    public boolean isCage() {
        return this.cage;
    }

    void turnAround() {
        this.cage = !this.cage;
        setChanged();
        this.level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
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
        return Component.translatable("message.rttc.projector." + (getBlockState().getValue(ProjectorBlock.LIT) ? this.cage ? "cage" : "on" : getBlockState().getValue(ProjectorBlock.POWERED) ? "off" : "no_power"));
    }

    @Override
    public void panel(Panel panel) {
        super.panel(panel);
        panel.tank(this.helium).button(() -> Component.translatable("message.rttc.projector." + (this.cage ? "keep_out" : "keep_in")), player -> turnAround());
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("helium", this.helium.writeToNBT(registries, new CompoundTag()));
        tag.putBoolean("cage", this.cage);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.helium.readFromNBT(registries, tag.getCompound("helium"));
        this.cage = tag.getBoolean("cage");
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("cage", this.cage);
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    void clientTick() {
        this.lastSize = this.size;
        this.size = Mth.clamp(this.size + (getBlockState().getValue(ProjectorBlock.LIT) ? GROWTH : -GROWTH), 0, 1);
    }

    public float size(float partialTick) {
        return Mth.lerp(partialTick, this.lastSize, this.size);
    }
}
