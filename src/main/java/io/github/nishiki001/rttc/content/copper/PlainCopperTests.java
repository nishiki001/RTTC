package io.github.nishiki001.rttc.content.copper;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.world.classic.ClassicWorld;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.HoneycombItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class PlainCopperTests {
    private static final String EMPTY = "empty";

    private PlainCopperTests() {}

    /** In Classic worlds, thousands of random ticks change nothing, and neither do honeycomb and axes. */
    @GameTest(template = EMPTY)
    public static void copperNeverChangesInClassic(GameTestHelper h) {
        BlockPos pos = new BlockPos(2, 2, 2);
        ClassicWorld.setActive(true);
        try {
            for (Block block : new Block[] {Blocks.COPPER_BLOCK, Blocks.EXPOSED_COPPER, Blocks.CUT_COPPER_STAIRS}) {
                h.setBlock(pos, block);
                randomTicks(h, pos);
                h.assertBlockPresent(block, pos);
            }
            h.setBlock(pos, Blocks.COPPER_BLOCK);
            h.assertTrue(HoneycombItem.getWaxed(h.getBlockState(pos)).isEmpty(), "copper must not be waxable");
            h.setBlock(pos, Blocks.WAXED_EXPOSED_COPPER);
            Player player = h.makeMockPlayer(GameType.SURVIVAL);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_AXE));
            h.useBlock(pos, player);
            h.assertBlockPresent(Blocks.WAXED_EXPOSED_COPPER, pos);
        } finally {
            ClassicWorld.setActive(false);
        }
        h.succeed();
    }

    /** The test world isn't Classic, so copper is vanilla's here. */
    @GameTest(template = EMPTY)
    public static void copperIsVanillaElsewhere(GameTestHelper h) {
        BlockPos pos = new BlockPos(2, 2, 2);
        h.assertFalse(ClassicWorld.active(), "the test world must not count as Classic");
        h.setBlock(pos, Blocks.COPPER_BLOCK);
        h.assertTrue(HoneycombItem.getWaxed(h.getBlockState(pos)).isPresent(), "copper should be waxable");
        randomTicks(h, pos);
        h.assertFalse(h.getBlockState(pos).is(Blocks.COPPER_BLOCK), "copper should weather");
        h.assertTrue(h.getLevel().getRecipeManager().byKey(ResourceLocation.withDefaultNamespace("cut_copper")).isPresent(),
                "cut copper should be craftable");
        h.succeed();
    }

    @GameTest(template = EMPTY)
    public static void onlyThePlainBlockIsCraftableInClassic(GameTestHelper h) {
        var all = h.getLevel().getRecipeManager().getRecipes();
        var kept = PlainCopper.withoutHidden(all, h.getLevel().registryAccess());
        h.assertTrue(all.size() - kept.size() > 100, "copper recipes removed: " + (all.size() - kept.size()));
        for (String present : new String[] {"copper_block", "copper_ingot", "lightning_rod"}) {
            h.assertTrue(kept.stream().anyMatch(r -> r.id().equals(ResourceLocation.withDefaultNamespace(present))), present + " recipe missing");
        }
        h.succeed();
    }

    private static void randomTicks(GameTestHelper h, BlockPos pos) {
        for (int i = 0; i < 5000; i++) {
            h.getBlockState(pos).randomTick(h.getLevel(), h.absolutePos(pos), h.getLevel().random);
        }
    }
}
