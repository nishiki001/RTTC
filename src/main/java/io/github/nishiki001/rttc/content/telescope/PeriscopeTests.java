package io.github.nishiki001.rttc.content.telescope;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModItems;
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

/** What it looks like from up there is only tried in the game. */
@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class PeriscopeTests {
    private static final BlockPos AT = new BlockPos(3, 1, 3);

    private PeriscopeTests() {}

    private static void head(GameTestHelper h, int tubes) {
        for (int i = 1; i <= tubes; i++) {
            h.assertBlockProperty(AT.above(i), PeriscopeTubeBlock.HEAD, i == tubes);
        }
        Vec3 eye = PeriscopeTubeBlock.eye(h.getLevel(), h.absolutePos(AT));
        h.assertTrue(tubes == 0 ? eye == null : eye != null && BlockPos.containing(eye).equals(h.absolutePos(AT.above(tubes))), "should look out of tube " + tubes + ", but " + eye);
    }

    /** Clicks at the bottom add tubes at the top until something is in the way, and the uppermost one always has the lenses. */
    @GameTest(template = "empty")
    public static void periscopeGrowsFromBelow(GameTestHelper h) {
        h.setBlock(AT, ModBlocks.PERISCOPE.get());
        h.setBlock(AT.above(4), Blocks.STONE);
        head(h, 0);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(h.absoluteVec(new Vec3(1.5, 1, 1.5)));
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.PERISCOPE_TUBE.get(), 5));
        for (int i = 1; i <= 5; i++) {
            h.useBlock(i == 2 ? AT.above() : AT, player);
            head(h, Math.min(i, 3));
        }
        h.assertTrue(player.getMainHandItem().getCount() == 2, "used up " + (5 - player.getMainHandItem().getCount()));
        h.setBlock(AT.above(2), Blocks.AIR);
        head(h, 1);
        h.succeed();
    }
}
