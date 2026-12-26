package io.github.nishiki001.rttc.content.lighthouse;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class LighthouseTests {
    private static final BlockPos AT = new BlockPos(1, 2, 3), GROUND = new BlockPos(5, 2, 5);

    private LighthouseTests() {}

    private static boolean kept(GameTestHelper h, EntityType<? extends Mob> type, MobSpawnType how) {
        Mob mob = type.create(h.getLevel());
        Vec3 place = h.absoluteVec(GROUND.getCenter());
        mob.moveTo(place.x, h.absolutePos(GROUND).getY(), place.z);
        return !EventHooks.checkSpawnPosition(mob, h.getLevel(), how);
    }

    /** Only with power and at night. Then no monster appears under the sky, but animals do, and monsters under a roof. */
    @GameTest(template = "empty", batch = "lighthouse", skyAccess = true, timeoutTicks = 400)
    public static void lighthouseKeepsMonstersAway(GameTestHelper h) {
        long before = h.getLevel().getDayTime();
        h.setDayTime(18000);
        h.setBlock(AT, ModBlocks.LIGHTHOUSE.get());
        LighthouseBlockEntity lamp = h.getBlockEntity(AT);
        h.startSequence().thenIdle(50).thenExecute(() -> {
            h.assertBlockProperty(AT, LighthouseBlock.LIT, false); // no power
            lamp.energy.set(lamp.energy.capacity());
        }).thenWaitUntil(() -> h.assertBlockProperty(AT, LighthouseBlock.LIT, true)).thenExecute(() -> {
            h.assertTrue(lamp.energy.energy() < lamp.energy.capacity(), "should use power");
            h.assertTrue(kept(h, EntityType.HUSK, MobSpawnType.NATURAL), "no monster in its light");
            h.assertFalse(kept(h, EntityType.HUSK, MobSpawnType.SPAWNER), "spawners don't care");
            h.assertFalse(SpawnWards.isSafe(h.getLevel(), h.absolutePos(AT).east(SpawnWards.RADIUS + 1)), "not that far");
            h.setBlock(GROUND.above(3), Blocks.STONE);
        }).thenWaitUntil(() -> h.assertFalse(SpawnWards.isSafe(h.getLevel(), h.absolutePos(GROUND)), "not under a roof")).thenExecute(() -> {
            h.setBlock(GROUND.above(3), Blocks.AIR);
            h.setDayTime(6000);
        }).thenWaitUntil(() -> h.assertBlockProperty(AT, LighthouseBlock.LIT, false)).thenExecute(() -> {
            h.assertFalse(SpawnWards.isSafe(h.getLevel(), h.absolutePos(GROUND)), "not by day");
            h.setDayTime(18000);
        }).thenWaitUntil(() -> h.assertTrue(SpawnWards.isSafe(h.getLevel(), h.absolutePos(GROUND)), "again at night")).thenExecute(() -> {
            h.setBlock(AT, Blocks.AIR);
            h.assertFalse(SpawnWards.isSafe(h.getLevel(), h.absolutePos(GROUND)), "gone with the lamp");
            h.getLevel().setDayTime(before);
        }).thenSucceed();
    }
}
