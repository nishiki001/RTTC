package io.github.nishiki001.rttc.content.road;

import io.github.nishiki001.rttc.registry.ModItems;
import io.github.nishiki001.rttc.registry.ModTags;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;

/**
 * As big as a house: a wheel of buckets on a boom that swings from side to side and takes whole hills away. Server and client swing it
 * by themselves; the server only tells when it starts and stops, and where it was then.
 */
public class Excavator extends EarthMover {
    public static final float WIDTH = 4.8F, HEIGHT = 6.4F;
    /** From its middle to that of the wheel, how high that is, and how far the buckets reach. */
    public static final double BOOM = 9, HUB = 3.5, WHEEL = 3.6;
    /** Blocks a tick: 3 and 0.7 a second. */
    private static final double FAST = 0.15, WORKING = 0.035;
    /** Degrees to each side, and ticks for there and back. */
    private static final float SWING = 30;
    private static final int PERIOD = 200;
    /** Blocks above the floor that it takes, how many at most in one look, and where it begins in front of its middle. */
    private static final int HIGH = 7, MOST = 20;
    private static final double NEAR = 2.6;
    /** Half the width of the wheel; and of the way that it keeps free for itself, and how far that reaches. */
    private static final double WIDE = 1.6, WAY = 2.9, WAY_END = 5;
    private static final float SPIN = 0.09F;
    private static final int NOISE_INTERVAL = 16;
    /** Of the driver, in the cab on the top. */
    private static final Vec3 SEAT = new Vec3(0, 4.55, -0.25);

    /** Where in its swing it is, in ticks, or -1 - that while it stands still. */
    private static final EntityDataAccessor<Integer> SWINGS = SynchedEntityData.defineId(Excavator.class, EntityDataSerializers.INT);
    private int phase;
    private int dug;
    /** On the client. */
    private float swing, oldSwing, spin, oldSpin, speed;

    public Excavator(EntityType<? extends Excavator> type, Level level) {
        super(type, level, LARGE);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SWINGS, -1);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (key.equals(SWINGS)) {
            int told = this.entityData.get(SWINGS);
            this.phase = told < 0 ? -1 - told : told;
        }
    }

    private boolean works() {
        return this.entityData.get(SWINGS) >= 0;
    }

    @Override
    protected void setWorking(boolean works) {
        if (works != works()) {
            this.entityData.set(SWINGS, works ? this.phase : -1 - this.phase);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (works()) {
            this.phase = (this.phase + 1) % PERIOD;
        }
        if (level().isClientSide) {
            this.oldSwing = this.swing;
            this.swing = angle();
            this.speed = Mth.approach(this.speed, works() ? SPIN : 0, SPIN / 20);
            this.oldSpin = this.spin;
            this.spin += this.speed;
            if (works() && this.tickCount % NOISE_INTERVAL == 0) {
                level().playLocalSound(this, SoundEvents.GRINDSTONE_USE, SoundSource.NEUTRAL, 0.5F, 0.5F);
            }
        }
    }

    private float angle() {
        return SWING * Mth.sin(this.phase * Mth.TWO_PI / PERIOD);
    }

    /** Of the boom, in degrees to the right. */
    public float swing(float partialTick) {
        return Mth.lerp(partialTick, this.oldSwing, this.swing);
    }

    /** Of the wheel, in radians. */
    public float spin(float partialTick) {
        return Mth.lerp(partialTick, this.oldSpin, this.spin);
    }

    /** For tests: goes on from there. */
    void swingTo(int phase) {
        this.phase = phase;
    }

    /** What the wheel reaches just now, and the way for its tracks. */
    @Override
    void sweep(ServerLevel level, ServerPlayer driver) {
        this.dug = 0;
        Vec3 ahead = heading(), boom = Vec3.directionFromRotation(0, getYRot() + angle());
        int floor = floor(), reach = Mth.ceil(BOOM + WHEEL), top = floor + HIGH - 1;
        BlockPos middle = BlockPos.containing(getX(), grade(), getZ());
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = -reach; x <= reach; x++) {
            for (int z = -reach; z <= reach; z++) {
                double dx = middle.getX() + x + 0.5 - getX(), dz = middle.getZ() + z + 0.5 - getZ();
                double along = dx * boom.x + dz * boom.z, across = Math.abs(dx * boom.z - dz * boom.x);
                double onWay = dx * ahead.x + dz * ahead.z, beside = Math.abs(dx * ahead.z - dz * ahead.x);
                boolean way = onWay >= NEAR && onWay <= WAY_END && beside <= WAY;
                if (!way && (along < NEAR || along > BOOM + WHEEL || across > WIDE) || !level.isLoaded(pos.setWithOffset(middle, x, 0, z))) {
                    continue;
                }
                for (int y = top; y >= grade() && this.dug < MOST; y--) {
                    double up = y + 0.5 - floor - HUB, out = along - BOOM;
                    if (way || up <= 0 || out <= 0 || up * up + out * out <= WHEEL * WHEEL) { // round only where nobody has to drive
                        dig(level, pos.immutable().atY(y), driver);
                    }
                }
                if (way) {
                    fill(level, pos.immutable().below(), driver);
                }
            }
        }
    }

    private static boolean isWorthless(ItemStack stack) {
        return stack.is(ModTags.BORE_FILLING) || stack.is(Tags.Items.SANDS) || stack.is(Tags.Items.GRAVELS) || stack.is(Tags.Items.SANDSTONE_BLOCKS);
    }

    /** It never stops for stone and earth: when the hold is full, a stack of those is ground to dust. */
    @Override
    protected boolean hasRoom(List<ItemStack> drops) {
        this.dug++;
        for (int slot = this.cargo.getContainerSize() - 1; slot >= 0 && !super.hasRoom(drops); slot--) {
            if (isWorthless(this.cargo.getItem(slot))) {
                this.cargo.setItem(slot, ItemStack.EMPTY);
            }
        }
        return super.hasRoom(drops);
    }

    @Override
    protected Vec3 exhaust() {
        return new Vec3(-0.85, 5.3, -2.35).yRot(-angle() * Mth.DEG_TO_RAD);
    }

    /** It drinks as much as three cars. */
    @Override
    protected int thirst() {
        return isDown() ? 3 : 1;
    }

    @Override
    protected double top() {
        return isDown() ? WORKING : FAST;
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity entity, EntityDimensions dimensions, float partialTick) {
        return SEAT.yRot(-getYRot() * Mth.DEG_TO_RAD);
    }

    /** The boom sticks out a long way. */
    @Override
    public AABB getBoundingBoxForCulling() {
        return getBoundingBox().inflate(BOOM + WHEEL, 2, BOOM + WHEEL);
    }

    @Override
    protected Item getDropItem() {
        return ModItems.EXCAVATOR.get();
    }
}
