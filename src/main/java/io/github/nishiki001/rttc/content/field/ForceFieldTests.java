package io.github.nishiki001.rttc.content.field;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** In batches of their own, because the field is bigger than a test. */
@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class ForceFieldTests {
    private static final String EMPTY = "empty";
    private static final BlockPos AT = new BlockPos(1, 2, 3);

    private ForceFieldTests() {}

    private static ProjectorBlockEntity projector(GameTestHelper h, boolean power) {
        h.setBlock(AT, ModBlocks.PROJECTOR.get());
        ProjectorBlockEntity projector = h.getBlockEntity(AT);
        if (power) {
            h.onEachTick(() -> projector.energy.set(projector.energy.capacity()));
        }
        return projector;
    }

    @GameTest(template = EMPTY, batch = "force_field_monsters", timeoutTicks = 200)
    public static void fieldThrowsMonstersOut(GameTestHelper h) {
        projector(h, true);
        BlockPos.betweenClosed(0, 1, 0, 7, 1, 7).forEach(p -> h.setBlock(p, Blocks.STONE));
        var zombie = h.spawnWithNoFreeWill(EntityType.HUSK, new BlockPos(3, 2, 3));
        var named = h.spawnWithNoFreeWill(EntityType.HUSK, new BlockPos(3, 2, 5));
        named.setCustomName(Component.literal("Bob"));
        var pig = h.spawnWithNoFreeWill(EntityType.PIG, new BlockPos(3, 2, 1));
        double start = zombie.getX(), pigStart = pig.getX(), namedStart = named.getX();
        h.runAfterDelay(20, () -> {
            h.assertTrue(zombie.getX() > start + 1, "the monster should fly out, moved " + (zombie.getX() - start));
            h.assertTrue(Math.abs(pig.getX() - pigStart) < 0.5 && Math.abs(named.getX() - namedStart) < 0.5, "a pig and Bob should stay");
            var skeleton = EntityType.SKELETON.create(h.getLevel());
            Vec3 inside = h.absoluteVec(new Vec3(5, 2, 5));
            skeleton.moveTo(inside.x, inside.y, inside.z);
            h.assertFalse(EventHooks.checkSpawnPosition(skeleton, h.getLevel(), MobSpawnType.NATURAL), "nothing should spawn inside");
            h.setBlock(AT.above(), Blocks.REDSTONE_BLOCK);
            h.runAfterDelay(5, () -> {
                h.assertFalse(h.getBlockState(AT).getValue(ProjectorBlock.LIT), "redstone should turn it off");
                h.setBlock(AT, Blocks.AIR);
                h.succeed();
            });
        });
    }

    /** From outside nothing breaks; inside, the field is no help; and without power there is none. */
    @GameTest(template = EMPTY, batch = "force_field_explosions", timeoutTicks = 200)
    public static void fieldStopsExplosions(GameTestHelper h) {
        ProjectorBlockEntity projector = projector(h, false);
        BlockPos wall = h.absolutePos(new BlockPos(5, 2, 3)), field = h.absolutePos(AT);
        h.runAfterDelay(5, () -> {
            h.assertTrue(affected(h, field.east(20), wall) == 1, "no power, no field");
            projector.energy.set(projector.energy.capacity());
            h.runAfterDelay(5, () -> {
                h.assertTrue(affected(h, field.east(20), wall) == 0, "should protect from outside");
                h.assertTrue(affected(h, field.east(10), wall) == 1, "but not from inside");
                h.assertTrue(affected(h, field.east(20), field.east(18)) == 1, "nor blocks outside");
                h.setBlock(AT, Blocks.AIR);
                h.assertTrue(affected(h, field.east(20), wall) == 1, "and it is gone with the projector");
                h.succeed();
            });
        });
    }

    private static int affected(GameTestHelper h, BlockPos center, BlockPos block) {
        Explosion explosion = new Explosion(h.getLevel(), null, center.getX() + 0.5, center.getY() + 0.5, center.getZ() + 0.5, 4, false, Explosion.BlockInteraction.DESTROY);
        explosion.getToBlow().add(block);
        EventHooks.onExplosionDetonate(h.getLevel(), explosion, List.of(), 8);
        return explosion.getToBlow().size();
    }
}
