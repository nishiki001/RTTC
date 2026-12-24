package io.github.nishiki001.rttc.content.rail;

import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** A cart with a front and a back, and a body that takes a colour. */
public abstract class PaintedCart extends RailCart {
    /** Where its front points, in degrees like a player's. */
    private static final EntityDataAccessor<Float> HEADING = SynchedEntityData.defineId(PaintedCart.class, EntityDataSerializers.FLOAT);
    /** 0 is none, then as in {@link DyeColor}. */
    private static final EntityDataAccessor<Integer> COLOR = SynchedEntityData.defineId(PaintedCart.class, EntityDataSerializers.INT);
    /** The cosine of nearly a right angle. */
    private static final double UNCLEAR = 0.3;
    /** From the middle to where it touches the rails, like vanilla's. */
    private static final double AXLE = 0.3;

    /** How it stands on the rails: the middle between its axles, and where its front points, also up and down. */
    public record Stand(Vec3 middle, Vec3 front) {}

    protected PaintedCart(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(HEADING, 0F);
        builder.define(COLOR, 0);
    }

    public final int color() {
        return this.entityData.get(COLOR);
    }

    final void setColor(int color) {
        this.entityData.set(COLOR, color);
    }

    public final Vec3 heading() {
        return Vec3.directionFromRotation(0, this.entityData.get(HEADING));
    }

    /** With its middle here. */
    public final Stand stand(Vec3 at) {
        Vec3 middle = getPos(at.x, at.y, at.z);
        if (middle == null) {
            return new Stand(at, heading());
        }
        Vec3 one = getPosOffs(at.x, at.y, at.z, AXLE), other = getPosOffs(at.x, at.y, at.z, -AXLE);
        one = one == null ? middle : one;
        other = other == null ? middle : other;
        Vec3 rails = one.subtract(other).normalize(), front = heading();
        return new Stand(new Vec3(middle.x, (one.y + other.y) / 2, middle.z), rails.equals(Vec3.ZERO) ? front : rails.dot(front) < 0 ? rails.scale(-1) : rails);
    }

    /**
     * Turns with the train, which goes this way here, and returns where its front points then. A fast one takes a curve in one tick; at a right angle only the
     * way that it went before tells whether it looks forwards or backwards.
     */
    final Vec3 follow(Vec3 before, Vec3 way) {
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

    final void turn(Vec3 heading) {
        turn((float) Math.toDegrees(Mth.atan2(-heading.x, heading.z)));
    }

    protected final void turn(float yaw) {
        this.entityData.set(HEADING, yaw);
    }

    /** Goes on the other way. */
    final void turnAround() {
        turn(this.entityData.get(HEADING) + 180);
    }

    /** For carts that nobody drives. */
    protected final InteractionResult turnWithWrench(Player player, InteractionHand hand) {
        if (!player.getItemInHand(hand).is(ModItems.WRENCH)) {
            return InteractionResult.PASS;
        }
        if (!this.level().isClientSide) {
            turnAround();
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide);
    }

    /** Dye in the hand paints it. */
    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        InteractionResult result = super.interact(player, hand);
        DyeColor dye = result.consumesAction() ? null : DyeColor.getColor(player.getItemInHand(hand));
        if (dye == null) {
            return result;
        }
        if (!this.level().isClientSide && color() != dye.getId() + 1) {
            setColor(dye.getId() + 1);
            player.getItemInHand(hand).consume(1, player);
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide);
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("color", color());
        tag.putFloat("heading", this.entityData.get(HEADING));
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setColor(Mth.clamp(tag.getInt("color"), 0, DyeColor.values().length));
        turn(tag.getFloat("heading"));
    }
}
