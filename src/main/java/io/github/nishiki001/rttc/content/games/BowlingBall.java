package io.github.nishiki001.rttc.content.games;

import io.github.nishiki001.rttc.registry.ModEntities;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Rolls until something stops it or it has knocked over some pins, and then goes back to whoever threw it. */
public class BowlingBall extends PlayersBall {
    public static final float SIZE = 0.5F;
    /** Blocks from the pins to where one throws. */
    static final double LANE = 6;
    private static final double ROLLS = 0.985, SLOWEST = 0.03;
    private static final int LONGEST = 200, AFTER = 12, RUMBLE = 6;
    private Vec3 start = Vec3.ZERO;
    /** Ticks since it went through the pins, or -1. */
    private int done = -1;
    /** On the client: how far it has rolled, in degrees. */
    private float turned, turnedBefore;

    public BowlingBall(EntityType<?> type, Level level) {
        super(type, level);
    }

    BowlingBall(Level level, Player player, Vec3 from, Vec3 motion) {
        this(ModEntities.BOWLING_BALL.get(), level);
        belongTo(player);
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
        if (this.done < 0 && player() != null && level().getBlockEntity(blockPosition()) instanceof BowlingPinsBlockEntity pins) {
            pins.bowl(player(), position(), motion, this.start.subtract(position()).horizontalDistance());
            this.done = 0;
        }
        if (this.done >= 0 && ++this.done > AFTER || this.tickCount > LONGEST || getDeltaMovement().horizontalDistance() < SLOWEST && onGround()) {
            goBack(ModItems.BOWLING_BALL.toStack());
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
        super.readAdditionalSaveData(tag);
        this.start = position();
    }
}
