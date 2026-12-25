package io.github.nishiki001.rttc.content.jammer;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public class JammerTests {
    private static final BlockPos AT = new BlockPos(3, 2, 3);

    private static boolean stopped(EnderMan enderman, double x) {
        Vec3 to = enderman.position().add(x, 0, 0);
        return EventHooks.onEnderTeleport(enderman, to.x, to.y, to.z).isCanceled();
    }

    /** Only with power and without a signal, for what comes and for what goes, and not when it is gone. */
    @GameTest(template = "empty", batch = "teleport_jammer")
    public static void jammerHoldsEndermen(GameTestHelper h) {
        h.setBlock(AT, ModBlocks.TELEPORT_JAMMER.get());
        TeleportJammerBlockEntity jammer = h.getBlockEntity(AT);
        EnderMan enderman = h.spawnWithNoFreeWill(EntityType.ENDERMAN, AT.east(2));
        jammer.second(h.getLevel(), false);
        h.assertFalse(stopped(enderman, 5), "not without power");
        jammer.energy.set(5000);
        jammer.second(h.getLevel(), false);
        h.assertTrue(stopped(enderman, 40), "stays, though nobody is near");
        Vec3 before = enderman.position();
        for (int i = 0; i < 10; i++) {
            Items.CHORUS_FRUIT.getDefaultInstance().finishUsingItem(h.getLevel(), enderman);
        }
        h.assertTrue(enderman.position().equals(before), "chorus fruit does nothing");
        enderman.setPos(before.add(30, 0, 0));
        h.assertTrue(stopped(enderman, -30) && !stopped(enderman, 5), "nobody comes in, and far away it does nothing");
        enderman.setPos(before);
        h.setBlock(AT.west(), Blocks.REDSTONE_BLOCK);
        jammer.second(h.getLevel(), false);
        h.assertFalse(stopped(enderman, 5), "off with a signal");
        h.setBlock(AT.west(), Blocks.AIR);
        jammer.second(h.getLevel(), false);
        h.assertTrue(stopped(enderman, 5), "on again");
        h.setBlock(AT, Blocks.AIR);
        h.assertFalse(stopped(enderman, 5), "gone");
        h.succeed();
    }
}
