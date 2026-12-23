package io.github.nishiki001.rttc.content.moon;

import io.github.nishiki001.rttc.registry.ModAttachments;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

/** Where one can breathe in a level although there is no air. Whatever makes air says so once a second; what is silent is forgotten. */
public final class AirSupplies {
    /** In blocks. */
    public static final int RADIUS = 8;
    private static final int LASTS = 50;

    /** Until when, in game time. */
    private final Map<BlockPos, Long> supplies = new HashMap<>();

    static AirSupplies of(ServerLevel level) {
        return level.getData(ModAttachments.AIR_SUPPLIES);
    }

    void supply(BlockPos from, long now) {
        this.supplies.values().removeIf(until -> until < now);
        this.supplies.put(from.immutable(), now + LASTS);
    }

    boolean reach(Vec3 eyes, long now) {
        for (Map.Entry<BlockPos, Long> supply : this.supplies.entrySet()) {
            if (supply.getValue() >= now && supply.getKey().distToCenterSqr(eyes) <= RADIUS * RADIUS) {
                return true;
            }
        }
        return false;
    }
}
