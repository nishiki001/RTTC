package io.github.nishiki001.rttc.content.defence;

import java.util.Comparator;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

/** What our defences aim at. */
public final class Targets {
    private Targets() {}

    /** Monsters in a box that reaches so far to every side, the nearest first. Not for every tick. */
    public static List<LivingEntity> near(ServerLevel level, Vec3 from, int range) {
        List<LivingEntity> monsters = level.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(from, 2 * range, 2 * range, 2 * range), e -> e instanceof Enemy && e.isAlive() && !e.isInvulnerable());
        monsters.sort(Comparator.comparingDouble(e -> e.distanceToSqr(from)));
        return monsters;
    }

    /** Whether no block is in the way. */
    public static boolean sees(ServerLevel level, Vec3 from, Vec3 at) {
        return level.clip(new ClipContext(from, at, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty())).getType() == HitResult.Type.MISS;
    }

    /** Whether nobody else is in the way: no pets, villagers or players. */
    static boolean isSafe(ServerLevel level, Vec3 from, Vec3 at) {
        return level.getEntitiesOfClass(LivingEntity.class, new AABB(from, at).inflate(1), e -> !(e instanceof Enemy) && !e.isSpectator() && e.getBoundingBox().inflate(0.4).clip(from, at).isPresent()).isEmpty();
    }
}
