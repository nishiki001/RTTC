package io.github.nishiki001.rttc.content.lighthouse;

import io.github.nishiki001.rttc.registry.ModAttachments;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.living.MobSpawnEvent;

/** The lighthouses that burn in a level. In their light no monster appears by itself. Those from spawners, raids and eggs come anyway, and so do those that walk in. */
public final class SpawnWards {
    /** In blocks. At any height, but only under the open sky. */
    static final int RADIUS = 64;

    private SpawnWards() {}

    public static void onSpawn(MobSpawnEvent.PositionCheck event) {
        if (event.getSpawnType() == MobSpawnType.NATURAL && event.getEntity() instanceof Enemy && event.getLevel() instanceof ServerLevel level
                && isSafe(level, BlockPos.containing(event.getX(), event.getY(), event.getZ()))) {
            event.setResult(MobSpawnEvent.PositionCheck.Result.FAIL);
        }
    }

    static boolean isSafe(Level level, BlockPos pos) {
        for (BlockPos lamp : level.getData(ModAttachments.SPAWN_WARDS)) {
            double x = lamp.getX() - pos.getX(), z = lamp.getZ() - pos.getZ();
            if (x * x + z * z <= RADIUS * RADIUS && level.canSeeSky(pos)) {
                return true;
            }
        }
        return false;
    }

    /** They come and go with their block entities. */
    static void set(Level level, BlockPos pos, boolean on) {
        if (on) {
            level.getData(ModAttachments.SPAWN_WARDS).add(pos);
        } else {
            level.getData(ModAttachments.SPAWN_WARDS).remove(pos);
        }
    }
}
