package io.github.nishiki001.rttc.content.field;

import io.github.nishiki001.rttc.registry.ModAttachments;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDestroyBlockEvent;
import net.neoforged.neoforge.event.entity.living.MobSpawnEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;

/** Balls around the projectors of a level that have power. No monster spawns in them, and explosions outside don't reach the blocks inside. It is the other way round for a cage. */
public final class ForceFields {
    public static final int RADIUS = 16;

    private ForceFields() {}

    /** Not while a chunk is generated: that is another thread. */
    public static void onSpawn(MobSpawnEvent.PositionCheck event) {
        if (event.getEntity() instanceof Enemy && event.getLevel() instanceof ServerLevel level
                && isAt(level, new Vec3(event.getX(), event.getY(), event.getZ()), projector -> !projector.isCage())) {
            event.setResult(MobSpawnEvent.PositionCheck.Result.FAIL);
        }
    }

    public static void onExplosion(ExplosionEvent.Detonate event) {
        if (event.getLevel().isClientSide) {
            return;
        }
        for (BlockPos projector : event.getLevel().getData(ModAttachments.FORCE_FIELDS)) {
            boolean inside = covers(projector, event.getExplosion().center());
            ProjectorBlockEntity field = event.getLevel().getBlockEntity(projector) instanceof ProjectorBlockEntity there ? there : null;
            if (!inside || field != null && field.holdsBosses() && ProjectorBlockEntity.isBoss(event.getExplosion().getIndirectSourceEntity())) {
                event.getAffectedBlocks().removeIf(pos -> covers(projector, Vec3.atCenterOf(pos)));
            }
            if (inside && field != null && field.isCage()) {
                event.getAffectedBlocks().removeIf(pos -> !covers(projector, Vec3.atCenterOf(pos)));
            }
        }
    }

    /** Bosses walk through walls and break them. */
    public static void onDestroy(LivingDestroyBlockEvent event) {
        if (ProjectorBlockEntity.isBoss(event.getEntity()) && isAt(event.getEntity().level(), Vec3.atCenterOf(event.getPos()), ProjectorBlockEntity::holdsBosses)) {
            event.setCanceled(true);
        }
    }

    private static boolean isAt(Level level, Vec3 place, Predicate<ProjectorBlockEntity> kind) {
        for (BlockPos projector : level.getData(ModAttachments.FORCE_FIELDS)) {
            if (covers(projector, place) && level.getBlockEntity(projector) instanceof ProjectorBlockEntity field && kind.test(field)) {
                return true;
            }
        }
        return false;
    }

    static void set(Level level, BlockPos projector, boolean on) {
        if (on) {
            level.getData(ModAttachments.FORCE_FIELDS).add(projector);
        } else {
            level.getData(ModAttachments.FORCE_FIELDS).remove(projector);
        }
    }

    public static boolean covers(Level level, Vec3 place) {
        for (BlockPos projector : level.getData(ModAttachments.FORCE_FIELDS)) {
            if (covers(projector, place)) {
                return true;
            }
        }
        return false;
    }

    static boolean covers(BlockPos projector, Vec3 place) {
        return Vec3.atCenterOf(projector).closerThan(place, RADIUS);
    }
}
