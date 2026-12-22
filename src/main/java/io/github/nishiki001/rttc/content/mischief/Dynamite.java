package io.github.nishiki001.rttc.content.mischief;

import io.github.nishiki001.rttc.registry.ModEntities;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** A small TNT that one throws. It bounces, or stays where it first touches something if it is sticky. */
public class Dynamite extends PrimedTnt implements ItemSupplier {
    private static final EntityDataAccessor<Boolean> STICKY = SynchedEntityData.defineId(Dynamite.class, EntityDataSerializers.BOOLEAN);
    static final int FUSE = 60;
    private static final float POWER = 3;

    @Nullable
    private LivingEntity thrower;

    public Dynamite(EntityType<? extends Dynamite> type, Level level) {
        super(type, level);
        this.blocksBuilding = false;
    }

    Dynamite(Level level, Vec3 from, Vec3 motion, boolean sticky, @Nullable LivingEntity thrower) {
        this(ModEntities.DYNAMITE.get(), level);
        setPos(from);
        setDeltaMovement(motion);
        setFuse(FUSE);
        this.entityData.set(STICKY, sticky);
        this.thrower = thrower;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(STICKY, false);
    }

    @Nullable
    @Override
    public LivingEntity getOwner() {
        return this.thrower;
    }

    @Override
    public ItemStack getItem() {
        return (this.entityData.get(STICKY) ? ModItems.STICKY_DYNAMITE : ModItems.DYNAMITE).toStack();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.entityData.get(STICKY) && (this.horizontalCollision || this.verticalCollision)) {
            setNoGravity(true);
            setDeltaMovement(Vec3.ZERO);
        }
    }

    @Override
    protected void explode() {
        Explosives.mine(this, POWER);
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("sticky", this.entityData.get(STICKY));
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(STICKY, tag.getBoolean("sticky"));
    }
}
