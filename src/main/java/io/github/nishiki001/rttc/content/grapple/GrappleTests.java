package io.github.nishiki001.rttc.content.grapple;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModEntities;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class GrappleTests {
    private GrappleTests() {}

    /** The hook looks for its owner in the level, where mock players usually aren't. */
    private static Player player(GameTestHelper h) {
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.setNoGravity(true);
        h.getLevel().addFreshEntity(player);
        return player;
    }

    private static GrappleHook shoot(GameTestHelper h, Player player, Vec3 at) {
        for (int y = 1; y <= 4; y++) {
            h.setBlock(new BlockPos(6, y, 3), Blocks.STONE);
        }
        player.setItemInHand(InteractionHand.MAIN_HAND, ModItems.GRAPPLING_HOOK.toStack());
        player.moveTo(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(2, 2, 3))));
        player.lookAt(EntityAnchorArgument.Anchor.EYES, at);
        h.assertTrue(GrapplingHookItem.shoot(h.getLevel(), player), "should hold on to the wall");
        return h.getEntities(ModEntities.GRAPPLE_HOOK.get(), new BlockPos(5, 4, 3), 2).getFirst();
    }

    /** Each player's own game does the pulling; here the server only has to know when it is over. */
    @GameTest(template = "empty", timeoutTicks = 100)
    public static void hookLetsGo(GameTestHelper h) {
        Player player = player(h);
        Vec3 wall = Vec3.atCenterOf(h.absolutePos(new BlockPos(6, 4, 3)));
        GrappleHook first = shoot(h, player, wall), second = shoot(h, player, wall);
        h.assertTrue(first.isRemoved() && !second.isRemoved(), "only one at a time");
        player.fallDistance = 20;
        h.runAfterDelay(3, () -> {
            h.assertTrue(second.isTight() && player.fallDistance == 0, "should hold, and nobody falls while it does");
            player.setPos(second.position());
            h.runAfterDelay(3, () -> {
                h.assertFalse(second.isTight(), "has arrived");
                h.runAfterDelay(20, () -> {
                    h.assertTrue(second.isRemoved(), "and is over");
                    GrappleHook third = shoot(h, player, wall);
                    ItemStack thrown = player.getMainHandItem();
                    player.getInventory().selected = 4;
                    h.runAfterDelay(3, () -> {
                        h.assertTrue(third.isRemoved(), "not without the hook in the hand");
                        h.assertTrue(thrown.getDamageValue() == 1, "and putting it away doesn't save it from wearing out");
                        player.discard();
                        h.succeed();
                    });
                });
            });
        });
    }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void hookGivesUpWhenStuck(GameTestHelper h) {
        Player player = player(h);
        GrappleHook hook = shoot(h, player, Vec3.atCenterOf(h.absolutePos(new BlockPos(6, 4, 3))));
        h.runAfterDelay(50, () -> {
            h.assertTrue(hook.isRemoved(), "they didn't get any nearer");
            h.assertTrue(player.getMainHandItem().getDamageValue() == 1, "and it wears out once");
            player.discard();
            h.succeed();
        });
    }
}
