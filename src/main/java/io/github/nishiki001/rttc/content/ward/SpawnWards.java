package io.github.nishiki001.rttc.content.ward;

import io.github.nishiki001.rttc.registry.ModAttachments;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.living.MobSpawnEvent;

/** What keeps monsters from appearing by themselves in a level. Those from spawners, raids and eggs come anyway, and so do those that walk in. */
public enum SpawnWards {
    /** A lighthouse: at any height, but only under the open sky. */
    LIGHT(64) {
        @Override
        boolean covers(Level level, BlockPos ward, BlockPos pos) {
            double x = ward.getX() - pos.getX(), z = ward.getZ() - pos.getZ();
            return x * x + z * z <= this.radius * this.radius && level.canSeeSky(pos);
        }
    },
    /** A brazier: through walls and in caves. */
    SMOKE(32) {
        @Override
        boolean covers(Level level, BlockPos ward, BlockPos pos) {
            return ward.closerThan(pos, this.radius);
        }
    };

    /** In blocks. */
    public final int radius;

    SpawnWards(int radius) {
        this.radius = radius;
    }

    abstract boolean covers(Level level, BlockPos ward, BlockPos pos);

    public static void onSpawn(MobSpawnEvent.PositionCheck event) {
        if (event.getSpawnType() == MobSpawnType.NATURAL && event.getEntity() instanceof Enemy && event.getLevel() instanceof ServerLevel level
                && isSafe(level, BlockPos.containing(event.getX(), event.getY(), event.getZ()))) {
            event.setResult(MobSpawnEvent.PositionCheck.Result.FAIL);
        }
    }

    public static boolean isSafe(Level level, BlockPos pos) {
        for (Map.Entry<BlockPos, SpawnWards> ward : level.getData(ModAttachments.SPAWN_WARDS).entrySet()) {
            if (ward.getValue().covers(level, ward.getKey(), pos)) {
                return true;
            }
        }
        return false;
    }

    /** They come and go with their block entities. */
    public void set(Level level, BlockPos pos, boolean on) {
        if (on) {
            level.getData(ModAttachments.SPAWN_WARDS).put(pos, this);
        } else {
            level.getData(ModAttachments.SPAWN_WARDS).remove(pos);
        }
    }
}
