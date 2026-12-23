package io.github.nishiki001.rttc.content.rail;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.List;
import java.util.Objects;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.world.chunk.TicketController;
import org.jetbrains.annotations.Nullable;

/**
 * Pulls or pushes the {@link Train} it belongs to. While it is switched on and has fuel it keeps the chunks around it loaded, or a train
 * would stop as soon as nobody is near.
 */
public abstract class Locomotive extends RailCart {
    public static final TicketController TICKETS = new TicketController(RTTC.id("locomotive"),
            (level, tickets) -> Trains.in(level).check(tickets));
    private static final EntityDataAccessor<Boolean> RUNNING = SynchedEntityData.defineId(Locomotive.class, EntityDataSerializers.BOOLEAN);
    /** Whether it pulled in the last second. */
    private static final EntityDataAccessor<Boolean> PULLING = SynchedEntityData.defineId(Locomotive.class, EntityDataSerializers.BOOLEAN);
    /** Where its front points, in degrees like a player's. */
    private static final EntityDataAccessor<Float> HEADING = SynchedEntityData.defineId(Locomotive.class, EntityDataSerializers.FLOAT);
    /** 0 is none, then as in {@link DyeColor}. */
    private static final EntityDataAccessor<Integer> COLOR = SynchedEntityData.defineId(Locomotive.class, EntityDataSerializers.INT);
    private static final double SEAT_BACK = 0.3, SEAT_HEIGHT = 0.25;
    /** The cosine of nearly a right angle. */
    private static final double UNCLEAR = 0.3;

    private long lastPull = -1;
    /** The item with its {@link Schedule}, and which of the stops comes next. */
    private ItemStack schedule = ItemStack.EMPTY;
    private int stop;
    /** The chunk around which chunks are kept loaded, or null. */
    @Nullable
    private ChunkPos loaded;

    protected Locomotive(EntityType<?> type, Level level) {
        super(type, level);
    }

    /** Whether it could pull for another tick. */
    protected abstract boolean hasFuel();

    /** Uses what one tick of pulling takes; only called if {@link #hasFuel} says that there is something. */
    protected abstract void useFuel();

    /** Fills it with what somebody holds. */
    protected abstract boolean fill(Player player, InteractionHand hand);

    protected abstract SoundEvent horn();

    /** On the client, every tick while it pulls. */
    protected abstract void puff();

    /** Shown when somebody starts or stops it. */
    abstract Component status();

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(RUNNING, false);
        builder.define(PULLING, false);
        builder.define(HEADING, 0F);
        builder.define(COLOR, 0);
    }

    public boolean isRunning() {
        return this.entityData.get(RUNNING);
    }

    /** Where its schedule sends it, or null without one. */
    @Nullable
    Schedule.Stop nextStop() {
        List<Schedule.Stop> stops = this.schedule.getOrDefault(ModDataComponents.SCHEDULE, Schedule.NONE).stops();
        return stops.isEmpty() ? null : stops.get(this.stop % stops.size());
    }

    /** It is done at this stop. */
    void goOn() {
        this.stop = (this.stop + 1) % this.schedule.getOrDefault(ModDataComponents.SCHEDULE, Schedule.NONE).stops().size();
    }

    /** Puts another one in, or none, and returns the one that was there. */
    ItemStack exchange(ItemStack schedule) {
        ItemStack before = this.schedule;
        this.schedule = schedule;
        this.stop = 0;
        return before;
    }

    /** Whether it has pulled just now. */
    boolean isPulling() {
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
            this.level().playSound(null, blockPosition(), horn(), SoundSource.NEUTRAL, 0.25F, 1.3F);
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

    /**
     * Turns with the train, which goes this way here, and returns where its front points then. A fast one takes a curve in one tick; at a right angle only the
     * way that it went before tells whether it looks forwards or backwards.
     */
    Vec3 follow(Vec3 before, Vec3 way) {
        Vec3 heading = heading();
        if (way.equals(Vec3.ZERO)) {
            return heading;
        }
        double same = way.dot(heading);
        if (Math.abs(same) < UNCLEAR) {
            same = before.dot(heading);
        }
        Vec3 turned = same < 0 ? way.scale(-1) : way;
        if (turned.dot(heading) < 0.999) {
            turn(turned);
        }
        return turned;
    }

    void turn(Vec3 heading) {
        this.entityData.set(HEADING, (float) Math.toDegrees(Mth.atan2(-heading.x, heading.z)));
    }

    /** One tick of driving; more than once in a tick costs nothing. */
    boolean burn() {
        if (this.lastPull == this.level().getGameTime()) {
            return true;
        }
        if (!isRunning() || !hasFuel()) {
            return false;
        }
        useFuel();
        this.lastPull = this.level().getGameTime();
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
            this.entityData.set(PULLING, isPulling());
            keepLoaded(level, isRunning() && hasFuel() ? chunkPosition() : null);
        } else if (this.entityData.get(PULLING)) {
            puff();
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
            spawnAtLocation(exchange(ItemStack.EMPTY));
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
        ItemStack held = player.getItemInHand(hand);
        boolean gives = held.is(ModItems.TRAIN_SCHEDULE);
        if (gives || held.is(ModItems.WRENCH) && (client || !this.schedule.isEmpty())) { // the wrench takes it out
            if (!client) {
                ItemStack before = exchange(gives ? held.split(1) : ItemStack.EMPTY);
                if (!before.isEmpty()) {
                    player.getInventory().placeItemBackInInventory(before);
                }
                this.level().playSound(null, blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.NEUTRAL, 1, 1);
                player.displayClientMessage(nextStop() != null ? Trains.describe(this) : Component.translatable("message.rttc.schedule." + (gives ? "empty" : "taken")), true);
            }
            return InteractionResult.sidedSuccess(client);
        }
        if (fill(player, hand)) {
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
            player.displayClientMessage(isRunning() && hasFuel() ? Trains.describe(this) : status(), true);
        }
        return InteractionResult.sidedSuccess(client);
    }

    /** The driver stands behind the boiler. */
    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions dimensions, float partialTick) {
        return heading().scale(-SEAT_BACK).add(0, seatHeight(), 0);
    }

    protected double seatHeight() {
        return SEAT_HEIGHT;
    }

    @Override
    public Type getMinecartType() {
        return Type.FURNACE;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("running", isRunning());
        tag.putInt("color", color());
        if (!this.schedule.isEmpty()) {
            tag.put("schedule", this.schedule.save(registryAccess()));
            tag.putInt("stop", this.stop);
        }
        tag.putFloat("heading", this.entityData.get(HEADING));
        if (this.loaded != null) {
            tag.putLong("loaded", this.loaded.toLong());
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(RUNNING, tag.getBoolean("running"));
        setColor(Mth.clamp(tag.getInt("color"), 0, DyeColor.values().length));
        this.entityData.set(HEADING, tag.getFloat("heading"));
        this.schedule = ItemStack.parseOptional(registryAccess(), tag.getCompound("schedule"));
        this.stop = Math.max(0, tag.getInt("stop"));
        this.loaded = tag.contains("loaded") ? new ChunkPos(tag.getLong("loaded")) : null;
    }
}
