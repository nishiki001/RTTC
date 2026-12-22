package io.github.nishiki001.rttc.content.rail;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.content.steam.CoalBunker;
import io.github.nishiki001.rttc.kinetic.MachineFilling;
import io.github.nishiki001.rttc.registry.ModItems;
import io.github.nishiki001.rttc.registry.ModSounds;
import java.util.Locale;
import java.util.Objects;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.world.chunk.TicketController;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.Nullable;

/**
 * Pulls or pushes the {@link Train} it belongs to. While it is switched on and has fuel it keeps the chunks around it loaded, or a train
 * would stop as soon as nobody is near.
 */
public class Locomotive extends RailCart {
    public static final TicketController TICKETS = new TicketController(RTTC.id("locomotive"),
            (level, tickets) -> Trains.in(level).check(tickets));
    public static final int BUCKETS = 8;
    /** Ticks of driving for 1 mB of water: a bucket for 100 seconds, which is 800 blocks. */
    private static final int WATER_TICKS = 2;
    private static final int CHUFF_INTERVAL = 8;
    private static final EntityDataAccessor<Boolean> RUNNING = SynchedEntityData.defineId(Locomotive.class, EntityDataSerializers.BOOLEAN);
    /** Whether steam comes out: it pulled in the last second. */
    private static final EntityDataAccessor<Boolean> STEAMING = SynchedEntityData.defineId(Locomotive.class, EntityDataSerializers.BOOLEAN);
    /** Where its front points, in degrees like a player's. */
    private static final EntityDataAccessor<Float> HEADING = SynchedEntityData.defineId(Locomotive.class, EntityDataSerializers.FLOAT);
    /** 0 is none, then as in {@link DyeColor}. */
    private static final EntityDataAccessor<Integer> COLOR = SynchedEntityData.defineId(Locomotive.class, EntityDataSerializers.INT);
    private static final double SEAT_BACK = 0.3, SEAT_HEIGHT = 0.25;

    public final CoalBunker fuel = new CoalBunker(() -> {});
    private final FluidTank tank = new FluidTank(BUCKETS * FluidType.BUCKET_VOLUME, f -> f.is(FluidTags.WATER));
    /** For pumps and pipes. */
    public final IFluidHandler water = TankAccess.fillOnly(this.tank);
    private int burning, driven;
    private long lastPull = -1;
    /** The chunk around which chunks are kept loaded, or null. */
    @Nullable
    private ChunkPos loaded;

    public Locomotive(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(RUNNING, false);
        builder.define(STEAMING, false);
        builder.define(HEADING, 0F);
        builder.define(COLOR, 0);
    }

    public boolean isRunning() {
        return this.entityData.get(RUNNING);
    }

    /** Whether it has pulled just now. */
    boolean isSteaming() {
        return this.lastPull >= 0 && this.level().getGameTime() - this.lastPull < 20;
    }

    public int color() {
        return this.entityData.get(COLOR);
    }

    void setColor(int color) {
        this.entityData.set(COLOR, color);
    }

    public Vec3 heading() {
        return Vec3.directionFromRotation(0, this.entityData.get(HEADING));
    }

    /** Off it goes, towards where that looks. */
    void start(float yaw) {
        if (!isRunning()) {
            this.level().playSound(null, blockPosition(), ModSounds.STEAM_WHISTLE.get(), SoundSource.NEUTRAL, 0.25F, 1.3F);
        }
        this.entityData.set(HEADING, yaw);
        setRunning(true);
        Trains.drive(this);
    }

    void setRunning(boolean running) {
        this.entityData.set(RUNNING, running);
    }

    /** Goes on the other way. */
    void turnAround() {
        this.entityData.set(HEADING, this.entityData.get(HEADING) + 180);
    }

    void stop() {
        setRunning(false);
        Trains.drive(this);
    }

    /** Turns with the rails, which lead this way or the opposite way here, and returns where its front points then. */
    Vec3 follow(Vec3 rails) {
        Vec3 heading = heading();
        if (rails.equals(Vec3.ZERO)) {
            return heading;
        }
        Vec3 turned = rails.dot(heading) < 0 ? rails.scale(-1) : rails;
        if (turned.dot(heading) < 0.999) {
            this.entityData.set(HEADING, (float) Math.toDegrees(Mth.atan2(-turned.x, turned.z)));
        }
        return turned;
    }

    /** One tick of driving; more than once in a tick costs nothing. */
    boolean burn() {
        if (this.lastPull == this.level().getGameTime()) {
            return true;
        }
        if (!isRunning() || this.tank.isEmpty() || this.burning <= 0 && (this.burning = this.fuel.burnOne()) <= 0) {
            return false;
        }
        this.burning--;
        this.lastPull = this.level().getGameTime();
        if (++this.driven >= WATER_TICKS) {
            this.driven = 0;
            this.tank.drain(1, IFluidHandler.FluidAction.EXECUTE);
        }
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level() instanceof ServerLevel level) {
            if (getFirstPassenger() instanceof Player driver && driver.zza != 0) {
                if (driver.zza > 0) {
                    start(driver.getYRot());
                } else {
                    stop();
                }
            }
            this.entityData.set(STEAMING, isSteaming());
            boolean load = isRunning() && !this.tank.isEmpty() && (this.burning > 0 || this.fuel.count() > 0);
            keepLoaded(level, load ? chunkPosition() : null);
        } else if (this.entityData.get(STEAMING)) {
            Vec3 chimney = position().add(heading().scale(0.4)).add(0, 1.3, 0);
            this.level().addParticle(this.random.nextInt(3) == 0 ? ParticleTypes.LARGE_SMOKE : ParticleTypes.CLOUD, chimney.x, chimney.y, chimney.z, 0, 0.05, 0);
            if (this.tickCount % CHUFF_INTERVAL == 0) {
                this.level().playLocalSound(this, SoundEvents.FIRE_EXTINGUISH, SoundSource.NEUTRAL, 0.06F, 0.6F);
            }
        }
    }

    private void keepLoaded(ServerLevel level, @Nullable ChunkPos center) {
        if (Objects.equals(center, this.loaded)) {
            return;
        }
        ChunkPos before = this.loaded;
        this.loaded = center;
        if (center != null) { // first, so that no chunk is dropped in between
            ChunkPos.rangeClosed(center, 1).forEach(c -> TICKETS.forceChunk(level, this, c.x, c.z, true, true));
        }
        if (before != null) {
            ChunkPos.rangeClosed(before, 1).filter(c -> center == null || c.getChessboardDistance(center) > 1)
                    .forEach(c -> TICKETS.forceChunk(level, this, c.x, c.z, false, true));
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        if (reason.shouldDestroy() && this.level() instanceof ServerLevel level) {
            keepLoaded(level, null);
        }
        super.remove(reason);
    }

    @Override
    protected void removeAfterChangingDimensions() {
        keepLoaded((ServerLevel) this.level(), null);
        super.removeAfterChangingDimensions();
    }

    /** What this one kept loaded was in the other dimension. */
    @Override
    public void restoreFrom(Entity entity) {
        super.restoreFrom(entity);
        this.loaded = null;
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        InteractionResult result = super.interact(player, hand);
        if (result.consumesAction()) {
            return result;
        }
        boolean client = this.level().isClientSide;
        DyeColor dye = DyeColor.getColor(player.getItemInHand(hand));
        if (dye != null) {
            if (!client && color() != dye.getId() + 1) {
                setColor(dye.getId() + 1);
                player.getItemInHand(hand).consume(1, player);
            }
            return InteractionResult.sidedSuccess(client);
        }
        if (MachineFilling.use(player.getItemInHand(hand), this.level(), player, hand, this.water, this.fuel).consumesAction()) {
            return InteractionResult.sidedSuccess(client);
        }
        if (!player.isSecondaryUseActive()) {
            return isVehicle() || !client && !player.startRiding(this) ? InteractionResult.PASS : InteractionResult.sidedSuccess(client);
        }
        if (!client) {
            if (isRunning()) {
                stop();
            } else {
                start(player.getYRot());
            }
            player.displayClientMessage(status(), true);
        }
        return InteractionResult.sidedSuccess(client);
    }

    Component status() {
        String key = this.tank.isEmpty() ? "no_water" : this.burning <= 0 && this.fuel.count() == 0 ? "no_fuel" : isRunning() ? "on" : "off";
        return Component.translatable("message.rttc.locomotive." + key, this.fuel.count(),
                String.format(Locale.ROOT, "%.1f", this.tank.getFluidAmount() / (float) FluidType.BUCKET_VOLUME), BUCKETS);
    }

    /** The driver stands behind the boiler. */
    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions dimensions, float partialTick) {
        return heading().scale(-SEAT_BACK).add(0, SEAT_HEIGHT, 0);
    }

    @Override
    public Type getMinecartType() {
        return Type.FURNACE;
    }

    @Override
    protected Item getDropItem() {
        return ModItems.LOCOMOTIVE.get();
    }

    @Override
    protected void dropContents() {
        spawnAtLocation(this.fuel.getStackInSlot(0).copy());
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.put("fuel", this.fuel.serializeNBT(registryAccess()));
        tag.put("water", this.tank.writeToNBT(registryAccess(), new CompoundTag()));
        tag.putInt("burning", this.burning);
        tag.putBoolean("running", isRunning());
        tag.putInt("color", color());
        tag.putFloat("heading", this.entityData.get(HEADING));
        if (this.loaded != null) {
            tag.putLong("loaded", this.loaded.toLong());
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.fuel.deserializeNBT(registryAccess(), tag.getCompound("fuel"));
        this.tank.readFromNBT(registryAccess(), tag.getCompound("water"));
        this.burning = tag.getInt("burning");
        this.entityData.set(RUNNING, tag.getBoolean("running"));
        setColor(Mth.clamp(tag.getInt("color"), 0, DyeColor.values().length));
        this.entityData.set(HEADING, tag.getFloat("heading"));
        this.loaded = tag.contains("loaded") ? new ChunkPos(tag.getLong("loaded")) : null;
    }
}
