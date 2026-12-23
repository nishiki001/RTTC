package io.github.nishiki001.rttc.content.balloon;

import io.github.nishiki001.rttc.content.fluid.SeveralTanks;
import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.content.oil.DieselTank;
import io.github.nishiki001.rttc.kinetic.MachineFilling;
import io.github.nishiki001.rttc.machine.DrivenVehicle;
import io.github.nishiki001.rttc.mixin.LivingEntityAccessor;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModItems;
import javax.annotation.Nullable;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HasCustomInventoryScreen;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.wrapper.EmptyItemHandler;

/**
 * Four seats, a hold as big as a large chest, and two propellers on diesel. It stays at its height by itself. With hot air the engine has to run for that;
 * with helium, which it never loses, it costs nothing, and it is nearly twice as fast.
 */
public class Airship extends DrivenVehicle implements HasCustomInventoryScreen {
    public static final float WIDTH = 3.2F, HEIGHT = 5.6F;
    public static final int BUCKETS = 8, HELIUM = 8 * FluidType.BUCKET_VOLUME, SEATS = 4;
    private static final int ROWS = 6;
    /** Blocks a tick: 10 and 18 a second. */
    static final double HOT_AIR = 0.5, LIGHT = 0.9;
    private static final double BACKWARDS = 0.15, FASTER = 0.01, ASTRAY = 0.9;
    private static final double RISE = 0.2, RISE_LIGHT = 0.35, SINK = 0.3, DRIFT_DOWN = 0.1, UP_DOWN = 0.015;
    private static final float TURN = 2, TURN_FASTER = 0.25F;
    /** So far above the highest blocks the air gets too thin. */
    private static final int CEILING = 64;
    private static final double SEAT = 0.3, SIDE = 0.35, FRONT = 0.75, ROW = 0.85;
    private static final float SPIN_IDLE = 0.35F, SPIN = 1.2F;
    private static final int KNOCK_INTERVAL = 4;
    private static final double REACH = 8;
    private static final EntityDataAccessor<Boolean> FUELLED = SynchedEntityData.defineId(Airship.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> FULL = SynchedEntityData.defineId(Airship.class, EntityDataSerializers.BOOLEAN);
    private final DieselTank diesel = new DieselTank(BUCKETS);
    private final FluidTank helium = new FluidTank(HELIUM, fluid -> fluid.is(ModFluids.HELIUM));
    /** For pumps and players. */
    public final IFluidHandler tanks = SeveralTanks.of(this.diesel.inlet, TankAccess.fillOnly(this.helium));
    public final SimpleContainer cargo = new SimpleContainer(ROWS * 9) {
        @Override
        public boolean stillValid(Player player) {
            return isAlive() && player.canInteractWithEntity(Airship.this, REACH);
        }
    };
    /** The pilot's own game sets it: there is no key for it that the server hears of. */
    private boolean sinking;
    private float turning;
    /** On the client, in radians. */
    private float propellers, oldPropellers;

    public Airship(EntityType<? extends Airship> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(FUELLED, false);
        builder.define(FULL, false);
    }

    /** So that servers which forbid flying leave its pilot alone. */
    @Override
    public boolean isNoGravity() {
        return true;
    }

    public void setSinking(boolean sinking) {
        this.sinking = sinking;
    }

    @Override
    public SoundEvent horn() {
        return SoundEvents.NOTE_BLOCK_DIDGERIDOO.value();
    }

    private static boolean isJumping(Player pilot) {
        return ((LivingEntityAccessor) pilot).rttc$isJumping();
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            animate();
        } else {
            burn(getControllingPassenger() instanceof Player pilot ? pilot : null);
        }
    }

    @Override
    protected void drive(@Nullable Player pilot) {
        boolean runs = pilot != null && this.entityData.get(FUELLED), light = this.entityData.get(FULL);
        this.turning = Mth.approach(this.turning, runs ? -pilot.xxa * TURN : 0, TURN_FASTER);
        this.turned = this.turning;
        setYRot(getYRot() + this.turned);
        double up = isInWater() || runs && isJumping(pilot) && getY() < level().getMaxBuildHeight() + CEILING ? light ? RISE_LIGHT : RISE
                : pilot != null && this.sinking ? -SINK : runs || pilot != null && light ? 0 : -DRIFT_DOWN;
        setDeltaMovement(fly(getDeltaMovement(), heading(), runs ? pilot.zza : 0, up, light ? LIGHT : HOT_AIR));
        if (pilot != null || !onGround() || getDeltaMovement().horizontalDistanceSqr() > 1.0E-6) {
            move(MoverType.SELF, getDeltaMovement());
        }
    }

    /** How it moves in the next tick: ahead from -1 to 1, up in blocks a tick. */
    static Vec3 fly(Vec3 motion, Vec3 heading, float ahead, double up, double fastest) {
        double speed = motion.x * heading.x + motion.z * heading.z, wanted = ahead > 0 ? ahead * fastest : ahead * BACKWARDS;
        Vec3 astray = new Vec3(motion.x - heading.x * speed, 0, motion.z - heading.z * speed).scale(ASTRAY);
        speed += Mth.clamp(wanted - speed, -FASTER, FASTER);
        return new Vec3(heading.x * speed + astray.x, motion.y + Mth.clamp(up - motion.y, -UP_DOWN, UP_DOWN), heading.z * speed + astray.z);
    }

    /** The server sees which keys the pilot holds. */
    private void burn(@Nullable Player pilot) {
        if (pilot != null && (!isFull() && !onGround() || Math.abs(pilot.zza) > 0.01F || Math.abs(pilot.xxa) > 0.01F || isJumping(pilot))) {
            this.diesel.burn();
        }
        this.entityData.set(FUELLED, !this.diesel.isEmpty());
        this.entityData.set(FULL, isFull());
    }

    private boolean isFull() {
        return this.helium.getSpace() == 0;
    }

    private void animate() {
        this.oldPropellers = this.propellers;
        if (getControllingPassenger() == null || !this.entityData.get(FUELLED)) {
            return;
        }
        double speed = position().subtract(this.xo, this.yo, this.zo).dot(heading());
        this.propellers += SPIN_IDLE + (float) speed * SPIN;
        if (this.tickCount % KNOCK_INTERVAL == 0) {
            level().playLocalSound(this, SoundEvents.PISTON_CONTRACT, SoundSource.NEUTRAL, 0.05F, (float) (0.5 + Math.min(1, Math.abs(speed))));
        }
        if (this.random.nextInt(4) == 0) {
            Vec3 exhaust = position().add(heading().scale(-1.6)).add(0, 0.8, 0);
            level().addParticle(ParticleTypes.SMOKE, exhaust.x, exhaust.y, exhaust.z, 0, 0, 0);
        }
    }

    public float propellers(float partialTick) {
        return Mth.lerp(partialTick, this.oldPropellers, this.propellers);
    }

    /** Colour, fuel, the hold, or a seat. */
    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (paint(player, stack) || MachineFilling.use(stack, level(), player, hand, this.tanks, EmptyItemHandler.INSTANCE).consumesAction()) {
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (level().isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (player.isSecondaryUseActive()) {
            openCustomInventoryScreen(player);
            return InteractionResult.CONSUME;
        }
        if (!player.startRiding(this)) {
            return InteractionResult.PASS;
        }
        player.displayClientMessage(status(), true);
        return InteractionResult.CONSUME;
    }

    @Override
    public void openCustomInventoryScreen(Player player) {
        player.openMenu(new SimpleMenuProvider((id, inventory, p) -> ChestMenu.sixRows(id, inventory, this.cargo), getDisplayName()));
        player.displayClientMessage(status(), true);
    }

    Component status() {
        return Component.translatable("message.rttc.airship." + (isFull() ? "light" : "hot_air"), this.diesel.buckets(), BUCKETS, this.helium.getFluidAmount() / FluidType.BUCKET_VOLUME, HELIUM / FluidType.BUCKET_VOLUME);
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return getPassengers().size() < SEATS;
    }

    /** Two and two; the pilot in front on the left. */
    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity entity, EntityDimensions dimensions, float partialTick) {
        int seat = Math.max(0, getPassengers().indexOf(entity));
        return new Vec3(seat % 2 == 0 ? SIDE : -SIDE, SEAT, FRONT - seat / 2 * ROW).yRot(-getYRot() * Mth.DEG_TO_RAD);
    }

    /** It always comes down gently, but vanilla would count every block for those in it. */
    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    /** As with vanilla's boats with a chest. */
    @Override
    public void remove(RemovalReason reason) {
        if (!level().isClientSide && reason.shouldDestroy()) {
            Containers.dropContents(level(), this, this.cargo);
        }
        super.remove(reason);
    }

    @Override
    protected Item getDropItem() {
        return ModItems.AIRSHIP.get();
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        this.diesel.save(tag, registryAccess());
        tag.put("helium", this.helium.writeToNBT(registryAccess(), new CompoundTag()));
        ContainerHelper.saveAllItems(tag, this.cargo.getItems(), registryAccess());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.diesel.load(tag, registryAccess());
        this.helium.readFromNBT(registryAccess(), tag.getCompound("helium"));
        ContainerHelper.loadAllItems(tag, this.cargo.getItems(), registryAccess());
    }

    /** The hull is longer than what bumps into things. */
    @Override
    public AABB getBoundingBoxForCulling() {
        return getBoundingBox().inflate(3, 0.5, 3);
    }
}
