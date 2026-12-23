package io.github.nishiki001.rttc.content.games;

import io.github.nishiki001.rttc.registry.ModEntities;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** An arrow without a bow, and nearly harmless. */
public class Dart extends AbstractArrow {
    private static final double DAMAGE = 0.5;
    /** Where it was thrown. */
    private Vec3 start = Vec3.ZERO;

    public Dart(EntityType<? extends Dart> type, Level level) {
        super(type, level);
    }

    Dart(Level level, LivingEntity thrower, ItemStack stack) {
        super(ModEntities.DART.get(), thrower, level, stack.copyWithCount(1), null);
        this.start = position();
        setBaseDamage(DAMAGE);
    }

    Vec3 start() {
        return this.start;
    }

    void giveTo(Player player) {
        if (isAlive() && tryPickup(player)) {
            discard();
        }
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return ModItems.DART.toStack();
    }

    /** Somebody's darts don't vanish from the board. */
    @Override
    protected void tickDespawn() {
        if (this.pickup != Pickup.ALLOWED) {
            super.tickDespawn();
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.start = position(); // one in the air counts from here, which is too close
    }
}
