package io.github.nishiki001.rttc.content.progress;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.bees.BeeBreed;
import io.github.nishiki001.rttc.content.drinks.Brew;
import io.github.nishiki001.rttc.content.moon.Rocket;
import io.github.nishiki001.rttc.content.orchard.Fruit;
import io.github.nishiki001.rttc.content.orchard.Timber;
import io.github.nishiki001.rttc.kinetic.ProcessingRecipe;
import io.github.nishiki001.rttc.multiblock.MultiblockController;
import io.github.nishiki001.rttc.registry.Liquid;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModItems;
import io.github.nishiki001.rttc.registry.ModRecipes;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Plays through the whole mod on paper: starts with what one finds in a Classic world, which has less than a normal one, and does everything that is
 * possible with it until nothing new comes out. Things that aren't recipes stand in {@link #steps}. Trades, ruins and other luck don't count, unless
 * there is no other way and it is said so there.
 */
@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class ReachableTests {
    private static final String NETHER = "the Nether", MOON = "the Moon", MARS = "Mars", BELT = "the asteroid belt";

    /** What grows, lies around and drops in all worlds, and in Classic ones, too. */
    private static final List<String> FOUND = List.of("oak_log birch_log spruce_log jungle_log oak_sapling birch_sapling spruce_sapling jungle_sapling apple cobblestone stone dirt grass_block sand gravel flint clay_ball coal raw_iron",
            "raw_copper raw_gold redstone lapis_lazuli diamond emerald obsidian ice snowball sandstone cactus sugar_cane pumpkin melon_slice wheat_seeds wheat vine lily_pad brown_mushroom red_mushroom dandelion poppy blue_orchid azure_bluet",
            "dead_bush fern large_fern short_grass cocoa_beans water_bucket lava_bucket milk_bucket leather beef porkchop chicken mutton rabbit rabbit_hide feather egg white_wool string spider_eye bone gunpowder rotten_flesh slime_ball ink_sac ender_pearl",
            "carrot potato beetroot_seeds beetroot oak_leaves birch_leaves spruce_leaves jungle_leaves bookshelf sponge prismarine_shard prismarine_crystals rose_bush lilac peony sunflower tall_grass snow_block red_tulip orange_tulip white_tulip pink_tulip oxeye_daisy allium cornflower lily_of_the_valley");
    private static final List<String> FOUND_IN_NETHER = List.of("netherrack nether_quartz quartz glowstone_dust blaze_rod ghast_tear magma_cream soul_sand nether_wart crimson_roots crimson_stem warped_stem wither_skeleton_skull gold_nugget ancient_debris basalt blackstone");

    /** Something that isn't a recipe: with all of these one gets those. Both can be items, or words for anything else. */
    private record Step(List<Object> needs, List<Object> gives) {}

    private final Set<Object> have = new HashSet<>();
    private final List<Step> steps = new ArrayList<>();

    private static Object thing(Object thing) {
        return thing instanceof ItemLike like ? like.asItem() : thing;
    }

    private void step(List<?> needs, Object... gives) {
        this.steps.add(new Step(needs.stream().map(ReachableTests::thing).toList(), Stream.of(gives).map(ReachableTests::thing).toList()));
    }

    private static Item[] vanilla(List<String> names) {
        return names.stream().flatMap(line -> Arrays.stream(line.split(" "))).map(name -> BuiltInRegistries.ITEM.getOptional(ResourceLocation.withDefaultNamespace(name))).flatMap(Optional::stream).toArray(Item[]::new);
    }

    /** Whether a block and everything around it that makes it work can be there. */
    private static Object built(Block controller) {
        return "a whole " + BuiltInRegistries.BLOCK.getKey(controller).getPath();
    }

    private boolean allows(Ingredient ingredient) {
        return ingredient.isEmpty() || Arrays.stream(ingredient.getItems()).anyMatch(stack -> this.have.contains(stack.getItem()));
    }

    private void fluid(Liquid liquid, Object... needs) {
        step(List.of(needs), liquid.source.get());
        step(List.of(liquid.source.get(), Items.BUCKET), liquid.bucket);
    }

    private void steps() {
        step(List.of(), (Object[]) vanilla(FOUND));
        step(List.of(), ModItems.FLAX_SEEDS, ModItems.MAIZE, ModItems.RICE, ModItems.RAPESEED, ModItems.SLIME_BULB, ModItems.MOONBELL, ModItems.TEA_LEAVES, ModItems.COFFEE_BEANS, ModItems.RAW_TIN, Fluids.WATER);
        step(List.of(Items.IRON_PICKAXE), ModItems.RAW_URANIUM);
        step(List.of(Items.STONE_PICKAXE), ModItems.VOLCANIC_STONE, ModItems.SULPHUR_CRUST, ModItems.VOLCANIC_SOIL, ModItems.SULPHUR);
        step(List.of(Items.NETHERRACK), ModItems.SULPHUR);
        step(List.of(Items.NETHERRACK, Items.DIAMOND_PICKAXE), ModItems.SULPHUR_ORE);
        step(List.of(Fluids.WATER), ModBlocks.PEAT, ModBlocks.SINTER, ModBlocks.SMOKER_STONE, ModBlocks.BAUXITE, ModBlocks.SALT_CRUST, ModItems.SALT, ModBlocks.TREMOR_FERN, ModBlocks.GLOWCAP);
        step(List.of(), "only in a normal world"); // for the two ores that a Classic world lacks, and nothing else needs
        for (String ore : List.of("tin_ore", "uranium_ore", "deepslate_tin_ore", "deepslate_uranium_ore", "moon_cheese_ore", "moon_crystal_ore", "ilmenite_ore", "niobium_ore", "star_crystal_ore", "ion_crystal_ore")) {
            Object from = ore.startsWith("moon") || ore.startsWith("ilmenite") ? MOON : ore.startsWith("niobium") ? MARS : ore.startsWith("star") || ore.startsWith("ion") ? BELT : ore.startsWith("deepslate") ? "only in a normal world" : Fluids.WATER;
            step(List.of(from, Items.DIAMOND_PICKAXE), BuiltInRegistries.ITEM.get(RTTC.id(ore))); // and Silk Touch
        }
        for (Timber timber : Timber.values()) {
            for (var kind : List.of("log", "sapling", "leaves")) {
                BuiltInRegistries.ITEM.getOptional(RTTC.id(timber.name().toLowerCase(Locale.ROOT) + "_" + kind)).ifPresent(item -> step(List.of(), item));
            }
            step(List.of(Items.IRON_AXE), BuiltInRegistries.ITEM.get(RTTC.id("stripped_" + timber.name().toLowerCase(Locale.ROOT) + "_log")));
        }
        for (Fruit fruit : Fruit.values()) { // lemons and mangos fall from birches and jungle trees, walnuts and apples grow
            step(List.of(), fruit.item());
            step(List.of(ModItems.FRUIT_SAPLINGS.get(fruit)), ModItems.FRUIT_LEAVES.get(fruit));
        }
        step(List.of(Items.FLINT_AND_STEEL, Items.OBSIDIAN), NETHER);
        step(List.of(NETHER), (Object[]) vanilla(FOUND_IN_NETHER));
        step(List.of(NETHER), ModItems.FIRE_PEPPER);
        step(List.of(Items.ENDER_EYE), Items.END_STONE, Items.CHORUS_FRUIT, Items.SHULKER_SHELL, Items.DRAGON_BREATH, Items.ELYTRA);

        // bees: from wild nests, then bred
        for (BeeBreed breed : BeeBreed.values()) {
            List<Object> needs = breed.mother == null ? List.of(ModItems.BEE_SMOKER)
                    : List.of(ModItems.SWARMS.get(breed.mother), ModItems.SWARMS.get(breed.father), breed.isPicky() ? built(ModBlocks.GRAND_APIARY.get()) : ModBlocks.APIARY, ModItems.WOODEN_FRAME);
            step(needs, ModItems.SWARMS.get(breed), breed.combs().getItem());
        }

        // fluids
        step(List.of(ModBlocks.BOILER, Fluids.WATER), ModFluids.STEAM.get());
        fluid(ModFluids.CREOSOTE, built(ModBlocks.COKE_OVEN.get()), Items.COAL);
        fluid(ModFluids.OIL, ModBlocks.PUMP);
        for (Object out : List.of(ModFluids.DIESEL.source.get(), ModFluids.TAR.source.get(), ModFluids.KEROSENE.source.get(), ModFluids.PETROLEUM_GAS.get())) {
            step(List.of(built(ModBlocks.DISTILLATION_TOWER.get()), ModFluids.OIL.source.get()), out);
        }
        fluid(ModFluids.DIESEL, "only its bucket");
        fluid(ModFluids.TAR, "only its bucket");
        fluid(ModFluids.KEROSENE, "only its bucket");
        fluid(ModFluids.ROCKET_FUEL, built(ModBlocks.REFINERY.get()), ModFluids.KEROSENE.source.get());
        fluid(ModFluids.PLANT_OIL, ModBlocks.SEED_PRESS, ModItems.RAPESEED);
        fluid(ModFluids.ETHANOL, built(ModBlocks.FERMENTER.get()), Items.WHEAT, Fluids.WATER);
        fluid(ModFluids.BIODIESEL, built(ModBlocks.BIO_REFINERY.get()), ModFluids.PLANT_OIL.source.get(), ModFluids.ETHANOL.source.get());
        fluid(ModFluids.LUNAR_SOLUTION, built(ModBlocks.MIXING_TANK.get()), ModItems.MOON_DUST, Fluids.WATER);
        fluid(ModFluids.BRINE, built(ModBlocks.EVAPORATOR.get()), Fluids.WATER);
        fluid(ModFluids.EXPERIENCE, ModBlocks.EXPERIENCE_DRAIN);
        step(List.of(ModBlocks.AIR_COMPRESSOR), ModFluids.COMPRESSED_AIR.get());
        step(List.of(ModBlocks.PEAT), ModBlocks.DRIED_PEAT);
        step(List.of(ModBlocks.FREEZER, ModFluids.COMPRESSED_AIR.get()), ModFluids.LIQUID_NITROGEN.get());
        step(List.of(built(ModBlocks.COOLING_TOWER.get()), Fluids.WATER), ModFluids.COOLING_WATER.get());
        step(List.of(ModBlocks.BREWING_VAT, Items.NETHER_WART, Fluids.WATER), ModFluids.POTION.get());
        step(List.of(ModBlocks.ELECTROLYZER, Fluids.WATER), ModFluids.OXYGEN.get(), ModFluids.DEUTERIUM.get());

        // far away; on the first flight, on foot, and what stands in the ruins there, because nothing else brings potatoes to Mars
        step(rocket(Rocket.SMALL, ModFluids.ROCKET_FUEL.source.get()), MOON);
        step(List.of(MOON), ModItems.MOON_DUST, ModItems.MOON_ROCK, ModItems.MOON_CHEESE, ModItems.MOON_CRYSTAL, ModItems.MOON_STONE, ModItems.MARE_STONE, ModItems.ILMENITE);
        step(rocket(Rocket.LARGE, ModFluids.ROCKET_FUEL.source.get(), ModFluids.OXYGEN.get(), MOON), MARS, BELT);
        step(List.of(MARS), ModItems.MARS_DUST, ModItems.MARS_STONE, ModItems.BANDED_MARS_STONE, ModItems.RAW_NIOBIUM, ModItems.MARS_POTATO);
        step(List.of(BELT), ModItems.STAR_CRYSTAL, ModItems.ION_CRYSTAL, ModItems.ASTEROID_STONE);

        // what else one can do
        step(List.of(built(ModBlocks.BLOOMERY.get()), Items.RAW_IRON, Items.CHARCOAL), Items.IRON_INGOT);
        step(List.of(Items.OAK_LOG), Items.CHARCOAL);
        step(List.of(built(ModBlocks.BLAST_FURNACE.get()), Items.IRON_INGOT, ModItems.COKE), ModItems.STEEL_INGOT);
        step(List.of(ModBlocks.TREE_TAP, Items.GLASS_BOTTLE), ModItems.MAPLE_SYRUP);
        step(List.of(ModBlocks.RECYCLER), ModItems.SCRAP);
        step(List.of(ModItems.TIN_CAN, Items.BREAD), ModItems.CANNED_FOOD);
        step(List.of(ModBlocks.COFFEE_MACHINE, ModItems.CUP, ModItems.ROASTED_COFFEE_BEANS), ModItems.COFFEE);
        step(List.of(ModItems.POPCORN_MACHINE, ModItems.MAIZE, Items.PAPER), ModItems.POPCORN);
        step(List.of(ModBlocks.COFFEE_MACHINE, ModItems.CUP, ModItems.DRIED_TEA), ModItems.TEA);
        for (Brew brew : Brew.values()) {
            step(List.of(ModBlocks.KEG, ModItems.CUP, brew.ingredient()), ModItems.BREWS.get(brew));
        }
        ModItems.WOODWORK.forEach(work -> step(List.of(ModBlocks.WOODWORKING_BENCH, Items.OAK_PLANKS), work));
        step(List.of(ModBlocks.FUEL_PUMP, ModFluids.DEUTERIUM.get(), ModItems.EMPTY_BALLOON), ModItems.BALLOON);
        step(List.of(ModItems.WRAPPING_PAPER), ModItems.PRESENT);
        step(List.of(ModItems.MOWER, ModFluids.DIESEL.bucket), ModItems.LAWN);
        ModItems.RECORDS.forEach(record -> step(List.of(built(ModBlocks.EXPORT_DEPOT.get())), record));
        ModItems.TROPHIES.forEach(trophy -> step(List.of(built(ModBlocks.EXPORT_DEPOT.get())), trophy));
        for (Block block : BuiltInRegistries.BLOCK) {
            if (block instanceof MultiblockController controller) {
                List<Object> parts = new ArrayList<>(controller.multiblock().materials().keySet());
                parts.add(block);
                step(parts, built(block));
            }
        }
    }

    private static List<Object> rocket(Rocket rocket, Object... more) {
        List<Object> needs = new ArrayList<>(List.of(more));
        needs.add(built(ModBlocks.MISSION_CONTROL.get()));
        rocket.needs.forEach(need -> needs.add(need.item().get()));
        return needs;
    }

    /** Any one of these does it; nothing for those that anybody can do by hand or in a workbench. */
    private static Map<RecipeType<?>, List<Object>> machines() {
        Map<RecipeType<?>, List<Object>> machines = new HashMap<>();
        machines.put(RecipeType.SMELTING, List.of(Items.FURNACE));
        machines.put(RecipeType.BLASTING, List.of(Items.BLAST_FURNACE));
        machines.put(RecipeType.SMOKING, List.of(Items.SMOKER));
        machines.put(RecipeType.CAMPFIRE_COOKING, List.of(Items.CAMPFIRE));
        machines.put(RecipeType.STONECUTTING, List.of(Items.STONECUTTER));
        machines.put(RecipeType.SMITHING, List.of(Items.SMITHING_TABLE));
        machines.put(ModRecipes.SAWING.get(), List.of(ModBlocks.SAW));
        machines.put(ModRecipes.MILLING.get(), List.of(ModBlocks.MILLSTONE));
        machines.put(ModRecipes.TANNING.get(), List.of(ModBlocks.AGITATED_VAT));
        machines.put(ModRecipes.HAMMERING.get(), List.of(built(ModBlocks.TRIP_HAMMER.get())));
        machines.put(ModRecipes.LEACHING.get(), List.of(built(ModBlocks.LEACHING_PLANT.get())));
        machines.put(ModRecipes.STAMPING.get(), List.of(built(ModBlocks.STAMP_MILL.get())));
        machines.put(ModRecipes.ALLOYING.get(), List.of(built(ModBlocks.CRUCIBLE.get())));
        machines.put(ModRecipes.COKING.get(), List.of(built(ModBlocks.COKE_OVEN.get())));
        machines.put(ModRecipes.MACERATING.get(), List.of(ModBlocks.MACERATOR.asItem()));
        machines.put(ModRecipes.PRESSING.get(), List.of(ModBlocks.PLATE_PRESS.asItem()));
        machines.put(ModRecipes.ELECTROLYZING.get(), List.of(ModBlocks.ELECTROLYZER.asItem()));
        machines.put(ModRecipes.COPYING.get(), List.of(ModBlocks.MATTER_FABRICATOR.asItem()));
        machines.put(ModRecipes.ELECTRIC_SMELTING.get(), List.of(ModBlocks.ELECTRIC_FURNACE.asItem()));
        machines.put(ModRecipes.PRINTING.get(), List.of(ModBlocks.PRINTING_PRESS.asItem()));
        machines.put(ModRecipes.COLLIDING.get(), List.of(built(ModBlocks.PARTICLE_COLLIDER.get())));
        machines.put(ModRecipes.TRADING.get(), List.of(built(ModBlocks.RADIO_TELESCOPE.get()), ModItems.GOLDEN_RECORD.get()));
        machines.put(ModRecipes.CENTRIFUGING.get(), List.of(ModBlocks.CENTRIFUGE.asItem()));
        return machines;
    }

    private void use(GameTestHelper h, Recipe<?> recipe) {
        if (!recipe.getIngredients().stream().allMatch(this::allows)) {
            return;
        }
        if (recipe instanceof ProcessingRecipe processing) {
            FluidStack fluid = processing.fluidInput();
            if (!fluid.isEmpty() && !this.have.contains(fluid.getFluid())) {
                return;
            }
            processing.extras().forEach(extra -> this.have.add(extra.stack().getItem()));
        }
        ItemStack result = recipe.getResultItem(h.getLevel().registryAccess());
        if (!result.isEmpty()) {
            this.have.add(result.getItem());
        }
    }

    private void play(GameTestHelper h) {
        steps();
        Map<RecipeType<?>, List<Object>> machines = machines();
        int before;
        do {
            before = this.have.size();
            for (Step step : this.steps) {
                if (this.have.containsAll(step.needs)) {
                    this.have.addAll(step.gives);
                }
            }
            for (RecipeHolder<?> recipe : h.getLevel().getRecipeManager().getRecipes()) {
                List<Object> machine = machines.get(recipe.value().getType());
                if (machine == null || machine.stream().map(ReachableTests::thing).anyMatch(this.have::contains)) {
                    use(h, recipe.value());
                }
            }
        } while (this.have.size() > before);
    }

    /** What is needed somewhere, and nothing at all gives it: where the trouble begins. */
    private List<String> sources(GameTestHelper h) {
        Set<Object> given = new HashSet<>(), needed = new HashSet<>();
        for (Step step : this.steps) {
            given.addAll(step.gives);
            needed.addAll(step.needs);
        }
        for (RecipeHolder<?> recipe : h.getLevel().getRecipeManager().getRecipes()) {
            ItemStack result = recipe.value().getResultItem(h.getLevel().registryAccess());
            given.add(result.getItem());
            if (BuiltInRegistries.ITEM.getKey(result.getItem()).getNamespace().equals(RTTC.MODID)) {
                recipe.value().getIngredients().stream().filter(ingredient -> !allows(ingredient)).forEach(ingredient -> needed.add(ingredient.getItems()[0].getItem()));
            }
        }
        needed.removeAll(given);
        needed.removeAll(this.have);
        return needed.stream().map(String::valueOf).sorted().toList();
    }

    @GameTest(template = "empty")
    public static void everythingCanBeMade(GameTestHelper h) {
        ReachableTests test = new ReachableTests();
        test.play(h);
        List<String> missing = BuiltInRegistries.ITEM.entrySet().stream().filter(e -> e.getKey().location().getNamespace().equals(RTTC.MODID) && !test.have.contains(e.getValue())).map(e -> e.getKey().location().getPath()).sorted().toList();
        h.assertTrue(missing.isEmpty(), "nothing gives " + test.sources(h) + ", so nobody can make " + missing);
        h.succeed();
    }
}
