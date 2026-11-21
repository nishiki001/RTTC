package io.github.nishiki001.rttc.content.stoneage;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.io.IOException;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** M3 GameTests. Run with ./gradlew runGameTestServer; all use the empty template data/rttc/structure/empty.nbt. */
@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class StoneAgeTests {
    private static final String EMPTY = "empty";

    private StoneAgeTests() {}

    /** Two oak logs in a dirt shell, vent on top of the first: lights and turns into charcoal piles. */
    @GameTest(template = EMPTY, timeoutTicks = 8 * SmoulderingLogPileBlock.STAGE_TICKS + 200)
    public static void charcoalPitBurnsWhenCovered(GameTestHelper h) {
        BlockPos a = new BlockPos(2, 2, 2), b = new BlockPos(3, 2, 2);
        buildCoveredPile(h, a, b);
        CharcoalPit.Check check = CharcoalPit.check(h.getLevel(), h.absolutePos(a), Direction.UP);
        h.assertTrue(check.ok(), "covered pile should light, gap=" + check.gap());
        h.assertTrue(check.logs().size() == 2, "pile should have 2 logs, has " + check.logs().size());
        CharcoalPit.ignite(h.getLevel(), check.logs());
        h.assertBlockPresent(ModBlocks.SMOULDERING_LOG_PILE.get(), a);
        h.succeedWhen(() -> {
            h.assertBlockPresent(ModBlocks.CHARCOAL_PILE.get(), a);
            h.assertBlockPresent(ModBlocks.CHARCOAL_PILE.get(), b);
        });
    }

    /** Same pile with one side opened: refuses and names the gap. */
    @GameTest(template = EMPTY)
    public static void charcoalPitRefusesWithGap(GameTestHelper h) {
        BlockPos a = new BlockPos(2, 2, 2), b = new BlockPos(3, 2, 2);
        buildCoveredPile(h, a, b);
        h.setBlock(b.east(), Blocks.AIR);
        CharcoalPit.Check check = CharcoalPit.check(h.getLevel(), h.absolutePos(a), Direction.UP);
        h.assertFalse(check.ok(), "pile with an open side must not light");
        h.assertTrue(h.absolutePos(b.east()).equals(check.gap()), "gap should be the opened block, was " + check.gap());
        h.succeed();
    }

    /** A lone log standing on grass (like a tree trunk) is not a pit attempt, so vanilla fire stays possible. */
    @GameTest(template = EMPTY)
    public static void charcoalPitIgnoresLoneLogOnGrass(GameTestHelper h) {
        BlockPos log = new BlockPos(3, 2, 3);
        h.setBlock(log.below(), Blocks.GRASS_BLOCK);
        h.setBlock(log, Blocks.OAK_LOG);
        CharcoalPit.Check check = CharcoalPit.check(h.getLevel(), h.absolutePos(log), Direction.NORTH);
        h.assertFalse(check.ok(), "a lone log must not light as a pit");
        h.assertFalse(check.looksLikePit(), "a lone log on grass must not look like a pit (covered=" + check.covered() + ")");
        h.succeed();
    }

    private static void buildCoveredPile(GameTestHelper h, BlockPos a, BlockPos b) {
        for (int x = a.getX() - 1; x <= b.getX() + 1; x++) {
            for (int y = a.getY() - 1; y <= a.getY() + 1; y++) {
                for (int z = a.getZ() - 1; z <= a.getZ() + 1; z++) {
                    h.setBlock(new BlockPos(x, y, z), Blocks.DIRT);
                }
            }
        }
        h.setBlock(a, Blocks.OAK_LOG);
        h.setBlock(b, Blocks.OAK_LOG);
        h.setBlock(a.above(), Blocks.AIR); // the vent
    }

    /** 3 ore + 3 fuel, lit: 3 ingots after 3 x 15 s, then it goes out. */
    @GameTest(template = EMPTY, timeoutTicks = 3 * BloomeryBlockEntity.TICKS_PER_ORE + 100)
    public static void bloomerySmeltsIron(GameTestHelper h) {
        BlockPos p = new BlockPos(2, 2, 2);
        h.setBlock(p, ModBlocks.BLOOMERY.get());
        BloomeryBlockEntity be = h.getBlockEntity(p);
        h.assertTrue(be.tryLight() != null, "must not light while empty");
        h.assertTrue(be.addOre(3) == 3 && be.addFuel(3) == 3, "should accept 3 ore and 3 fuel");
        h.assertTrue(be.tryLight() == null, "should light with 3 ore and 3 fuel");
        h.succeedWhen(() -> {
            h.assertTrue(be.ingots() == 3, "ingots: " + be.ingots());
            h.assertFalse(be.isLit(), "should go out when the ore is used up");
        });
    }

    /** A birch log on the stump splits into 6 birch planks. */
    @GameTest(template = EMPTY)
    public static void stumpSplitsLogIntoSixPlanks(GameTestHelper h) {
        BlockPos p = new BlockPos(2, 2, 2);
        h.setBlock(p, ModBlocks.WORK_STUMP.get());
        WorkStumpBlockEntity be = h.getBlockEntity(p);
        be.setLog(new ItemStack(Items.BIRCH_LOG));
        ItemStack planks = be.split(h.getLevel());
        h.assertTrue(planks.is(Items.BIRCH_PLANKS) && planks.getCount() == WorkStumpBlockEntity.PLANKS_PER_LOG,
                "expected 6 birch planks, got " + planks);
        h.assertTrue(be.isEmpty(), "stump should be empty after splitting");
        h.succeed();
    }

    /**
     * Wooden tools and furnace iron are disabled; flint tools and the M3 blocks are craftable.
     * Our neoforge:false copies must be the top-most copy: NeoForge ships its own versions of some vanilla recipes
     * (wooden tools), so RTTC is ordered AFTER neoforge in neoforge.mods.toml.
     */
    @GameTest(template = EMPTY)
    public static void recipesMatchTheStoneAge(GameTestHelper h) {
        var server = h.getLevel().getServer();
        RecipeManager recipes = h.getLevel().getRecipeManager();
        for (String gone : new String[] {"wooden_pickaxe", "wooden_axe", "wooden_shovel", "wooden_hoe", "wooden_sword",
                "iron_ingot_from_smelting_raw_iron", "iron_ingot_from_smelting_iron_ore", "iron_ingot_from_smelting_deepslate_iron_ore",
                "iron_ingot_from_blasting_raw_iron", "iron_ingot_from_blasting_iron_ore", "iron_ingot_from_blasting_deepslate_iron_ore"}) {
            List<Resource> stack = server.getResourceManager()
                    .getResourceStack(ResourceLocation.withDefaultNamespace("recipe/" + gone + ".json"));
            h.assertTrue(stack.stream().anyMatch(StoneAgeTests::readsFalseCondition), "no neoforge:false override shipped for " + gone);
            h.assertTrue(recipes.byKey(ResourceLocation.withDefaultNamespace(gone)).isEmpty(), gone + " should be disabled; top copy is from "
                    + stack.get(stack.size() - 1).sourcePackId() + " (stack " + stack.stream().map(Resource::sourcePackId).toList() + ")");
        }
        for (String present : new String[] {"flint_pickaxe", "flint_axe", "flint_shovel", "flint_hoe", "flint_sword", "work_stump", "bloomery"}) {
            h.assertTrue(recipes.byKey(RTTC.id(present)).isPresent(), "rttc:" + present + " recipe missing");
        }
        h.succeed();
    }

    private static boolean readsFalseCondition(Resource resource) {
        try (var reader = resource.openAsReader()) {
            String json = reader.lines().reduce("", String::concat);
            return json.contains("neoforge:conditions") && json.contains("neoforge:false");
        } catch (IOException e) {
            return false;
        }
    }
}
