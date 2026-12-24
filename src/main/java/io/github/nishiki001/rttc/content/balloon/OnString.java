package io.github.nishiki001.rttc.content.balloon;

import javax.annotation.Nullable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Something in the air on a string. The string is vanilla's leash, so that fence knots, saving and drawing work as for any animal, but its rules are ours. */
abstract class OnString extends Entity implements Leashable {
    @Nullable
    private LeashData leash;

    protected OnString(EntityType<?> type, Level level) {
        super(type, level);
        setNoGravity(true);
    }

    /** At this distance the string breaks. */
    protected abstract double tooLong();

    @Nullable
    @Override
    public LeashData getLeashData() {
        return this.leash;
    }

    @Override
    public void setLeashData(@Nullable LeashData leash) {
        this.leash = leash;
    }

    /** Leads can't be put on it. */
    @Override
    public boolean canBeLeashed() {
        return false;
    }

    /** It never pulls as a lead does. */
    @Override
    public boolean handleLeashAtDistance(Entity holder, float distance) {
        if (distance > tooLong()) {
            dropLeash(true, false);
        }
        return false;
    }

    /** Vanilla drops a lead when a leash ends, but this was only a string. */
    @Nullable
    @Override
    public ItemEntity spawnAtLocation(ItemLike item) {
        return null;
    }

    @Override
    protected Vec3 getLeashOffset() {
        return Vec3.ZERO;
    }

    @Override
    protected MovementEmission getMovementEmission() {
        return MovementEmission.NONE;
    }
}
