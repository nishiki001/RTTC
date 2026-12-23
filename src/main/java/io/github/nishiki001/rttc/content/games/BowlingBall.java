package io.github.nishiki001.rttc.content.games;

import io.github.nishiki001.rttc.registry.ModEntities;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Rolls until something stops it or it has knocked over some pins, and then goes back to whoever threw it. */
public class BowlingBall extends Entity {
    public static final float SIZE = 0.5F;
    /** Blocks from the pins to where one throws. */
    static final double LANE = 6;
    private static final double GRAVITY = 0.04, ROLLS = 0.985, SLOWEST = 0.03;
    private static final int LONGEST = 200, AFTER = 12, RUMBLE = 6;
    /** How far away its owner still gets it. */
    private static final double RETURNS = 64;
    @Nullable
    private UUID owner;
    /** The same, while they are here. */
    @Nullable
    private Player player;
    private Vec3 start = Vec3.ZERO;
    private boolean free;
    /** Ticks since it went through the pins, or -1. */
    private int done = -1;
    /** On the client: how far it has rolled, in degrees. */
    private float turned, turnedBefore;

    public BowlingBall(EntityType<?> type, Level level) {
        super(type, level);
    }

    BowlingBall(Level level, Player player, Vec3 from, Vec3 motion) {
        this(ModEntities.BOWLING_BALL.get(), level);
        this.owner = player.getUUID();
        this.player = player;
        this.free = player.hasInfiniteMaterials();
        this.start = from;
        setPos(from);
        setDeltaMovement(motion);
        setYRot((float) Math.toDegrees(Mth.atan2(-motion.x, motion.z)));
    }

    @Override
    public void tick() {
        super.tick();
        Vec3 motion = getDeltaMovement(), before = position();
        move(MoverType.SELF, motion.subtract(0, GRAVITY, 0));
        double x = this.horizontalCollision ? 0 : motion.x * ROLLS, z = this.horizontalCollision ? 0 : motion.z * ROLLS;
        setDeltaMovement(x, onGround() ? 0 : motion.y - GRAVITY, z);
        if (level().isClientSide) {
            this.turnedBefore = this.turned;
            this.turned += (float) Math.toDegrees(position().subtract(before).horizontalDistance() / (SIZE / 2));
            return;
        }
        if (onGround() && this.tickCount % RUMBLE == 0) {
            level().playSound(null, this, SoundEvents.WOOD_STEP, SoundSource.PLAYERS, 0.5F, 0.6F);
        }
        if ((this.player == null || this.player.isRemoved()) && this.owner != null) {
            this.player = level().getPlayerByUUID(this.owner);
        }
        if (this.done < 0 && this.player != null && level().getBlockEntity(blockPosition()) instanceof BowlingPinsBlockEntity pins) {
            pins.bowl(this.player, position(), motion, this.start.subtract(position()).horizontalDistance());
            this.done = 0;
        }
        if (this.done >= 0 && ++this.done > AFTER || this.tickCount > LONGEST || getDeltaMovement().horizontalDistance() < SLOWEST && onGround()) {
            goBack();
        }
    }

    private void goBack() {
        discard();
        ItemStack ball = ModItems.BOWLING_BALL.toStack();
        if (!this.free && (this.player == null || this.player.isRemoved() || distanceTo(this.player) > RETURNS || !this.player.getInventory().add(ball))) {
            spawnAtLocation(ball);
        }
    }

    /** In degrees, for the renderer. */
    public float turned(float partialTick) {
        return Mth.lerp(partialTick, this.turnedBefore, this.turned);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {}

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.owner = tag.hasUUID("owner") ? tag.getUUID("owner") : null;
        this.free = tag.getBoolean("free");
        this.start = position();
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        if (this.owner != null) {
            tag.putUUID("owner", this.owner);
        }
        tag.putBoolean("free", this.free);
    }
}
