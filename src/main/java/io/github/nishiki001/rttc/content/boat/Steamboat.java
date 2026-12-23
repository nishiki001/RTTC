package io.github.nishiki001.rttc.content.boat;

import io.github.nishiki001.rttc.registry.ModEntities;
import io.github.nishiki001.rttc.registry.ModItems;
import io.github.nishiki001.rttc.registry.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.ChestBoat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * A boat with a chest that goes twice as fast while it has coal in there. The server burns the coal and says whether there is steam; the pilot's client,
 * which moves every boat, then pushes harder.
 */
public class Steamboat extends ChestBoat {
    public static final float WIDTH = 1.75F, HEIGHT = 0.6F;
    private static final EntityDataAccessor<Boolean> STEAMING = SynchedEntityData.defineId(Steamboat.class, EntityDataSerializers.BOOLEAN);
    /** On top of the 0.04 that vanilla's boats have. */
    private static final double PUSH = 0.05;
    /** Of the paddle wheels, in blocks. */
    private static final double RADIUS = 0.5;
    private static final double DECK = 0.5, SEAT = -0.55, FUNNEL = 0.6, FUNNEL_HEIGHT = 1.6;
    private static final int CHUFF_INTERVAL = 8;

    private int burning;
    /** On the client, in radians. */
    private float wheels, oldWheels;

    public Steamboat(EntityType<? extends Steamboat> type, Level level) {
        super(type, level);
    }

    static Steamboat at(Level level, Vec3 place, float yaw) {
        Steamboat boat = new Steamboat(ModEntities.STEAMBOAT.get(), level);
        boat.setPos(place);
        boat.setYRot(yaw);
        boat.setOldPosAndRot();
        return boat;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(STEAMING, false);
    }

    public boolean isSteaming() {
        return this.entityData.get(STEAMING);
    }

    /** Both paddles move when the pilot goes ahead. */
    private boolean isGoingAhead() {
        return getControllingPassenger() instanceof Player && getPaddleState(PADDLE_LEFT) && getPaddleState(PADDLE_RIGHT);
    }

    @Override
    public void tick() {
        if (!level().isClientSide) {
            boolean steaming = isGoingAhead() && isInWater() && (this.burning > 0 || light());
            this.burning -= steaming ? 1 : 0;
            this.entityData.set(STEAMING, steaming);
        } else if (isSteaming() && isControlledByLocalInstance() && isGoingAhead() && isInWater()) {
            setDeltaMovement(getDeltaMovement().add(ahead().scale(PUSH)));
        }
        super.tick();
        if (level().isClientSide) {
            this.oldWheels = this.wheels;
            this.wheels += (float) (position().subtract(this.xo, this.yo, this.zo).dot(ahead()) / RADIUS);
            if (isSteaming()) {
                puff();
            }
        }
    }

    /** Takes the next piece of coal out of the chest. */
    private boolean light() {
        for (int slot = 0; slot < getContainerSize(); slot++) {
            ItemStack stack = getItem(slot);
            if (stack.is(ModTags.BOILER_FUEL) && stack.getBurnTime(RecipeType.SMELTING) > 0) {
                this.burning = stack.getBurnTime(RecipeType.SMELTING);
                removeItem(slot, 1);
                return true;
            }
        }
        return false;
    }

    private Vec3 ahead() {
        return Vec3.directionFromRotation(0, getYRot());
    }

    private void puff() {
        Vec3 funnel = position().add(ahead().scale(FUNNEL)).add(0, FUNNEL_HEIGHT, 0);
        level().addParticle(this.random.nextInt(3) == 0 ? ParticleTypes.LARGE_SMOKE : ParticleTypes.CLOUD, funnel.x, funnel.y, funnel.z, 0, 0.05, 0);
        if (this.tickCount % CHUFF_INTERVAL == 0) {
            level().playLocalSound(this, SoundEvents.FIRE_EXTINGUISH, SoundSource.NEUTRAL, 0.06F, 0.6F);
        }
    }

    public float wheels(float partialTick) {
        return Mth.lerp(partialTick, this.oldWheels, this.wheels);
    }

    /** Vanilla's boats break to planks when they fall. This one is made of iron. */
    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
        if (onGround) {
            resetFallDistance();
        }
        super.checkFallDamage(y, onGround, state, pos);
    }

    /** Nobody rows while the engine runs. */
    @Nullable
    @Override
    protected SoundEvent getPaddleSound() {
        return isSteaming() ? null : super.getPaddleSound();
    }

    /** On the deck behind the boiler. */
    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity entity, EntityDimensions dimensions, float partialTick) {
        return new Vec3(0, DECK, SEAT).yRot(-getYRot() * Mth.DEG_TO_RAD);
    }

    @Override
    public Item getDropItem() {
        return ModItems.STEAMBOAT.get();
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("burning", this.burning);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.burning = tag.getInt("burning");
    }
}
