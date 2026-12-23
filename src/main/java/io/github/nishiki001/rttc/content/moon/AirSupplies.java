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

    /** Until when, in game time; with a room, or null for the usual radius. */
    private record Supply(long until, @Nullable LongSet room) {}

    private final Map<BlockPos, Supply> supplies = new HashMap<>();

    static AirSupplies of(ServerLevel level) {
        return level.getData(ModAttachments.AIR_SUPPLIES);
    }

    void supply(BlockPos from, long now) {
        supply(from, null, now);
    }

    void supply(BlockPos from, @Nullable LongSet room, long now) {
        this.supplies.values().removeIf(supply -> supply.until < now);
        this.supplies.put(from.immutable(), new Supply(now + LASTS, room));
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
            if (supply.room != null ? supply.room.contains(at) : entry.getKey().distToCenterSqr(eyes) <= AuraBlockEntity.RADIUS * AuraBlockEntity.RADIUS) {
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
