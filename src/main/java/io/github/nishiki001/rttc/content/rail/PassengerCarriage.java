package io.github.nishiki001.rttc.content.rail;

import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Two benches under a roof. Only players get in; for creatures there are vanilla's minecarts. */
public class PassengerCarriage extends PaintedCart {
    static final int SEATS = 4;
    /** From the middle to the seats. The rows are far enough back that no legs reach through the front. */
    private static final double SIDE = 0.24, FIRST = 0.1, SECOND = -0.5, HEIGHT = 0.42;
    private static final double MOVING = 0.01;

    public PassengerCarriage(EntityType<?> type, Level level) {
        super(type, level);
    }

    /** A train turns its carts itself, and only its first one has a speed of its own. */
    @Override
    public void tick() {
        super.tick();
        Vec3 way = getDeltaMovement().multiply(1, 0, 1);
        if (!this.level().isClientSide && way.lengthSqr() > MOVING * MOVING) {
            way = way.normalize();
            follow(way, way);
        }
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        InteractionResult result = super.interact(player, hand);
        if (!result.consumesAction() && player.getItemInHand(hand).is(ModItems.WRENCH)) {
            if (!this.level().isClientSide) {
                turnAround();
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        if (result.consumesAction() || player.isSecondaryUseActive() || !canAddPassenger(player)) {
            return result;
        }
        return this.level().isClientSide || player.startRiding(this) ? InteractionResult.sidedSuccess(this.level().isClientSide) : InteractionResult.PASS;
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return passenger instanceof Player && getPassengers().size() < SEATS;
    }

    /** The first two sit in front, and each of them at a side. On a slope the benches tilt. */
    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions dimensions, float partialTick) {
        int seat = Math.max(0, getPassengers().indexOf(passenger));
        Stand stand = stand(position());
        Vec3 front = stand.front(), right = new Vec3(-front.z, 0, front.x).normalize();
        return stand.middle().subtract(position()).add(front.scale(seat < 2 ? FIRST : SECOND)).add(right.scale(seat % 2 == 0 ? -SIDE : SIDE)).add(0, HEIGHT, 0);
    }

    /** Vanilla's own for passengers would pick up every animal on the way. */
    @Override
    public Type getMinecartType() {
        return Type.CHEST;
    }

    @Override
    protected Item getDropItem() {
        return ModItems.PASSENGER_CARRIAGE.get();
    }
}
