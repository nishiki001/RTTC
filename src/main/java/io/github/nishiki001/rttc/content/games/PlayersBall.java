package io.github.nishiki001.rttc.content.games;

import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/** A ball, or something else to throw, that belongs to somebody. Most of them go back to them. */
abstract class PlayersBall extends Entity {
    static final double GRAVITY = 0.04;
    /** How far away its owner still gets it. */
    private static final double RETURNS = 64;
    @Nullable
    private UUID owner;
    /** The same, while they are here. */
    @Nullable
    private Player player;
    /** Nobody paid for it, so nobody gets it back. */
    private boolean free;

    PlayersBall(EntityType<?> type, Level level) {
        super(type, level);
    }

    void belongTo(Player player) {
        this.owner = player.getUUID();
        this.player = player;
        this.free = player.hasInfiniteMaterials();
    }

    /** Null if they aren't in this dimension. */
    @Nullable
    final Player player() {
        if ((this.player == null || this.player.isRemoved()) && this.owner != null) {
            this.player = level().getPlayerByUUID(this.owner);
        }
        return this.player;
    }

    final boolean isFree() {
        return this.free;
    }

    final void goBack(ItemStack ball) {
        discard();
        Player player = player();
        if (!this.free && (player == null || player.isRemoved() || distanceTo(player) > RETURNS || !player.getInventory().add(ball))) {
            spawnAtLocation(ball);
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.owner = tag.hasUUID("owner") ? tag.getUUID("owner") : null;
        this.free = tag.getBoolean("free");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        if (this.owner != null) {
            tag.putUUID("owner", this.owner);
        }
        tag.putBoolean("free", this.free);
    }
}
