package io.github.nishiki001.rttc.content.lighthouse;

import io.github.nishiki001.rttc.registry.ModAttachments;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.living.MobSpawnEvent;

/** Those in a level that shine now. Around them no monster appears under the open sky by itself; what lives in caves or comes out of a spawner doesn't see them. */
public final class Lighthouses {
    /** In blocks, to every side, at any height. */
    public static final int RADIUS = 64;

    private Lighthouses() {}

    public static void onSpawn(MobSpawnEvent.PositionCheck event) {
        if (event.getSpawnType() == MobSpawnType.NATURAL && event.getEntity() instanceof Enemy && event.getLevel() instanceof ServerLevel level && isLit(level, BlockPos.containing(event.getX(), event.getY(), event.getZ()))) {
            event.setResult(MobSpawnEvent.PositionCheck.Result.FAIL);
        }
    }

    static boolean isLit(Level level, BlockPos pos) {
        for (BlockPos lighthouse : level.getData(ModAttachments.LIGHTHOUSES)) {
            double x = lighthouse.getX() - pos.getX(), z = lighthouse.getZ() - pos.getZ();
            if (x * x + z * z <= RADIUS * RADIUS) {
                return level.canSeeSky(pos);
            }
        }
        return false;
    }

    static void set(Level level, BlockPos lighthouse, boolean on) {
        if (on) {
            level.getData(ModAttachments.LIGHTHOUSES).add(lighthouse);
        } else {
            level.getData(ModAttachments.LIGHTHOUSES).remove(lighthouse);
        }
    }
}
