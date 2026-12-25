package io.github.nishiki001.rttc.content.moon;

import io.github.nishiki001.rttc.registry.ModAttachments;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.HashMap;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Where one can breathe in a level although there is no air. Whatever makes air says so once a second; what is silent is forgotten. */
public final class AirSupplies {
    private static final int LASTS = 50;

    /** Until when, in game time; in a room, or if that is null, in a radius. */
    private record Supply(long until, @Nullable LongSet room, int radius) {}

    private final Map<BlockPos, Supply> supplies = new HashMap<>();

    static AirSupplies of(ServerLevel level) {
        return level.getData(ModAttachments.AIR_SUPPLIES);
    }

    void supply(BlockPos from, long now) {
        supply(from, AuraBlockEntity.RADIUS, now);
    }

    void supply(BlockPos from, int radius, long now) {
        add(from, new Supply(now + LASTS, null, radius), now);
    }

    void supply(BlockPos from, LongSet room, long now) {
        add(from, new Supply(now + LASTS, room, 0), now);
    }

    private void add(BlockPos from, Supply added, long now) {
        this.supplies.values().removeIf(supply -> supply.until < now);
        this.supplies.put(from.immutable(), added);
    }

    void remove(BlockPos from) {
        this.supplies.remove(from);
    }

    boolean reach(Vec3 eyes, long now) {
        long at = BlockPos.asLong(Mth.floor(eyes.x), Mth.floor(eyes.y), Mth.floor(eyes.z));
        for (Map.Entry<BlockPos, Supply> entry : this.supplies.entrySet()) {
            Supply supply = entry.getValue();
            if (supply.until < now) {
                continue;
            }
            if (supply.room != null ? supply.room.contains(at) : entry.getKey().distToCenterSqr(eyes) <= supply.radius * supply.radius) {
                return true;
            }
        }
        return false;
    }

    /** The position of an active room vent covering {@code eyes}, or null if none. */
    @Nullable
    BlockPos ventAt(Vec3 eyes, long now) {
        long at = BlockPos.asLong(Mth.floor(eyes.x), Mth.floor(eyes.y), Mth.floor(eyes.z));
        for (Map.Entry<BlockPos, Supply> entry : this.supplies.entrySet()) {
            Supply supply = entry.getValue();
            if (supply.until >= now && supply.room != null && supply.room.contains(at)) {
                return entry.getKey();
            }
        }
        return null;
    }
}
