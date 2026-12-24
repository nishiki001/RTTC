package io.github.nishiki001.rttc.content.rail;

import io.github.nishiki001.rttc.registry.ModItems;
import javax.annotation.Nullable;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Goes as fast as its riders pump, and two are faster than one. It only gives itself a push, so it moves like any cart, and a {@link Train} takes its push as well. */
public class Handcar extends PaintedCart {
    static final int SEATS = 2;
    /** Blocks a tick for one and for two: 5 and 8 a second. */
    static final double ALONE = 0.25, TOGETHER = 0.4;
    /** What one of them adds in a tick. */
    private static final double PUSH = 0.016;
    /** For each block and rider, as on a bicycle. */
    private static final float TIRING = 0.03F;
    private static final double SEAT = 0.68, HEIGHT = 0.32;
    /** Blocks for one time up and down. */
    private static final double STROKE = 2.5;

    /** Where it was a tick ago. */
    @Nullable
    private Vec3 last;
    /** On the client: blocks that it has rolled. */
    private double rolled, oldRolled;

    public Handcar(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Override
    public void tick() {
        Vec3 moved = this.last == null ? Vec3.ZERO : position().subtract(this.last);
        this.last = position();
        if (this.level().isClientSide) {
            this.oldRolled = this.rolled;
            this.rolled += moved.length() * (moved.dot(heading()) < 0 ? -1 : 1);
        } else {
            pump(moved);
        }
        super.tick();
        Vec3 way = getDeltaMovement().multiply(1, 0, 1);
        if (!this.level().isClientSide && way.lengthSqr() > 1e-4) {
            way = way.normalize();
            follow(way, way);
        }
    }

    /** moved: in the last tick. The first one who pumps says which way: forwards is where they look. */
    private void pump(Vec3 moved) {
        Vec3 way = null;
        int pumping = 0;
        for (Entity passenger : getPassengers()) {
            if (passenger instanceof Player player && player.zza != 0) {
                pumping++;
                player.causeFoodExhaustion((float) (TIRING * Math.min(1, moved.length())));
                if (way == null) {
                    Vec3 front = stand(position()).front(), look = Vec3.directionFromRotation(0, player.getYRot());
                    way = front.scale(front.dot(look) * player.zza < 0 ? -1 : 1);
                }
            }
        }
        if (way != null && moved.dot(way) < (pumping > 1 ? TOGETHER : ALONE)) {
            setDeltaMovement(getDeltaMovement().add(way.x * PUSH * pumping, 0, way.z * PUSH * pumping));
        }
    }

    /** Of the lever, from -1 to 1. The wheels move it, also when nobody pumps. */
    public float lever(float partialTick) {
        return Mth.sin((float) (Mth.lerp(partialTick, this.oldRolled, this.rolled) * Mth.TWO_PI / STROKE));
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        InteractionResult result = super.interact(player, hand);
        if (result.consumesAction() || player.isSecondaryUseActive() || !canAddPassenger(player)) {
            return result;
        }
        return this.level().isClientSide || player.startRiding(this) ? InteractionResult.sidedSuccess(this.level().isClientSide) : InteractionResult.PASS;
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return passenger instanceof Player && getPassengers().size() < SEATS;
    }

    /** One at each end, with the lever between them. */
    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions dimensions, float partialTick) {
        Stand stand = stand(position());
        return stand.middle().subtract(position()).add(stand.front().scale(getPassengers().indexOf(passenger) == 1 ? SEAT : -SEAT)).add(0, HEIGHT, 0);
    }

    /** Vanilla's own for passengers would pick up every animal on the way. */
    @Override
    public Type getMinecartType() {
        return Type.CHEST;
    }

    @Override
    protected Item getDropItem() {
        return ModItems.HANDCAR.get();
    }
}
