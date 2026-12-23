package io.github.nishiki001.rttc.content.grapple;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import io.github.nishiki001.rttc.registry.ModEntities;
import io.github.nishiki001.rttc.registry.ModItems;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Sits in a wall and pulls whoever threw it. As players move themselves, their own game does the pulling; the server decides how long. */
public class GrappleHook extends Entity {
    private static final EntityDataAccessor<Integer> OWNER = SynchedEntityData.defineId(GrappleHook.class, EntityDataSerializers.INT);
    /** In blocks a tick. */
    static final double SPEED = 0.9;
    /** From the feet to the hook, to the side and down: then they have arrived. */
    private static final double BESIDE = 1, BELOW = 0.3;
    /** At the end, to get over an edge. */
    private static final double HOP = 0.5, ONWARDS = 0.2;
    /** In ticks. CLIMB is how long it still pushes them onwards after the hop. */
    private static final int MOST = 60, STUCK = 10, CLIMB = 14;

    /** Ticks since they arrived, or -1. */
    private int hopped = -1;
    private double nearest = Double.MAX_VALUE;
    private int sinceNearer;
    /** From where they were at first, flat. */
    @Nullable
    private Vec3 onwards;
    /** The item, which wears out wherever its owner has put it since. Only on the server. */
    private ItemStack thrown = ItemStack.EMPTY;

    public GrappleHook(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.noCulling = true; // the rope can be in view while the hook isn't
    }

    GrappleHook(ServerLevel level, Player owner, Vec3 at) {
        this(ModEntities.GRAPPLE_HOOK.get(), level);
        this.entityData.set(OWNER, owner.getId());
        this.thrown = owner.getMainHandItem().is(ModItems.GRAPPLING_HOOK) ? owner.getMainHandItem() : owner.getOffhandItem();
        setPos(at);
    }

    @Nullable
    public Player owner() {
        return level().getEntity(this.entityData.get(OWNER)) instanceof Player player ? player : null;
    }

    @Override
    public void tick() {
        super.tick();
        Player owner = owner();
        if (!level().isClientSide && (owner == null || !holds(owner) || this.tickCount > MOST || this.hopped > CLIMB)) {
            letGo();
        } else if (owner != null) {
            if (this.onwards == null) {
                this.onwards = position().subtract(owner.position()).multiply(1, 0, 1).normalize();
            }
            if (this.hopped >= 0 || arrived(owner)) {
                this.hopped++;
            }
            if (!level().isClientSide) {
                owner.resetFallDistance();
            } else if (owner.isLocalPlayer()) {
                pull(owner);
            }
        }
    }

    /** The hook wears out now and not when it is thrown, or the last throw would let them fall. */
    void letGo() {
        Player owner = owner();
        if (owner != null && !isRemoved()) {
            this.thrown.hurtAndBreak(1, owner, owner.getOffhandItem() == this.thrown ? EquipmentSlot.OFFHAND : EquipmentSlot.MAINHAND);
        }
        discard();
    }

    /** The rope is only there until they arrive. */
    public boolean isTight() {
        return this.hopped < 0;
    }

    private static boolean holds(Player owner) {
        return owner.isAlive() && !owner.isSpectator() && !owner.isPassenger() && !owner.isShiftKeyDown() && owner.isHolding(ModItems.GRAPPLING_HOOK.get());
    }

    /** There, or something is in the way. */
    private boolean arrived(Player owner) {
        Vec3 way = position().subtract(owner.position());
        double left = way.length();
        if (left < this.nearest - 0.05) {
            this.nearest = left;
            this.sinceNearer = 0;
        }
        return way.horizontalDistance() < BESIDE && way.y < BELOW || ++this.sinceNearer > (level().isClientSide ? STUCK : 2 * STUCK); // the server hears of it later
    }

    /** Feet first to the hook, then up and onwards, so that they stand on the edge if it is in the topmost block. */
    private void pull(Player owner) {
        Vec3 way = position().subtract(owner.position());
        if (isTight()) {
            owner.setDeltaMovement(way.normalize().scale(Math.min(SPEED, way.length())));
        } else if (this.hopped == 0 || !owner.onGround()) {
            Vec3 onwards = this.onwards.scale(ONWARDS);
            owner.setDeltaMovement(onwards.x, this.hopped == 0 ? HOP : owner.getDeltaMovement().y, onwards.z);
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(OWNER, -1);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {}

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {}
}
