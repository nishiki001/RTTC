package io.github.nishiki001.rttc.content.road;

import io.github.nishiki001.rttc.mixin.LivingEntityAccessor;
import io.github.nishiki001.rttc.content.oil.DieselTank;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import io.github.nishiki001.rttc.kinetic.MachineFilling;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.wrapper.EmptyItemHandler;

/** Two seats and a diesel engine. As with vanilla's boats the driver's own game moves it. It goes where it points, up single blocks, and is only fast on asphalt. */
public class RoadCar extends WheeledVehicle implements Hitch.Owner {
    public static final float WIDTH = 1.4F, HEIGHT = 1.1F;
    public static final int BUCKETS = 4;
    private static final EntityDataAccessor<Boolean> FUELLED = SynchedEntityData.defineId(RoadCar.class, EntityDataSerializers.BOOLEAN);
    private static final int KNOCK_INTERVAL = 4;
    private static final double SEAT = 0.5, SIDE = 0.28, BACK = -0.25;

    private static final double HOOK = 1.4;
    private final Hitch hitch = new Hitch(this, HOOK);
    private boolean wasPressed;
    private final DieselTank tank = new DieselTank(BUCKETS);
    public final IFluidHandler diesel = this.tank.inlet;
    public RoadCar(EntityType<? extends RoadCar> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(FUELLED, false);
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide) {
            burn();
            boolean pressed = getControllingPassenger() instanceof ServerPlayer driver && ((LivingEntityAccessor) driver).rttc$isJumping();
            if (pressed && !this.wasPressed) {
                jumped((ServerPlayer) getControllingPassenger());
            }
            this.wasPressed = pressed;
        }
        this.hitch.moved();
    }

    @Override
    public Hitch hitch() {
        return this.hitch;
    }

    @Override
    public SoundEvent horn() {
        return SoundEvents.NOTE_BLOCK_BIT.value();
    }

    /** On the server, when the driver has pressed the key for jumping. */
    protected void jumped(ServerPlayer driver) {}

    protected final boolean isFuelled() {
        return this.entityData.get(FUELLED);
    }

    /** The server sees which keys the driver holds. */
    private void burn() {
        LivingEntity driver = getControllingPassenger();
        if (driver != null && (runsUnderWater() || !isInWater()) && works(driver)) {
            for (int i = 0; i < thirst(); i++) {
                this.tank.burn();
            }
        }
        this.entityData.set(FUELLED, !this.tank.isEmpty());
    }

    /** Everything that can be filled into it, for players, pumps and pipes. */
    public IFluidHandler inlet() {
        return this.diesel;
    }

    /** Whether the engine has something to do. */
    protected boolean works(LivingEntity driver) {
        return Math.abs(driver.zza) > 0.01F || Math.abs(driver.xxa) > 0.01F && runsUnderWater();
    }

    /** Whether the engine doesn't mind water. Such a one also drives to the side. */
    protected boolean runsUnderWater() {
        return false;
    }

    /** Where its smoke comes out: to the left, up and ahead of its middle. */
    protected Vec3 exhaust() {
        return new Vec3(0, 0.3, -1.3);
    }

    /** How many cars would burn as much. */
    protected int thirst() {
        return 1;
    }

    @Override
    protected void animate(double moved) {
        super.animate(moved);
        if (getControllingPassenger() == null || !isFuelled()) {
            return;
        }
        if (this.tickCount % KNOCK_INTERVAL == 0) {
            level().playLocalSound(this, SoundEvents.PISTON_CONTRACT, SoundSource.NEUTRAL, 0.05F, (float) (0.6 + Math.min(1, Math.abs(moved))));
        }
        if (this.random.nextInt(4) == 0) {
            Vec3 exhaust = position().add(exhaust().yRot(-getYRot() * Mth.DEG_TO_RAD));
            level().addParticle(ParticleTypes.SMOKE, exhaust.x, exhaust.y, exhaust.z, 0, 0.02, 0);
        }
    }

    @Override
    protected boolean runs() {
        return isFuelled() && !isInWater();
    }

    /** Colour, fuel, or a seat. */
    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (paint(player, stack)) {
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (MachineFilling.use(stack, level(), player, hand, inlet(), EmptyItemHandler.INSTANCE).consumesAction()) {
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (player.isSecondaryUseActive()) {
            if (!level().isClientSide && hand == InteractionHand.MAIN_HAND) {
                look(player);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (level().isClientSide) {
            return InteractionResult.SUCCESS;
        }
        return player.startRiding(this) ? InteractionResult.CONSUME : InteractionResult.PASS;
    }

    /** Somebody sneaks and clicks. */
    protected void look(Player player) {
        player.displayClientMessage(status(), true);
    }

    Component status() {
        return Component.translatable("message.rttc.road_car." + (this.tank.isEmpty() ? "empty" : "fuel"), this.tank.getFluidAmount(), this.tank.getCapacity());
    }

    /** The driver sits on the left. */
    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity entity, EntityDimensions dimensions, float partialTick) {
        return new Vec3(getPassengers().indexOf(entity) == 1 ? -SIDE : SIDE, SEAT, BACK).yRot(-getYRot() * Mth.DEG_TO_RAD);
    }

    @Override
    protected Item getDropItem() {
        return ModItems.ROAD_CAR.get();
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        this.tank.save(tag, registryAccess());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.tank.load(tag, registryAccess());
    }
}
