package io.github.nishiki001.rttc.content.copper;

import io.github.nishiki001.rttc.RTTC;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.HoneycombItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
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

    /** Thousands of random ticks change nothing; neither do honeycomb and axes. */
    @GameTest(template = EMPTY)
    public static void copperNeverChanges(GameTestHelper h) {
        BlockPos pos = new BlockPos(2, 2, 2);
        for (Block block : new Block[] {Blocks.COPPER_BLOCK, Blocks.EXPOSED_COPPER, Blocks.CUT_COPPER_STAIRS}) {
            h.setBlock(pos, block);
            for (int i = 0; i < 5000; i++) {
                h.getBlockState(pos).randomTick(h.getLevel(), h.absolutePos(pos), h.getLevel().random);
            }
            h.assertBlockPresent(block, pos);
        }
        h.setBlock(pos, Blocks.COPPER_BLOCK);
        h.assertTrue(HoneycombItem.getWaxed(h.getBlockState(pos)).isEmpty(), "copper must not be waxable");
        h.setBlock(pos, Blocks.WAXED_EXPOSED_COPPER);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_AXE));
        h.useBlock(pos, player);
        h.assertBlockPresent(Blocks.WAXED_EXPOSED_COPPER, pos);
        h.succeed();
    }

    @GameTest(template = EMPTY)
    public static void onlyThePlainBlockIsCraftable(GameTestHelper h) {
        var recipes = h.getLevel().getRecipeManager();
        for (String present : new String[] {"copper_block", "copper_ingot", "lightning_rod"}) {
            h.assertTrue(recipes.byKey(ResourceLocation.withDefaultNamespace(present)).isPresent(), present + " recipe missing");
        }
        h.assertTrue(PlainCopper.HIDDEN.get().size() > 50, "hidden copper items: " + PlainCopper.HIDDEN.get().size());
        for (RecipeHolder<?> recipe : recipes.getRecipes()) {
            ItemStack result = recipe.value().getResultItem(h.getLevel().registryAccess());
            h.assertFalse(PlainCopper.HIDDEN.get().contains(result.getItem()), recipe.id() + " still makes " + result);
        }
        h.succeed();
    }
}
