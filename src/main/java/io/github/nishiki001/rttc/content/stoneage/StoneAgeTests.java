package io.github.nishiki001.rttc.content.stoneage;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModItems;
import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.ServerAdvancementManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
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

    /** A failed try must not go on to vanilla's fire, which would burn the pit down. */
    @GameTest(template = EMPTY)
    public static void fireStarterLightsCharcoalPit(GameTestHelper h) {
        BlockPos a = new BlockPos(2, 2, 2);
        buildCoveredPile(h, a, a.east());
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        BlockHitResult hit = new BlockHitResult(h.absolutePos(a).getCenter().add(0, 0.5, 0), Direction.UP, h.absolutePos(a), false);
        for (int i = 0; i < 200 && h.getBlockState(a).is(Blocks.OAK_LOG); i++) {
            ItemStack stack = new ItemStack(ModItems.FIRE_STARTER.get());
            player.setItemInHand(InteractionHand.MAIN_HAND, stack);
            var event = new PlayerInteractEvent.RightClickBlock(player, InteractionHand.MAIN_HAND, h.absolutePos(a), hit);
            CharcoalPit.onRightClickBlock(event);
            h.assertTrue(event.isCanceled() && stack.getDamageValue() == 1, "every try should be handled by the pit and cost 1 use");
        }
        h.assertBlockPresent(ModBlocks.SMOULDERING_LOG_PILE.get(), a);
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

    private static final BlockPos CONTROLLER = new BlockPos(3, 1, 2); // faces north, so the shaft is at z = 3

    private static BloomeryBlockEntity buildBloomery(GameTestHelper h) {
        BloomeryBlock.PATTERN.forEach(CONTROLLER, Direction.NORTH, (pos, part) -> {
            if (part.block() != null) {
                h.setBlock(pos, part.block().get());
            }
        });
        h.setBlock(CONTROLLER, ModBlocks.BLOOMERY.get());
        return h.getBlockEntity(CONTROLLER);
    }

    /** The pattern system has its own tests; this checks the bloomery's shape. */
    @GameTest(template = EMPTY)
    public static void bloomeryNeedsItsShell(GameTestHelper h) {
        BloomeryBlockEntity be = buildBloomery(h);
        BlockPos base = CONTROLLER.south();
        var materials = BloomeryBlock.PATTERN.materials();
        h.assertTrue(materials.equals(Map.of(ModBlocks.ADOBE_BRICKS.get(), 28)), "the wiki says 28 bricks, the pattern has " + materials);
        h.assertTrue(be.isFormed(), "a finished shell should count");
        h.setBlock(base.above(), Blocks.SNOW);
        h.assertTrue(be.isFormed(), "snow in the shaft should not matter");
        h.setBlock(base.above(3), Blocks.STONE);
        h.assertFalse(be.isFormed(), "the top must stay open");
        h.setBlock(base.above(3), Blocks.AIR);
        h.setBlock(base.above(2).east(), Blocks.AIR);
        h.assertFalse(be.isFormed(), "a hole in the wall should count");
        h.setBlock(base.above(2).east(), ModBlocks.ADOBE_BRICKS.get());
        h.setBlock(base, Blocks.AIR);
        h.assertFalse(be.isFormed(), "the base must be solid");
        h.succeed();
    }

    /** 3 raw iron and 4 charcoal, lit through the menu: 3 ingots after 3 x 60 s, then it goes out with 1 charcoal left. */
    @GameTest(template = EMPTY, timeoutTicks = 3 * BloomeryBlockEntity.TICKS_PER_ORE + 100)
    public static void bloomerySmeltsIron(GameTestHelper h) {
        BloomeryBlockEntity be = buildBloomery(h);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        AbstractContainerMenu menu = be.createMenu(1, player.getInventory(), player);
        ItemStack flintAndSteel = new ItemStack(Items.FLINT_AND_STEEL);
        menu.setCarried(flintAndSteel);
        menu.clickMenuButton(player, BloomeryMenu.IGNITE);
        h.assertFalse(be.isLit(), "must not light while empty");
        h.assertTrue(flintAndSteel.getDamageValue() == 0, "a click that can't light must not wear down the lighter");
        be.setItem(BloomeryBlockEntity.ORE, new ItemStack(Items.RAW_IRON, 3));
        be.setItem(BloomeryBlockEntity.FUEL, new ItemStack(Items.CHARCOAL, 4));
        h.runAfterDelay(10, () -> {
            h.assertTrue(be.getItem(BloomeryBlockEntity.FUEL).isEmpty(), "charcoal should move into the fuel bar while unlit");
            menu.clickMenuButton(player, BloomeryMenu.IGNITE);
            h.assertTrue(be.isLit(), "should light with ore and fuel");
            h.assertTrue(flintAndSteel.getDamageValue() == 1, "lighting should use up 1 durability");
            h.succeedWhen(() -> {
                h.assertTrue(be.getItem(BloomeryBlockEntity.OUTPUT).getCount() == 3, "ingots: " + be.getItem(BloomeryBlockEntity.OUTPUT));
                h.assertFalse(be.isLit(), "should go out when the ore is used up");
                h.setBlock(CONTROLLER, Blocks.AIR);
                h.assertItemEntityCountIs(Items.CHARCOAL, CONTROLLER, 2, 1);
                h.assertItemEntityCountIs(Items.IRON_INGOT, CONTROLLER, 2, 3);
            });
        });
    }

    /** Real hoppers on a finished tower: one into the mouth feeds ore and charcoal, one underneath takes the iron. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void bloomeryWorksWithHoppers(GameTestHelper h) {
        BloomeryBlockEntity be = buildBloomery(h);
        h.setBlock(CONTROLLER.north(), Blocks.HOPPER.defaultBlockState().setValue(HopperBlock.FACING, Direction.SOUTH));
        h.setBlock(CONTROLLER.below(), Blocks.HOPPER);
        HopperBlockEntity in = h.getBlockEntity(CONTROLLER.north()), out = h.getBlockEntity(CONTROLLER.below());
        in.setItem(0, new ItemStack(Items.RAW_IRON, 2));
        in.setItem(1, new ItemStack(Items.CHARCOAL, 1));
        in.setItem(2, new ItemStack(Items.IRON_INGOT, 1));
        be.setItem(BloomeryBlockEntity.OUTPUT, new ItemStack(Items.IRON_INGOT, 2));
        h.succeedWhen(() -> {
            h.assertTrue(be.getItem(BloomeryBlockEntity.ORE).getCount() == 2 && be.canLight(), "ore and charcoal should go in");
            h.assertTrue(out.countItem(Items.IRON_INGOT) == 2 && out.countItem(Items.RAW_IRON) == 0, "only the iron should come out");
            h.assertTrue(in.countItem(Items.IRON_INGOT) == 1, "ingots must not go in");
        });
    }

    @GameTest(template = EMPTY)
    public static void bloomeryMenuHandlesShiftClicksAndBrokenWalls(GameTestHelper h) {
        BloomeryBlockEntity be = buildBloomery(h);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        AbstractContainerMenu menu = be.createMenu(1, player.getInventory(), player);
        int hotbar = BloomeryBlockEntity.SLOTS + 27;
        be.setItem(BloomeryBlockEntity.OUTPUT, new ItemStack(Items.IRON_INGOT, 2));
        player.getInventory().setItem(0, new ItemStack(Items.IRON_INGOT, 5));
        player.getInventory().setItem(1, new ItemStack(Items.RAW_IRON, 5));
        player.getInventory().setItem(2, new ItemStack(Items.CHARCOAL, 5));
        for (int i = 0; i < 3; i++) {
            menu.quickMoveStack(player, hotbar + i);
        }
        h.assertTrue(be.getItem(BloomeryBlockEntity.OUTPUT).getCount() == 2, "ingots must not go back into the output");
        h.assertTrue(be.getItem(BloomeryBlockEntity.ORE).getCount() == 5 && be.getItem(BloomeryBlockEntity.FUEL).getCount() == 5,
                "raw iron and charcoal should go into their slots");
        h.assertTrue(player.getInventory().countItem(Items.IRON_INGOT) == 5, "no ingot may be lost or copied");
        h.runAfterDelay(10, () -> {
            h.setBlock(CONTROLLER.above(), Blocks.AIR);
            ItemStack lighter = new ItemStack(Items.FLINT_AND_STEEL);
            menu.setCarried(lighter);
            menu.clickMenuButton(player, BloomeryMenu.IGNITE);
            h.assertFalse(be.isLit(), "must not light without its wall");
            h.assertTrue(lighter.getDamageValue() == 0, "and must not wear down the lighter");
            h.succeed();
        });
    }

    @GameTest(template = EMPTY)
    public static void bloomeryGoesOutWithoutItsWall(GameTestHelper h) {
        BloomeryBlockEntity be = buildBloomery(h);
        be.setItem(BloomeryBlockEntity.ORE, new ItemStack(Items.RAW_IRON, 3));
        be.setItem(BloomeryBlockEntity.FUEL, new ItemStack(Items.CHARCOAL, 3));
        h.runAfterDelay(10, () -> {
            be.setLit(true);
            h.setBlock(CONTROLLER.above(), Blocks.AIR);
        });
        h.runAfterDelay(45, () -> {
            h.assertFalse(be.isLit(), "should go out when a wall is broken");
            h.succeed();
        });
    }

    /** About 40% of tries work, and every try costs one use. */
    @GameTest(template = EMPTY)
    public static void fireStarterSometimesFails(GameTestHelper h) {
        int lit = 0, tries = 0, broken = 0;
        ItemStack stack = ItemStack.EMPTY;
        while (tries < 4000) {
            if (stack.isEmpty()) {
                stack = new ItemStack(ModItems.FIRE_STARTER.get());
                broken++;
            }
            tries++;
            lit += FireStarterItem.strike(h.getLevel(), h.absolutePos(CONTROLLER).getCenter(), stack, null, item -> {}) ? 1 : 0;
        }
        h.assertTrue(broken == tries / FireStarterItem.USES, "each should last 8 tries; used up " + broken);
        h.assertTrue(lit > tries * 0.35 && lit < tries * 0.45, "lit " + lit + " of " + tries);
        h.succeed();
    }

    /** On a real block: tries either do nothing or place fire, and always wear the item down. */
    @GameTest(template = EMPTY)
    public static void fireStarterLightsBlocks(GameTestHelper h) {
        BlockPos ground = new BlockPos(3, 1, 3);
        h.setBlock(ground, Blocks.NETHERRACK);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        BlockHitResult hit = new BlockHitResult(h.absolutePos(ground).getCenter().add(0, 0.5, 0), Direction.UP, h.absolutePos(ground), false);
        for (int i = 0; i < 200; i++) {
            ItemStack stack = new ItemStack(ModItems.FIRE_STARTER.get());
            player.setItemInHand(InteractionHand.MAIN_HAND, stack);
            stack.useOn(new UseOnContext(h.getLevel(), player, InteractionHand.MAIN_HAND, stack, hit));
            if (h.getBlockState(ground.above()).is(Blocks.FIRE)) {
                h.setBlock(ground.above(), Blocks.AIR);
                h.succeed();
                return;
            }
            h.assertTrue(stack.getDamageValue() == 1, "a failed try should cost 1 use, cost " + stack.getDamageValue());
        }
        h.fail("200 tries never made fire");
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
        for (String present : new String[] {"flint_pickaxe", "flint_axe", "flint_shovel", "flint_hoe", "flint_sword", "bloomery",
                "fire_starter", "adobe", "adobe_brick", "adobe_bricks"}) {
            h.assertTrue(recipes.byKey(RTTC.id(present)).isPresent(), "rttc:" + present + " recipe missing");
        }
        // Like vanilla bricks: one adobe is one brick, and four bricks are one block.
        ItemStack brick = recipes.getRecipeFor(RecipeType.SMELTING, new SingleRecipeInput(new ItemStack(ModItems.ADOBE.get())), h.getLevel())
                .orElseThrow().value().getResultItem(h.getLevel().registryAccess());
        h.assertTrue(brick.is(ModItems.ADOBE_BRICK.get()) && brick.getCount() == 1, "adobe smelts into " + brick);
        CraftingInput four = CraftingInput.of(2, 2, Collections.nCopies(4, brick));
        ItemStack block = recipes.getRecipeFor(RecipeType.CRAFTING, four, h.getLevel())
                .orElseThrow().value().assemble(four, h.getLevel().registryAccess());
        h.assertTrue(block.is(ModItems.ADOBE_BRICKS.get()) && block.getCount() == 1, "4 adobe bricks make " + block);
        // Or four at once: the same block for a quarter of the time.
        CraftingInput damp = CraftingInput.of(2, 2, Collections.nCopies(4, ModItems.ADOBE.toStack()));
        ItemStack unfired = recipes.getRecipeFor(RecipeType.CRAFTING, damp, h.getLevel()).orElseThrow().value().assemble(damp, h.getLevel().registryAccess());
        ItemStack fired = recipes.getRecipeFor(RecipeType.SMELTING, new SingleRecipeInput(unfired), h.getLevel()).orElseThrow().value().getResultItem(h.getLevel().registryAccess());
        h.assertTrue(unfired.getCount() == 1 && fired.is(ModItems.ADOBE_BRICKS.get()) && fired.getCount() == 1, unfired + " smelts into " + fired);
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

    /** Every one is there with its parents, and a bloomery counts only when it is finished. */
    @GameTest(template = EMPTY)
    public static void advancementsFollowTheProgression(GameTestHelper h) {
        ServerAdvancementManager all = h.getLevel().getServer().getAdvancements();
        for (String last : List.of("farming", "charcoal", "metal_chest", "saw", "bellows", "agitated_vat", "tin", "trip_hammer", "large_boiler", "steam_bloomery", "steam_crucible", "pump", "drill", "beam_engine", "stamp_mill", "whistle", "gauge", "builders_wand", "pizza", "battery_bank", "hang_glider", "ender_crate", "moon_ruin", "moon_field", "moon_landing", "recall_device", "life_support", "weather_station", "moon_panel", "road_car", "moon_boots", "moon", "mission_control", "parcel_office", "collector", "neon_sign", "experience_drain", "monster_machine", "freezer", "passenger_tube", "coffee", "radar", "phonograph", "paint_sprayer", "feeding_trough", "flood_gate", "level_crossing", "launch_pad", "power_line", "keypad", "station_clock", "canned_food", "calliope", "sprinkler", "spring_boots", "steamboat", "sentry_gun", "builder", "land_mine", "scrap_box", "charging_pad", "bunker", "weather_rocket", "display_board", "magnet", "ender_pouch", "zip_line", "redstone_cable", "ruin", "matter_fabricator", "logic_plate", "block_breaker", "crate", "hot_air_balloon", "steam_cannon", "ore_scanner", "radio", "locomotive", "tunnel_bore", "macerator", "tesla_coil", "quarry", "steam_turbine", "reactor", "diesel_engine", "diesel_locomotive", "asphalt", "shutter", "dynamite", "mining_laser", "filler", "solar_panel", "nuke", "teleporter", "force_field", "electric_drill", "chainsaw", "jetpack", "rock_drill", "diving_helmet", "tea", "fruit", "cultivator", "winch", "conveyor_belt", "pipes")) {
            AdvancementNode node = all.tree().get(RTTC.id(last));
            h.assertTrue(node != null && node.root().holder().id().equals(RTTC.id("root")), last + " should be in the tab");
        }
        BloomeryBlockEntity bloomery = buildBloomery(h);
        ServerPlayer player = h.makeMockServerPlayerInLevel();
        try {
            BlockPos wall = CONTROLLER.above();
            BlockState brick = h.getBlockState(wall);
            h.setBlock(wall, Blocks.AIR);
            h.useBlock(CONTROLLER, player);
            h.assertFalse(isDone(player, "bloomery"), "it isn't finished yet");
            h.setBlock(wall, brick);
            h.assertTrue(bloomery.isFormed(), "should be finished again");
            h.useBlock(CONTROLLER, player);
            h.assertTrue(isDone(player, "bloomery"), "should count now");
            h.assertFalse(isDone(player, "iron"), "no iron yet");
            player.getInventory().add(new ItemStack(Items.IRON_INGOT));
            player.inventoryMenu.broadcastChanges();
            h.assertTrue(isDone(player, "iron"), "an ingot should count");
        } finally {
            h.getLevel().getServer().getPlayerList().remove(player);
        }
        h.succeed();
    }

    private static boolean isDone(ServerPlayer player, String name) {
        return player.getAdvancements().getOrStartProgress(player.server.getAdvancements().get(RTTC.id(name))).isDone();
    }

    /** Fresh ore within a minute lights it again. Later, or with a broken wall, somebody has to. */
    @GameTest(template = EMPTY, timeoutTicks = 1700)
    public static void embersLightAgain(GameTestHelper h) {
        BloomeryBlockEntity be = buildBloomery(h);
        be.setItem(BloomeryBlockEntity.FUEL, new ItemStack(Items.CHARCOAL, 4));
        ItemStack ore = new ItemStack(Items.RAW_IRON);
        BlockPos wall = CONTROLLER.above();
        h.startSequence().thenExecuteAfter(30, () -> {
            be.setItem(BloomeryBlockEntity.ORE, ore.copy());
            h.assertTrue(be.canLight(), "has all it needs");
        }).thenExecuteAfter(30, () -> h.assertFalse(be.isLit(), "never lit, so there are no embers")).thenExecute(() -> {
            be.setLit(true);
            be.setItem(BloomeryBlockEntity.ORE, ItemStack.EMPTY);
        }).thenExecuteAfter(5, () -> {
            h.assertFalse(be.isLit(), "out of ore");
            h.setBlock(wall, Blocks.AIR);
            be.setItem(BloomeryBlockEntity.ORE, ore.copy());
        }).thenExecuteAfter(30, () -> h.assertFalse(be.isLit(), "not with a hole in it")).thenExecute(() -> h.setBlock(wall, ModBlocks.ADOBE_BRICKS.get()))
                .thenWaitUntil(() -> h.assertTrue(be.isLit(), "lights again"))
                .thenExecute(() -> be.setItem(BloomeryBlockEntity.ORE, ItemStack.EMPTY))
                .thenExecuteAfter(1230, () -> be.setItem(BloomeryBlockEntity.ORE, ore.copy()))
                .thenExecuteAfter(30, () -> h.assertFalse(be.isLit(), "the embers are cold")).thenSucceed();
    }
}
