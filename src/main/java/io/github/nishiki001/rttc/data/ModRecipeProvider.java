package io.github.nishiki001.rttc.data;

import io.github.nishiki001.rttc.content.collider.CollidingRecipe;
import io.github.nishiki001.rttc.content.news.PrintingRecipe;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.bees.BeeBreed;
import io.github.nishiki001.rttc.content.bees.CentrifugingRecipe;
import io.github.nishiki001.rttc.content.bronze.AlloyingRecipe;
import io.github.nishiki001.rttc.content.builder.BlueprintCopyingRecipe;
import io.github.nishiki001.rttc.content.electric.CopyingRecipe;
import io.github.nishiki001.rttc.content.electric.ElectricSmeltingRecipe;
import io.github.nishiki001.rttc.content.electric.ElectrolyzingRecipe;
import io.github.nishiki001.rttc.content.electric.MaceratingRecipe;
import io.github.nishiki001.rttc.content.electric.PressingRecipe;
import io.github.nishiki001.rttc.content.farming.CanningRecipe;
import io.github.nishiki001.rttc.content.fluid.TankMaterial;
import io.github.nishiki001.rttc.content.kinetic.MillingRecipe;
import io.github.nishiki001.rttc.content.kinetic.SawingRecipe;
import io.github.nishiki001.rttc.content.leaching.LeachingRecipe;
import io.github.nishiki001.rttc.content.leather.TanningRecipe;
import io.github.nishiki001.rttc.content.orchard.Fruit;
import io.github.nishiki001.rttc.content.orchard.Timber;
import io.github.nishiki001.rttc.content.pipe.PipeMaterial;
import io.github.nishiki001.rttc.content.rail.TankCart;
import io.github.nishiki001.rttc.content.saucer.TradingRecipe;
import io.github.nishiki001.rttc.content.steam.HammeringRecipe;
import io.github.nishiki001.rttc.content.steam.StampingRecipe;
import io.github.nishiki001.rttc.content.steel.CokingRecipe;
import io.github.nishiki001.rttc.content.storage.ChestMetal;
import io.github.nishiki001.rttc.content.storage.CrateMaterial;
import io.github.nishiki001.rttc.content.storage.UpgradeRecipe;
import io.github.nishiki001.rttc.kinetic.KineticMaterial;
import io.github.nishiki001.rttc.kinetic.ProcessingRecipe;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModItems;
import io.github.nishiki001.rttc.registry.ModTags;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.Criterion;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.data.recipes.SingleItemRecipeBuilder;
import net.minecraft.data.recipes.SpecialRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import org.jetbrains.annotations.Nullable;

/** RTTC recipes. Disabled vanilla recipes are hand-written neoforge:false overrides in src/main/resources. */
public class ModRecipeProvider extends RecipeProvider {
    public ModRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void buildRecipes(RecipeOutput output) {
        tools(output, Ingredient.of(Items.FLINT), has(Items.FLINT), ModItems.FLINT_PICKAXE, ModItems.FLINT_AXE, ModItems.FLINT_SHOVEL, ModItems.FLINT_HOE, ModItems.FLINT_SWORD);
        tools(output, Ingredient.of(ModTags.STEEL_INGOTS), has(ModTags.STEEL_INGOTS), ModItems.STEEL_PICKAXE, ModItems.STEEL_AXE, ModItems.STEEL_SHOVEL, ModItems.STEEL_HOE,
                ModItems.STEEL_SWORD);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.TOOLS, ModItems.FIRE_STARTER.get())
                .requires(Items.STICK, 2)
                .unlockedBy("has_stick", has(Items.STICK))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.ADOBE.get(), 2)
                .requires(Items.CLAY_BALL, 2).requires(Ingredient.of(ItemTags.SAND), 2)
                .unlockedBy("has_clay_ball", has(Items.CLAY_BALL))
                .save(output);
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(ModItems.ADOBE.get()), RecipeCategory.MISC,
                        ModItems.ADOBE_BRICK.get(), 0.1F, 200)
                .unlockedBy("has_adobe", has(ModItems.ADOBE.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModItems.ADOBE_BRICKS.get())
                .pattern("BB").pattern("BB")
                .define('B', ModItems.ADOBE_BRICK.get())
                .unlockedBy("has_adobe_brick", has(ModItems.ADOBE_BRICK.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.BLOOMERY.get())
                .pattern("AAA").pattern("AFA").pattern("AAA")
                .define('A', ModItems.ADOBE_BRICKS.get()).define('F', Items.FURNACE)
                .unlockedBy("has_adobe_bricks", has(ModItems.ADOBE_BRICKS.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.AIR_HATCH.get())
                .pattern(" B ").pattern("BAB").pattern(" B ")
                .define('A', ModItems.ADOBE_BRICKS.get()).define('B', Items.IRON_BARS)
                .unlockedBy("has_adobe_bricks", has(ModItems.ADOBE_BRICKS.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CRUCIBLE_LINING.get()) // one plate for each side but the top
                .pattern("P P").pattern("PPP")
                .define('P', ModTags.IRON_PLATES)
                .unlockedBy("has_iron_plate", has(ModTags.IRON_PLATES))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CRUCIBLE.get())
                .pattern("AAA").pattern("APA").pattern("AAA")
                .define('A', ModItems.ADOBE_BRICKS.get()).define('P', ModTags.IRON_PLATES)
                .unlockedBy("has_iron_plate", has(ModTags.IRON_PLATES))
                .save(output);
        output.accept(RTTC.id("alloying/bronze_ingot"), new AlloyingRecipe(SizedIngredient.of(Tags.Items.INGOTS_COPPER, 3),
                SizedIngredient.of(ModTags.TIN_INGOTS, 1), new ItemStack(ModItems.BRONZE_INGOT.get(), 2)), null);
        coking(output);
        copying(output);
        for (KineticMaterial material : KineticMaterial.values()) {
            var shaft = ModBlocks.SHAFTS.get(material).get();
            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, shaft, 4)
                    .pattern("M").pattern("M").pattern("M")
                    .define('M', material.ingredient)
                    .unlockedBy("has_material", has(material.ingredient))
                    .save(output);
            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.GEARBOXES.get(material).get())
                    .pattern("MSM").pattern("S S").pattern("MSM")
                    .define('M', material.ingredient).define('S', shaft)
                    .unlockedBy("has_shaft", has(shaft))
                    .save(output);
            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.CLUTCHES.get(material).get())
                    .pattern(" R ").pattern("SMS")
                    .define('M', material.ingredient).define('S', shaft).define('R', Tags.Items.DUSTS_REDSTONE)
                    .unlockedBy("has_shaft", has(shaft))
                    .save(output);
        }
        var woodenShaft = ModBlocks.SHAFTS.get(KineticMaterial.WOOD).get();
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.WATER_WHEEL.get())
                .pattern("PPP").pattern("PSP").pattern("PPP")
                .define('P', ItemTags.PLANKS).define('S', woodenShaft)
                .unlockedBy("has_shaft", has(woodenShaft))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.TREADWHEEL.get())
                .pattern("PLP").pattern("LSL").pattern("PLP")
                .define('L', ItemTags.LOGS).define('P', ItemTags.PLANKS).define('S', woodenShaft)
                .unlockedBy("has_shaft", has(woodenShaft))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.HORSE_MILL.get())
                .pattern("LSL").pattern(" S ").pattern("PPP")
                .define('L', ItemTags.LOGS).define('P', ItemTags.PLANKS).define('S', woodenShaft)
                .unlockedBy("has_shaft", has(woodenShaft))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.SAW.get())
                .pattern(" I ").pattern("III").pattern("PSP")
                .define('I', Tags.Items.INGOTS_IRON).define('P', ItemTags.PLANKS).define('S', woodenShaft)
                .unlockedBy("has_shaft", has(woodenShaft))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.WORKBENCH)
                .pattern("PTP").pattern("RGR").pattern("PCP")
                .define('P', ModTags.IRON_PLATES).define('T', Items.CRAFTING_TABLE).define('R', Tags.Items.DUSTS_REDSTONE)
                .define('G', ModBlocks.GEARBOXES.get(KineticMaterial.IRON)).define('C', Tags.Items.CHESTS_WOODEN)
                .unlockedBy("has_plate", has(ModTags.IRON_PLATES)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.WINDMILL.get())
                .pattern("WPW").pattern("PSP").pattern("WPW")
                .define('W', ItemTags.WOOL).define('P', ModItems.SIDING.get()).define('S', woodenShaft)
                .unlockedBy("has_siding", has(ModItems.SIDING.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.BELLOWS.get())
                .pattern("PPP").pattern("LLL").pattern("PSP")
                .define('P', ItemTags.PLANKS).define('L', Tags.Items.LEATHERS).define('S', woodenShaft)
                .unlockedBy("has_shaft", has(woodenShaft))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.MILLSTONE.get())
                .pattern("TTT").pattern("TST").pattern("TTT")
                .define('T', Items.STONE).define('S', woodenShaft)
                .unlockedBy("has_shaft", has(woodenShaft))
                .save(output);
        for (ItemLike from : new ItemLike[] {ModItems.RAW_TIN, ModItems.TIN_ORE, ModItems.DEEPSLATE_TIN_ORE, ModItems.CRUSHED_TIN}) { // as much experience as copper
            smelting(output, from, ModItems.TIN_INGOT, 0.7F);
        }
        for (ItemLike from : new ItemLike[] {ModItems.RAW_URANIUM, ModBlocks.URANIUM_ORE, ModBlocks.DEEPSLATE_URANIUM_ORE, ModItems.CRUSHED_URANIUM}) {
            smelting(output, from, ModItems.URANIUM_INGOT, 1);
        }
        for (ItemLike from : new ItemLike[] {ModItems.RAW_NIOBIUM, ModItems.NIOBIUM_ORE, ModItems.CRUSHED_NIOBIUM}) {
            smelting(output, from, ModItems.NIOBIUM_INGOT, 1);
        }
        smelting(output, ModItems.CRUSHED_COPPER, Items.COPPER_INGOT, 0.7F); // iron is for the bloomery
        smelting(output, ModItems.CRUSHED_GOLD, Items.GOLD_INGOT, 1);
        leaching(output, Tags.Items.RAW_MATERIALS_IRON, ModItems.CRUSHED_IRON);
        leaching(output, Tags.Items.RAW_MATERIALS_COPPER, ModItems.CRUSHED_COPPER);
        leaching(output, Tags.Items.RAW_MATERIALS_GOLD, ModItems.CRUSHED_GOLD);
        leaching(output, ModTags.RAW_TIN, ModItems.CRUSHED_TIN);
        leaching(output, ModTags.RAW_URANIUM, ModItems.CRUSHED_URANIUM);
        leaching(output, ModTags.RAW_NIOBIUM, ModItems.CRUSHED_NIOBIUM);
        stamping(output, Tags.Items.RAW_MATERIALS_IRON, ModItems.CRUSHED_IRON);
        stamping(output, Tags.Items.RAW_MATERIALS_COPPER, ModItems.CRUSHED_COPPER);
        stamping(output, Tags.Items.RAW_MATERIALS_GOLD, ModItems.CRUSHED_GOLD);
        stamping(output, ModTags.RAW_TIN, ModItems.CRUSHED_TIN);
        stamping(output, ModTags.RAW_URANIUM, ModItems.CRUSHED_URANIUM);
        stamping(output, ModTags.RAW_NIOBIUM, ModItems.CRUSHED_NIOBIUM);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.STAMP_MILL)
                .pattern("III").pattern("PSP")
                .define('I', ModTags.IRON_PLATES).define('P', ModItems.TREATED_PLANKS).define('S', ModBlocks.SHAFTS.get(KineticMaterial.IRON))
                .unlockedBy("has_planks", has(ModItems.TREATED_PLANKS))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.HAMMER.get())
                .pattern("III").pattern("ISI").pattern(" S ")
                .define('I', Tags.Items.INGOTS_IRON).define('S', Items.STICK)
                .unlockedBy("has_iron", has(Tags.Items.INGOTS_IRON))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.AGITATED_VAT.get())
                .pattern("W W").pattern("WIW").pattern("WSW")
                .define('W', ModItems.SIDING.get()).define('I', ModTags.IRON_PLATES).define('S', woodenShaft)
                .unlockedBy("has_tanning_agent", has(ModItems.TANNING_AGENT.get()))
                .save(output);
        new SingleItemRecipeBuilder(RecipeCategory.MISC, TanningRecipe::new, Ingredient.of(Items.ROTTEN_FLESH), Items.LEATHER, 1)
                .unlockedBy("has_flesh", has(Items.ROTTEN_FLESH)).save(output, RTTC.id("tanning/leather"));
        var bronzeShaft = ModBlocks.SHAFTS.get(KineticMaterial.BRONZE).get();
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.BOILER.get())
                .pattern("PPP").pattern("PBP").pattern("PFP")
                .define('P', ModTags.BRONZE_PLATES).define('B', Items.BUCKET).define('F', Items.FURNACE)
                .unlockedBy("has_plate", has(ModTags.BRONZE_PLATES))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.STEAM_ENGINE.get())
                .pattern("PPP").pattern("PTP").pattern("ISI")
                .define('P', ModTags.BRONZE_PLATES).define('T', Items.PISTON).define('I', ModTags.IRON_PLATES).define('S', bronzeShaft)
                .unlockedBy("has_plate", has(ModTags.BRONZE_PLATES))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.BEAM_ENGINE)
                .pattern("PPP").pattern("PEP").pattern("PSP")
                .define('P', ModTags.STEEL_PLATES).define('E', ModBlocks.STEAM_ENGINE).define('S', ModBlocks.SHAFTS.get(KineticMaterial.STEEL))
                .unlockedBy("has_plate", has(ModTags.STEEL_PLATES))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.TRIP_HAMMER.get())
                .pattern(" S ").pattern("PHP").pattern("III")
                .define('P', ModTags.BRONZE_PLATES).define('H', ModTags.HAMMERS).define('I', ModTags.IRON_PLATES).define('S', bronzeShaft)
                .unlockedBy("has_plate", has(ModTags.BRONZE_PLATES))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModItems.BRONZE_CASING, 4)
                .pattern("PP").pattern("PP")
                .define('P', ModTags.BRONZE_PLATES)
                .unlockedBy("has_plate", has(ModTags.BRONZE_PLATES))
                .save(output);
        encased(output, ModItems.ADOBE_BRICKS, ModTags.BRONZE_PLATES, ModItems.ENCASED_ADOBE_BRICKS);
        encased(output, ModItems.FIRE_BRICKS, ModTags.STEEL_PLATES, ModItems.ENCASED_FIRE_BRICKS);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.FLUID_HATCH)
                .requires(ModItems.BRONZE_CASING).requires(ModItems.FLUID_PIPE)
                .unlockedBy("has_casing", has(ModItems.BRONZE_CASING))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.LARGE_BOILER)
                .pattern(" C ").pattern("CBC").pattern(" C ")
                .define('C', ModItems.BRONZE_CASING).define('B', ModBlocks.BOILER)
                .unlockedBy("has_boiler", has(ModBlocks.BOILER))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.STEAM_HOOD)
                .pattern(" B ").pattern("B B").pattern("BCB").define('B', ModTags.BRONZE_PLATES).define('C', ModBlocks.BRONZE_CASING).unlockedBy("has_plate", has(ModTags.BRONZE_PLATES)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.DREDGE).pattern("TST").pattern("UCU").pattern("TPT").define('T', ModBlocks.TREATED_PLANKS).define('S', ModBlocks.SHAFTS.get(KineticMaterial.IRON))
                .define('U', Items.BUCKET).define('C', ModBlocks.BRONZE_CASING).define('P', ModTags.BRONZE_PLATES).unlockedBy("has_casing", has(ModBlocks.BRONZE_CASING)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.MINERAL_TRAP)
                .pattern("BIB").pattern("WCW").pattern("BIB").define('B', ModTags.BRONZE_PLATES).define('I', Items.IRON_BARS).define('W', ItemTags.WOOL).define('C', ModBlocks.BRONZE_CASING).unlockedBy("has_plate", has(ModTags.BRONZE_PLATES)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModBlocks.SMOKESTACK, 4)
                .pattern("B B").pattern("BPB").pattern("B B").define('B', Items.BRICK).define('P', ModTags.BRONZE_PLATES).unlockedBy("has_plate", has(ModTags.BRONZE_PLATES)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.STEEL_BOILER)
                .pattern(" C ").pattern("CBC").pattern(" C ")
                .define('C', ModItems.MACHINE_CASING).define('B', ModBlocks.BOILER)
                .unlockedBy("has_casing", has(ModItems.MACHINE_CASING))
                .save(output);
        steamHearth(output, ModItems.STEAM_BLOOMERY, ModItems.BLOOMERY);
        steamHearth(output, ModItems.STEAM_CRUCIBLE, ModItems.CRUCIBLE);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.PUMP.get())
                .pattern("PSP").pattern("PTP").pattern("PBP")
                .define('P', ModTags.BRONZE_PLATES).define('S', bronzeShaft).define('T', Items.PISTON).define('B', Items.BUCKET)
                .unlockedBy("has_plate", has(ModTags.BRONZE_PLATES))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.DRILL.get())
                .pattern("PSP").pattern("PGP").pattern("III")
                .define('P', ModTags.BRONZE_PLATES).define('S', bronzeShaft).define('G', ModBlocks.GEARBOXES.get(KineticMaterial.BRONZE).get())
                .define('I', Tags.Items.STORAGE_BLOCKS_IRON)
                .unlockedBy("has_plate", has(ModTags.BRONZE_PLATES))
                .save(output);
        pipes(output, ModBlocks.ITEM_PIPES.get(PipeMaterial.STONE), Tags.Items.COBBLESTONES);
        pipes(output, ModBlocks.ITEM_PIPES.get(PipeMaterial.BRONZE), ModTags.BRONZE_PLATES);
        pipes(output, ModBlocks.ITEM_PIPES.get(PipeMaterial.IRON), ModTags.IRON_PLATES);
        pipes(output, ModBlocks.ITEM_PIPES.get(PipeMaterial.GOLD), Tags.Items.INGOTS_GOLD);
        pipes(output, ModBlocks.ITEM_PIPES.get(PipeMaterial.DIAMOND), Tags.Items.GEMS_DIAMOND);
        pipes(output, ModBlocks.ITEM_PIPES.get(PipeMaterial.TIN), ModTags.TIN_INGOTS);
        pipes(output, ModBlocks.ITEM_PIPES.get(PipeMaterial.WOOD), ItemTags.PLANKS);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.FLUID_PIPE, 8).pattern(" W ").pattern("PGP")
                .define('W', ModItems.BEESWAX).define('P', ModTags.COPPER_PLATES).define('G', Tags.Items.GLASS_BLOCKS_COLORLESS)
                .unlockedBy("has_wax", has(ModItems.BEESWAX)).save(output);
        bees(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.FLUID_SPOUT).pattern("CFC").pattern("CBC").pattern("III").define('C', ModTags.COPPER_PLATES).define('F', ModItems.FLUID_PIPE)
                .define('B', Items.BUCKET).define('I', ModTags.IRON_PLATES).unlockedBy("has_pipe", has(ModItems.FLUID_PIPE)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.FLUID_VALVE).pattern(" L ").pattern("PFP").define('L', Items.LEVER).define('P', ModTags.COPPER_PLATES)
                .define('F', ModItems.FLUID_PIPE).unlockedBy("has_pipe", has(ModItems.FLUID_PIPE)).save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.FLUID_EXTRACTOR_PIPE).requires(ModItems.FLUID_PIPE).requires(ItemTags.PLANKS)
                .unlockedBy("has_pipe", has(ModItems.FLUID_PIPE)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.ACTUATOR)
                .pattern("PHP").pattern("PSP")
                .define('P', ModTags.IRON_PLATES).define('H', Items.HOPPER).define('S', ModBlocks.SHAFTS.get(KineticMaterial.WOOD))
                .unlockedBy("has_plate", has(ModTags.IRON_PLATES))
                .save(output);
        hammering(output, ModItems.IRON_PLATE, Tags.Items.INGOTS_IRON);
        hammering(output, ModItems.COPPER_PLATE, Tags.Items.INGOTS_COPPER);
        hammering(output, ModItems.BRONZE_PLATE, ModTags.BRONZE_INGOTS);
        plate(output, ModItems.IRON_PLATE, Tags.Items.INGOTS_IRON);
        plate(output, ModItems.COPPER_PLATE, Tags.Items.INGOTS_COPPER);
        plate(output, ModItems.BRONZE_PLATE, ModTags.BRONZE_INGOTS);
        hammering(output, ModItems.STEEL_PLATE, ModTags.STEEL_INGOTS);
        plate(output, ModItems.STEEL_PLATE, ModTags.STEEL_INGOTS);
        hammering(output, ModItems.TITANIUM_PLATE, ModTags.TITANIUM_INGOTS);
        plate(output, ModItems.TITANIUM_PLATE, ModTags.TITANIUM_INGOTS);
        hammering(output, ModItems.NIOBIUM_PLATE, ModTags.NIOBIUM_INGOTS);
        plate(output, ModItems.NIOBIUM_PLATE, ModTags.NIOBIUM_INGOTS);
        hammering(output, ModItems.ALUMINIUM_PLATE, ModTags.ALUMINIUM_INGOTS);
        plate(output, ModItems.ALUMINIUM_PLATE, ModTags.ALUMINIUM_INGOTS);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.CRATES.get(CrateMaterial.WOOD))
                .pattern("PPP").pattern("PCP").pattern("PPP").define('P', ItemTags.PLANKS).define('C', Tags.Items.CHESTS_WOODEN)
                .unlockedBy("has_chest", has(Tags.Items.CHESTS_WOODEN)).save(output);
        upgrade(output, ModBlocks.CRATES.get(CrateMaterial.COPPER), ModTags.COPPER_PLATES, ModBlocks.CRATES.get(CrateMaterial.WOOD));
        upgrade(output, ModBlocks.CRATES.get(CrateMaterial.IRON), ModTags.IRON_PLATES, ModBlocks.CRATES.get(CrateMaterial.COPPER));
        upgrade(output, ModBlocks.CRATES.get(CrateMaterial.BRONZE), ModTags.BRONZE_PLATES, ModBlocks.CRATES.get(CrateMaterial.IRON));
        upgrade(output, ModBlocks.CRATES.get(CrateMaterial.STEEL), ModTags.STEEL_PLATES, ModBlocks.CRATES.get(CrateMaterial.BRONZE));
        upgrade(output, ModBlocks.CRATES.get(CrateMaterial.DIAMOND), Tags.Items.GEMS_DIAMOND, ModBlocks.CRATES.get(CrateMaterial.STEEL));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.TANKS.get(TankMaterial.GLASS).get())
                .pattern("GGG").pattern("GPG").pattern("GGG")
                .define('G', Tags.Items.GLASS_BLOCKS_COLORLESS).define('P', ModTags.COPPER_PLATES)
                .unlockedBy("has_plate", has(ModTags.COPPER_PLATES))
                .save(output);
        upgrade(output, ModBlocks.TANKS.get(TankMaterial.COPPER), ModTags.COPPER_PLATES, ModBlocks.TANKS.get(TankMaterial.GLASS));
        upgrade(output, ModBlocks.TANKS.get(TankMaterial.IRON), ModTags.IRON_PLATES, ModBlocks.TANKS.get(TankMaterial.COPPER));
        upgrade(output, ModBlocks.TANKS.get(TankMaterial.BRONZE), ModTags.BRONZE_PLATES, ModBlocks.TANKS.get(TankMaterial.IRON));
        upgrade(output, ModBlocks.TANKS.get(TankMaterial.DIAMOND), Tags.Items.GEMS_DIAMOND, ModBlocks.TANKS.get(TankMaterial.BRONZE));
        metalChest(output, ChestMetal.COPPER, ModTags.COPPER_PLATES, Ingredient.of(Tags.Items.CHESTS_WOODEN));
        metalChest(output, ChestMetal.IRON, ModTags.IRON_PLATES, Ingredient.of(ModBlocks.METAL_CHESTS.get(ChestMetal.COPPER)));
        metalChest(output, ChestMetal.BRONZE, ModTags.BRONZE_PLATES, Ingredient.of(ModBlocks.METAL_CHESTS.get(ChestMetal.IRON)));
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, Items.HOPPER) // replaces vanilla's
                .pattern("P P").pattern("PCP").pattern(" P ")
                .define('P', ModTags.IRON_PLATES).define('C', Tags.Items.CHESTS_WOODEN)
                .unlockedBy("has_plate", has(ModTags.IRON_PLATES))
                .save(output, ResourceLocation.withDefaultNamespace("hopper"));
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(ModItems.FLOUR.get()), RecipeCategory.FOOD, Items.BREAD, 0.35F, 200)
                .unlockedBy("has_flour", has(ModItems.FLOUR.get())).save(output, RTTC.id("bread_from_smelting_flour"));
        SimpleCookingRecipeBuilder.smoking(Ingredient.of(ModItems.FLOUR.get()), RecipeCategory.FOOD, Items.BREAD, 0.35F, 100)
                .unlockedBy("has_flour", has(ModItems.FLOUR.get())).save(output, RTTC.id("bread_from_smoking_flour"));

        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, ModItems.RICE_BREAD.get()).pattern("RRR").define('R', ModItems.RICE.get())
                .unlockedBy("has_rice", has(ModItems.RICE.get())).save(output);
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(ModItems.RICE.get()), RecipeCategory.FOOD, ModItems.RICE_BALL.get(), 0.1F, 200)
                .unlockedBy("has_rice", has(ModItems.RICE.get())).save(output);
        SimpleCookingRecipeBuilder.smoking(Ingredient.of(ModItems.RICE.get()), RecipeCategory.FOOD, ModItems.RICE_BALL.get(), 0.1F, 100)
                .unlockedBy("has_rice", has(ModItems.RICE.get())).save(output, RTTC.id("rice_ball_from_smoking"));

        sawing(output, ItemTags.WOODEN_SLABS, ModItems.SIDING.get(), 2);
        sawing(output, ItemTags.OAK_LOGS, Items.OAK_PLANKS, 6);
        sawing(output, ItemTags.SPRUCE_LOGS, Items.SPRUCE_PLANKS, 6);
        sawing(output, ItemTags.BIRCH_LOGS, Items.BIRCH_PLANKS, 6);
        sawing(output, ItemTags.JUNGLE_LOGS, Items.JUNGLE_PLANKS, 6);
        sawing(output, ItemTags.ACACIA_LOGS, Items.ACACIA_PLANKS, 6);
        sawing(output, ItemTags.DARK_OAK_LOGS, Items.DARK_OAK_PLANKS, 6);
        sawing(output, ItemTags.MANGROVE_LOGS, Items.MANGROVE_PLANKS, 6);
        sawing(output, ItemTags.CHERRY_LOGS, Items.CHERRY_PLANKS, 6);
        sawing(output, ItemTags.CRIMSON_STEMS, Items.CRIMSON_PLANKS, 6);
        sawing(output, ItemTags.WARPED_STEMS, Items.WARPED_PLANKS, 6);
        sawing(output, ItemTags.BAMBOO_BLOCKS, Items.BAMBOO_PLANKS, 3);
        milling(output);
    }

    /** Vanilla's shapes. */
    private static void tools(RecipeOutput output, Ingredient material, Criterion<?> has, ItemLike pickaxe, ItemLike axe, ItemLike shovel, ItemLike hoe, ItemLike sword) {
        tool(output, RecipeCategory.TOOLS, pickaxe, material, has, "MMM", " S ", " S ");
        tool(output, RecipeCategory.TOOLS, axe, material, has, "MM", "MS", " S");
        tool(output, RecipeCategory.TOOLS, shovel, material, has, "M", "S", "S");
        tool(output, RecipeCategory.TOOLS, hoe, material, has, "MM", " S", " S");
        tool(output, RecipeCategory.COMBAT, sword, material, has, "M", "M", "S");
    }

    private static void tool(RecipeOutput output, RecipeCategory category, ItemLike tool, Ingredient material, Criterion<?> has, String... rows) {
        ShapedRecipeBuilder recipe = ShapedRecipeBuilder.shaped(category, tool).define('M', material).define('S', Items.STICK).unlockedBy("has_material", has);
        for (String row : rows) {
            recipe.pattern(row);
        }
        recipe.save(output);
    }

    private static void plate(RecipeOutput output, ItemLike plate, TagKey<Item> ingots) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, plate)
                .requires(ModTags.HAMMERS).requires(Ingredient.of(ingots), 2)
                .unlockedBy("has_hammer", has(ModTags.HAMMERS))
                .save(output);
    }

    /** 2 plates from {@link HammeringRecipe#INPUTS} ingots. */
    private static void hammering(RecipeOutput output, ItemLike plate, TagKey<Item> ingots) {
        new SingleItemRecipeBuilder(RecipeCategory.MISC, HammeringRecipe::new, Ingredient.of(ingots), plate, 2)
                .unlockedBy("has_ingot", has(ingots)).save(output, RTTC.id("hammering/" + getItemName(plate)));
    }

    /** In a furnace and a blast furnace, both vanilla's. */
    private static void smelting(RecipeOutput output, ItemLike from, ItemLike ingot, float experience) {
        String name = getItemName(ingot);
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(from), RecipeCategory.MISC, ingot, experience, 200).group(name)
                .unlockedBy("has_ore", has(from)).save(output, RTTC.id(name + "_from_smelting_" + getItemName(from)));
        SimpleCookingRecipeBuilder.blasting(Ingredient.of(from), RecipeCategory.MISC, ingot, experience, 100).group(name)
                .unlockedBy("has_ore", has(from)).save(output, RTTC.id(name + "_from_blasting_" + getItemName(from)));
    }

    private static void nova(RecipeOutput output, ItemLike result, ItemLike eclipse, ItemLike gear, String... pattern) {
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, result).pattern(pattern[0]).pattern(pattern[1]).pattern(pattern[2])
                .define('N', ModTags.NIOBIUM_PLATES).define('M', ModItems.MOON_CRYSTAL).define('E', eclipse).define('G', gear)
                .unlockedBy("has_niobium", has(ModTags.NIOBIUM_PLATES)).save(output);
    }

    /** 3 crushed ores from one raw one, but never the rare metals that a macerator finds. */
    private static void leaching(RecipeOutput output, TagKey<Item> raw, ItemLike crushed) {
        new SingleItemRecipeBuilder(RecipeCategory.MISC, LeachingRecipe::new, Ingredient.of(raw), crushed, 3)
                .unlockedBy("has_ore", has(raw)).save(output, RTTC.id("leaching/" + getItemName(crushed)));
    }

    /** 3 crushed ores from {@link StampingRecipe#INPUTS} raw ones. */
    private static void stamping(RecipeOutput output, TagKey<Item> raw, ItemLike crushed) {
        new SingleItemRecipeBuilder(RecipeCategory.MISC, StampingRecipe::new, Ingredient.of(raw), crushed, 3)
                .unlockedBy("has_ore", has(raw)).save(output, RTTC.id("stamping/" + getItemName(crushed)));
    }

    private static void steamHearth(RecipeOutput output, ItemLike result, ItemLike hearth) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, result)
                .pattern(" P ").pattern("PHP").pattern(" P ")
                .define('P', ModTags.BRONZE_PLATES).define('H', hearth)
                .unlockedBy("has_plate", has(ModTags.BRONZE_PLATES))
                .save(output);
    }

    private static void pipes(RecipeOutput output, ItemLike pipe, TagKey<Item> material) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, pipe, 8)
                .pattern("PGP")
                .define('P', material).define('G', Tags.Items.GLASS_BLOCKS_COLORLESS)
                .unlockedBy("has_material", has(material))
                .save(output);
    }

    /** Four plates around the next smaller tank or crate, which keeps what is in it. */
    private static void upgrade(RecipeOutput output, ItemLike bigger, TagKey<Item> plates, ItemLike smaller) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, bigger)
                .pattern(" P ").pattern("PTP").pattern(" P ")
                .define('P', plates).define('T', smaller)
                .unlockedBy("has_smaller", has(smaller))
                .save(upgradeOutput(output));
    }

    /** Wraps shaped recipes as {@link UpgradeRecipe} so components on the upgraded item are kept. */
    private static RecipeOutput upgradeOutput(RecipeOutput output) {
        return new RecipeOutput() {
            @Override
            public void accept(ResourceLocation id, Recipe<?> recipe, @Nullable AdvancementHolder advancement, ICondition... conditions) {
                output.accept(id, new UpgradeRecipe((ShapedRecipe) recipe), advancement, conditions);
            }

            @Override
            public Advancement.Builder advancement() {
                return output.advancement();
            }
        };
    }

    /** Four plates around the next smaller chest. */
    private static void metalChest(RecipeOutput output, ChestMetal metal, TagKey<Item> plates, Ingredient smaller) {
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModBlocks.METAL_CHESTS.get(metal).get())
                .pattern(" P ").pattern("PCP").pattern(" P ")
                .define('P', plates).define('C', smaller)
                .unlockedBy("has_plate", has(plates))
                .save(output);
    }

    private static void electric(RecipeOutput output) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.REDSTONE, ModItems.COPPER_CABLE, 3).requires(ModTags.COPPER_PLATES)
                .unlockedBy("has_plate", has(ModTags.COPPER_PLATES)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModItems.INSULATED_COPPER_CABLE, 6)
                .pattern("CCC").pattern("WBW").pattern("CCC")
                .define('C', ModItems.COPPER_CABLE).define('W', ItemTags.WOOL).define('B', ModFluids.CREOSOTE.bucket)
                .unlockedBy("has_cable", has(ModItems.COPPER_CABLE)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.COPPER_COIL)
                .pattern(" C ").pattern("CIC").pattern(" C ")
                .define('C', ModItems.COPPER_CABLE).define('I', Tags.Items.INGOTS_IRON)
                .unlockedBy("has_cable", has(ModItems.COPPER_CABLE)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CIRCUIT)
                .pattern("CRC").pattern("TPT").pattern("CRC")
                .define('C', ModItems.COPPER_CABLE).define('R', Tags.Items.DUSTS_REDSTONE).define('T', ModTags.TIN_INGOTS).define('P', ModItems.TREATED_PLANKS)
                .unlockedBy("has_cable", has(ModItems.COPPER_CABLE)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.MACHINE_CASING, 2)
                .pattern("SIS").pattern("I I").pattern("SIS")
                .define('S', ModTags.STEEL_PLATES).define('I', ModTags.IRON_PLATES)
                .unlockedBy("has_plate", has(ModTags.STEEL_PLATES)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.GOLD_WINDING)
                .pattern(" G ").pattern("GWG").pattern(" G ").define('G', Tags.Items.INGOTS_GOLD).define('W', ModBlocks.WINDING)
                .unlockedBy("has_winding", has(ModBlocks.WINDING)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.SUPERCONDUCTING_WINDING)
                .pattern(" N ").pattern("CWC").pattern(" X ").define('N', ModItems.NEODYMIUM_DUST).define('C', ModItems.COPPER_COIL).define('W', ModBlocks.GOLD_WINDING).define('X', ModItems.MOON_CRYSTAL)
                .unlockedBy("has_moon_crystal", has(ModItems.MOON_CRYSTAL)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.WINDING)
                .pattern("KK").pattern("KK").define('K', ModItems.COPPER_COIL)
                .unlockedBy("has_coil", has(ModItems.COPPER_COIL)).save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModBlocks.POWER_TERMINAL).requires(ModItems.MACHINE_CASING).requires(ModItems.COPPER_COIL).requires(Items.BRICK, 2)
                .unlockedBy("has_winding", has(ModBlocks.WINDING)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.ALTERNATOR)
                .pattern(" K ").pattern("CMC").pattern(" A ")
                .define('K', ModItems.COPPER_COIL).define('C', ModItems.CIRCUIT).define('M', ModItems.MACHINE_CASING).define('A', ModBlocks.SHAFTS.get(KineticMaterial.STEEL))
                .unlockedBy("has_winding", has(ModBlocks.WINDING)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.LINE_TRANSFORMER)
                .pattern(" I ").pattern("KTK").pattern("SSS").define('I', ModItems.POWER_POLE).define('K', ModItems.COPPER_COIL).define('T', ModBlocks.TRANSFORMER).define('S', ModTags.STEEL_PLATES)
                .unlockedBy("has_transformer", has(ModBlocks.TRANSFORMER)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.TRANSFORMER)
                .pattern("KIK").pattern("KMK").pattern("BIB")
                .define('K', ModItems.COPPER_COIL).define('I', ModTags.IRON_PLATES).define('M', ModItems.MACHINE_CASING).define('B', Items.BRICK)
                .unlockedBy("has_coil", has(ModItems.COPPER_COIL)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.ELECTRICITY_METER)
                .pattern(" G ").pattern("KMK").pattern(" C ").define('G', ModItems.GAUGE).define('K', ModItems.INSULATED_COPPER_CABLE).define('M', ModItems.MACHINE_CASING)
                .define('C', ModItems.COPPER_COIL).unlockedBy("has_casing", has(ModItems.MACHINE_CASING)).save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.REDSTONE, ModBlocks.SWITCH).requires(Items.LEVER).requires(ModItems.INSULATED_COPPER_CABLE).requires(ModTags.IRON_PLATES)
                .unlockedBy("has_cable", has(ModItems.INSULATED_COPPER_CABLE)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.BULLET, 16)
                .pattern("I").pattern("G").pattern("C").define('I', Tags.Items.INGOTS_IRON).define('G', Tags.Items.GUNPOWDERS).define('C', ModTags.COPPER_PLATES)
                .unlockedBy("has_gun", has(ModBlocks.SENTRY_GUN)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.SEARCHLIGHT).pattern("PGP").pattern("PLP").pattern(" K ").define('P', ModTags.STEEL_PLATES).define('G', Tags.Items.GLASS_BLOCKS_COLORLESS).define('L', Items.GLOWSTONE).define('K', ModBlocks.MACHINE_CASING)
                .unlockedBy("has_casing", has(ModBlocks.MACHINE_CASING)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.SENTRY_GUN)
                .pattern(" D ").pattern("CMC").pattern("SSS")
                .define('D', Items.DISPENSER).define('C', ModItems.CIRCUIT).define('M', ModItems.MACHINE_CASING).define('S', ModTags.STEEL_PLATES)
                .unlockedBy("has_circuit", has(ModItems.CIRCUIT)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.TESLA_COIL)
                .pattern(" K ").pattern("CMC").pattern("KRK")
                .define('K', ModItems.COPPER_COIL).define('C', ModItems.CIRCUIT).define('M', ModItems.MACHINE_CASING).define('R', Tags.Items.STORAGE_BLOCKS_REDSTONE)
                .unlockedBy("has_winding", has(ModBlocks.WINDING)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.EMPTY_FUEL_ROD, 4)
                .pattern("S").pattern("G").pattern("S").define('S', ModTags.STEEL_PLATES).define('G', Items.GLASS)
                .unlockedBy("has_uranium", has(ModTags.RAW_URANIUM)).save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.FUEL_ROD).requires(ModItems.EMPTY_FUEL_ROD).requires(ModTags.URANIUM_INGOTS)
                .unlockedBy("has_uranium", has(ModTags.RAW_URANIUM)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.COOLANT_CHANNEL)
                .pattern("CPC").pattern("CPC").define('C', ModTags.COPPER_PLATES).define('P', ModItems.FLUID_PIPE)
                .unlockedBy("has_uranium", has(ModTags.RAW_URANIUM)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.NEUTRON_REFLECTOR)
                .pattern("TST").pattern("SCS").pattern("TST").define('T', ModTags.TIN_INGOTS).define('S', ModTags.STEEL_PLATES).define('C', Items.COAL_BLOCK)
                .unlockedBy("has_uranium", has(ModTags.RAW_URANIUM)).save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.MANUAL).requires(Items.FLINT).requires(ItemTags.LEAVES).requires(ItemTags.LEAVES)
                .unlockedBy("has_leaves", has(ItemTags.LEAVES)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.DYNAMITE, 4)
                .pattern(" S ").pattern("PGP").pattern("PGP").define('S', Tags.Items.STRINGS).define('P', Items.PAPER).define('G', Tags.Items.GUNPOWDERS)
                .unlockedBy("has_gunpowder", has(Tags.Items.GUNPOWDERS)).save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.TOOLS, ModItems.STICKY_DYNAMITE).requires(ModItems.DYNAMITE).requires(Tags.Items.SLIMEBALLS)
                .unlockedBy("has_dynamite", has(ModItems.DYNAMITE)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.THERMITE, 2).pattern("IAI").pattern("AGA").pattern("IAI").define('A', ModTags.ALUMINIUM_INGOTS).define('I', Tags.Items.INGOTS_IRON).define('G', Tags.Items.GUNPOWDERS)
                .unlockedBy("has_aluminium", has(ModTags.ALUMINIUM_INGOTS)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.INDUSTRIAL_TNT, 8)
                .pattern("TTT").pattern("TCT").pattern("TTT").define('T', Items.TNT).define('C', ModFluids.CREOSOTE.bucket).unlockedBy("has_creosote", has(ModFluids.CREOSOTE.bucket)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.SEALED_CHARGE, 4).pattern("TST").pattern("SCS").pattern("TST").define('T', ModBlocks.INDUSTRIAL_TNT).define('S', ModItems.SALTPETRE)
                .define('C', ModFluids.TAR.bucket).unlockedBy("has_tar", has(ModFluids.TAR.bucket)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.NUKE)
                .pattern("UTU").pattern("CMC").pattern("UTU").define('U', ModTags.URANIUM_INGOTS).define('T', ModBlocks.INDUSTRIAL_TNT).define('C', ModItems.CIRCUIT).define('M', ModItems.MACHINE_CASING)
                .unlockedBy("has_uranium", has(ModTags.URANIUM_INGOTS)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.REINFORCED_STONE, 8)
                .pattern("OOO").pattern("OPO").pattern("OOO").define('O', Items.STONE).define('P', ModTags.STEEL_PLATES).unlockedBy("has_steel", has(ModTags.STEEL_PLATES)).save(output);
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(Tags.Items.GLASS_BLOCKS_COLORLESS), RecipeCategory.BUILDING_BLOCKS, ModBlocks.HARDENED_GLASS, 0.1F, 200)
                .unlockedBy("has_glass", has(Tags.Items.GLASS_BLOCKS_COLORLESS)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.REINFORCED_GLASS, 8)
                .pattern("OOO").pattern("OPO").pattern("OOO").define('O', Items.GLASS).define('P', ModTags.STEEL_PLATES).unlockedBy("has_steel", has(ModTags.STEEL_PLATES)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.WORLD_ANCHOR)
                .pattern("OGO").pattern("PDP").pattern("OGO").define('O', Items.OBSIDIAN).define('G', Tags.Items.INGOTS_GOLD).define('P', Tags.Items.ENDER_PEARLS).define('D', Tags.Items.GEMS_DIAMOND)
                .unlockedBy("has_pearl", has(Tags.Items.ENDER_PEARLS)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.REACTOR_CASING, 8)
                .pattern("SBS").pattern("BMB").pattern("SBS").define('S', ModTags.STEEL_PLATES).define('B', Items.BRICKS).define('M', ModItems.MACHINE_CASING)
                .unlockedBy("has_uranium", has(ModTags.RAW_URANIUM)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.REACTOR)
                .pattern("CDC").pattern("URU").pattern("CDC").define('C', ModItems.CIRCUIT).define('D', Tags.Items.GEMS_DIAMOND).define('U', ModTags.URANIUM_INGOTS).define('R', ModBlocks.REACTOR_CASING)
                .unlockedBy("has_uranium", has(ModTags.RAW_URANIUM)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.REFINERY)
                .pattern("SCS").pattern("GMG").pattern("SCS").define('S', ModTags.STEEL_PLATES).define('C', ModItems.CIRCUIT).define('G', ModBlocks.TANKS.get(TankMaterial.GLASS))
                .define('M', ModItems.MACHINE_CASING).unlockedBy("has_kerosene", has(ModFluids.KEROSENE.bucket)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.DISTILLATION_TOWER)
                .pattern("SCS").pattern("KMK").pattern("SPS").define('S', ModTags.STEEL_PLATES).define('C', ModItems.CIRCUIT).define('K', ModBlocks.TANKS.get(TankMaterial.COPPER))
                .define('M', ModItems.MACHINE_CASING).define('P', ModItems.COPPER_COIL).unlockedBy("has_oil", has(ModFluids.OIL.bucket)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.DIESEL_ENGINE)
                .pattern("PPP").pattern("CMC").pattern("SWS").define('P', Items.PISTON).define('C', ModItems.CIRCUIT).define('M', ModItems.MACHINE_CASING).define('S', ModTags.STEEL_PLATES)
                .define('W', ModBlocks.SHAFTS.get(KineticMaterial.STEEL)).unlockedBy("has_diesel", has(ModFluids.DIESEL.bucket)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModItems.ASPHALT, 8)
                .pattern("GGG").pattern("GTG").pattern("GGG").define('G', Items.GRAVEL).define('T', ModFluids.TAR.bucket).unlockedBy("has_tar", has(ModFluids.TAR.bucket)).save(output);
        slab(output, RecipeCategory.BUILDING_BLOCKS, ModItems.ASPHALT_SLAB, ModItems.ASPHALT);
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModItems.DISPLAY_BOARD, 2).pattern("SPS").pattern("LGL").pattern("SCS")
                .define('S', ModTags.STEEL_PLATES).define('P', Tags.Items.GLASS_PANES).define('L', Tags.Items.DUSTS_GLOWSTONE).define('G', ModItems.GAUGE).define('C', ModItems.CIRCUIT)
                .unlockedBy("has_circuit", has(ModItems.CIRCUIT)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.NOTICE_BOARD, 4).pattern("PPP").pattern("PDP").pattern("PPP").define('P', ItemTags.PLANKS).define('D', Tags.Items.DYES_BLACK)
                .unlockedBy("has_black_dye", has(Tags.Items.DYES_BLACK)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, ModItems.MAP_BOARD, 4).pattern("SPS").pattern("LML").pattern("SCS")
                .define('S', ModTags.STEEL_PLATES).define('P', Tags.Items.GLASS_PANES).define('L', Tags.Items.DUSTS_GLOWSTONE).define('M', Items.MAP).define('C', ModItems.CIRCUIT)
                .unlockedBy("has_circuit", has(ModItems.CIRCUIT)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.RAID_SIREN).pattern("CNC").pattern(" L ").pattern("III").define('C', ModTags.COPPER_PLATES).define('N', Items.NOTE_BLOCK).define('L', Items.LEVER).define('I', ModTags.IRON_PLATES)
                .unlockedBy("has_iron_plate", has(ModTags.IRON_PLATES)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModItems.ALARM).pattern(" R ").pattern("SNS").pattern("SCS")
                .define('S', ModTags.STEEL_PLATES).define('R', Tags.Items.DYES_RED).define('N', Items.NOTE_BLOCK).define('C', ModItems.CIRCUIT)
                .unlockedBy("has_circuit", has(ModItems.CIRCUIT)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModItems.GAUGE, 2)
                .pattern(" P ").pattern("PGP").pattern(" R ").define('P', ModTags.BRONZE_PLATES).define('G', Tags.Items.GLASS_BLOCKS).define('R', Tags.Items.DUSTS_REDSTONE)
                .unlockedBy("has_plate", has(ModTags.BRONZE_PLATES)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModItems.STEAM_CANNON)
                .pattern("P P").pattern("PTP").pattern("CCC").define('P', ModTags.BRONZE_PLATES).define('T', Items.PISTON).define('C', ModItems.BRONZE_CASING)
                .unlockedBy("has_casing", has(ModItems.BRONZE_CASING)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.LASER_SATELLITE).pattern("PCP").pattern("SLS").pattern("PFP").define('P', ModTags.TITANIUM_PLATES).define('C', ModItems.CIRCUIT)
                .define('S', ModBlocks.SOLAR_PANEL).define('L', ModItems.MINING_LASER).define('F', Items.FIREWORK_ROCKET).unlockedBy("has_laser", has(ModItems.MINING_LASER)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.TARGET_MARKER).pattern("  M").pattern(" C ").pattern("P  ").define('M', ModItems.MOON_CRYSTAL).define('C', ModItems.CIRCUIT)
                .define('P', ModTags.STEEL_PLATES).unlockedBy("has_moon_crystal", has(ModItems.MOON_CRYSTAL)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.SUNSHINE_ROCKET).pattern(" P ").pattern("GSG").pattern("GFG").define('P', ModTags.STEEL_PLATES).define('G', Tags.Items.GUNPOWDERS)
                .define('S', Tags.Items.DUSTS_GLOWSTONE).define('F', Items.FIREWORK_ROCKET).unlockedBy("has_rocket", has(Items.FIREWORK_ROCKET)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.STORM_ROCKET).pattern(" P ").pattern("GWG").pattern("GFG").define('P', ModTags.STEEL_PLATES).define('G', Tags.Items.GUNPOWDERS)
                .define('W', Items.WATER_BUCKET).define('F', Items.FIREWORK_ROCKET).unlockedBy("has_rocket", has(Items.FIREWORK_ROCKET)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModItems.POWER_POLE, 4).pattern(" P ").pattern("BBB").pattern("BCB").define('P', ModTags.IRON_PLATES).define('B', Items.BRICK).define('C', ModItems.COPPER_CABLE)
                .unlockedBy("has_cable", has(ModItems.COPPER_CABLE)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModItems.POWER_LINE, 2).pattern("CCC").pattern("CPC").pattern("CCC").define('P', ModTags.STEEL_PLATES).define('C', ModItems.COPPER_CABLE)
                .unlockedBy("has_cable", has(ModItems.COPPER_CABLE)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, ModItems.CABLE_CAR_STATION).pattern("WIW").pattern("PSP").pattern("PSP").define('W', Items.RED_WOOL).define('I', Tags.Items.STORAGE_BLOCKS_IRON)
                .define('P', ModTags.STEEL_PLATES).define('S', ModBlocks.SHAFTS.get(KineticMaterial.STEEL)).unlockedBy("has_shaft", has(ModBlocks.SHAFTS.get(KineticMaterial.STEEL))).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, ModItems.CABLE_PYLON, 2).pattern("PPP").pattern(" B ").pattern(" B ").define('P', ModTags.STEEL_PLATES).define('B', ModBlocks.STEEL_BEAM)
                .unlockedBy("has_beam", has(ModBlocks.STEEL_BEAM)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, ModItems.STEEL_ROPE, 2).pattern(" PP").pattern("PSP").pattern("PP ").define('P', ModTags.STEEL_PLATES).define('S', ModItems.ZIP_ROPE)
                .unlockedBy("has_rope", has(ModItems.ZIP_ROPE)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModItems.TELEGRAPH, 2).pattern(" I ").pattern("CRC").pattern("PPP").define('I', Tags.Items.INGOTS_IRON).define('C', ModItems.COPPER_CABLE)
                .define('R', Tags.Items.DUSTS_REDSTONE).define('P', ItemTags.PLANKS).unlockedBy("has_cable", has(ModItems.COPPER_CABLE)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModItems.TELEGRAPH_POLE, 4).pattern("GFG").pattern(" F ").define('G', Tags.Items.GLASS_PANES).define('F', ItemTags.WOODEN_FENCES)
                .unlockedBy("has_cable", has(ModItems.COPPER_CABLE)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModItems.TELEGRAPH_WIRE, 4).pattern(" C ").pattern("CSC").pattern(" C ").define('C', ModItems.COPPER_CABLE).define('S', Tags.Items.RODS_WOODEN)
                .unlockedBy("has_cable", has(ModItems.COPPER_CABLE)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, ModItems.ZIP_POST, 2).pattern("I").pattern("F").pattern("F").define('I', Tags.Items.INGOTS_IRON).define('F', ItemTags.WOODEN_FENCES)
                .unlockedBy("has_iron", has(Tags.Items.INGOTS_IRON)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, ModItems.ZIP_ROPE).pattern("SS").pattern("SS").pattern("SS").define('S', Tags.Items.STRINGS)
                .unlockedBy("has_string", has(Tags.Items.STRINGS)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, ModItems.STEAMBOAT)
                .pattern(" S ").pattern("WBW").pattern("PCP").define('S', ModBlocks.BOILER).define('W', ModBlocks.WATER_WHEEL).define('B', ModTags.COPPER_PLATES).define('P', ModItems.TREATED_PLANKS).define('C', ItemTags.CHEST_BOATS)
                .unlockedBy("has_boiler", has(ModBlocks.BOILER)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, ModItems.HOT_AIR_BALLOON)
                .pattern("WWW").pattern("SFS").pattern("TPT").define('W', ItemTags.WOOL).define('S', Tags.Items.STRINGS).define('F', Items.FURNACE).define('T', ItemTags.PLANKS).define('P', ModTags.IRON_PLATES)
                .unlockedBy("has_plate", has(ModTags.IRON_PLATES)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModItems.LASER_PROJECTOR).pattern("PGP").pattern("RLR").pattern("PPP").define('P', ModTags.IRON_PLATES).define('G', Tags.Items.GLASS_BLOCKS).define('R', Tags.Items.DUSTS_REDSTONE).define('L', Items.REDSTONE_LAMP)
                .unlockedBy("has_lamp", has(Items.REDSTONE_LAMP)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.DART_BOARD).pattern("SRS").pattern("GPG").pattern("SRS").define('S', Tags.Items.STRINGS).define('R', Tags.Items.DYES_RED).define('G', Tags.Items.DYES_GREEN)
                .define('P', ItemTags.PLANKS).unlockedBy("has_string", has(Tags.Items.STRINGS)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.DART, 3).pattern("N").pattern("S").pattern("F").define('N', Tags.Items.NUGGETS_IRON).define('S', Tags.Items.RODS_WOODEN).define('F', Tags.Items.FEATHERS)
                .unlockedBy("has_board", has(ModItems.DART_BOARD)).save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, ModItems.DOMINO, 16).requires(ItemTags.PLANKS).requires(Items.BONE_MEAL)
                .unlockedBy("has_bone_meal", has(Items.BONE_MEAL)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.BOWLING_PINS).pattern("PWP").pattern("PRP").pattern("PPP").define('P', ItemTags.PLANKS).define('W', Tags.Items.DYES_WHITE).define('R', Tags.Items.DYES_RED)
                .unlockedBy("has_ball", has(ModItems.BOWLING_BALL)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.BOWLING_BALL).pattern(" C ").pattern("CDC").pattern(" C ").define('C', ItemTags.COALS).define('D', Tags.Items.DYES_BLUE)
                .unlockedBy("has_coal", has(ItemTags.COALS)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.GOLF_CLUB).pattern("  L").pattern(" S ").pattern("II ").define('L', Tags.Items.LEATHERS).define('S', Tags.Items.RODS_WOODEN).define('I', Tags.Items.INGOTS_IRON)
                .unlockedBy("has_iron", has(Tags.Items.INGOTS_IRON)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.GOLF_BALL).pattern("SLS").pattern("LSL").pattern("SLS").define('L', Tags.Items.LEATHERS).define('S', Tags.Items.STRINGS)
                .unlockedBy("has_club", has(ModItems.GOLF_CLUB)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.GOLF_GREEN, 8).pattern("DDD").pattern("DGD").pattern("DDD").define('D', Items.DIRT).define('G', Tags.Items.DYES_GREEN)
                .unlockedBy("has_club", has(ModItems.GOLF_CLUB)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.GOLF_HOLE).pattern("W").pattern("S").pattern("G").define('W', ItemTags.WOOL).define('S', Tags.Items.RODS_WOODEN).define('G', ModItems.GOLF_GREEN)
                .unlockedBy("has_club", has(ModItems.GOLF_CLUB)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.CLAW_MACHINE).pattern("GHG").pattern("GRG").pattern("PCP").define('G', Tags.Items.GLASS_BLOCKS_COLORLESS).define('H', Items.CHAIN)
                .define('R', Items.REDSTONE_LAMP).define('P', ModTags.IRON_PLATES).define('C', Tags.Items.CHESTS_WOODEN).unlockedBy("has_plate", has(ModTags.IRON_PLATES)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.ARCADE_MACHINE).pattern("PLP").pattern("PGP").pattern("BCB").define('P', ModTags.IRON_PLATES).define('L', Items.REDSTONE_LAMP).define('G', Tags.Items.GLASS_BLOCKS)
                .define('B', Items.STONE_BUTTON).define('C', ModItems.CIRCUIT).unlockedBy("has_circuit", has(ModItems.CIRCUIT)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.FLARE, 4).pattern("PG").pattern("SG").define('P', Items.PAPER).define('G', Tags.Items.GUNPOWDERS).define('S', Tags.Items.RODS_WOODEN)
                .unlockedBy("has_gunpowder", has(Tags.Items.GUNPOWDERS)).save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.CONFETTI, 8).requires(Items.PAPER).requires(Tags.Items.GUNPOWDERS).requires(Tags.Items.DYES_RED).requires(Tags.Items.DYES_YELLOW).requires(Tags.Items.DYES_BLUE)
                .unlockedBy("has_paper", has(Items.PAPER)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.GARLAND_HOOK, 8).pattern("II").pattern("I ").define('I', Tags.Items.INGOTS_IRON)
                .unlockedBy("has_iron", has(Tags.Items.INGOTS_IRON)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.STRING_LIGHTS, 4).pattern("SSS").pattern("GRG").define('S', Tags.Items.STRINGS).define('G', Tags.Items.DUSTS_GLOWSTONE).define('R', Tags.Items.DUSTS_REDSTONE)
                .unlockedBy("has_glowstone", has(Tags.Items.DUSTS_GLOWSTONE)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.BUNTING, 4).pattern("SSS").pattern("WWW").define('S', Tags.Items.STRINGS).define('W', ItemTags.WOOL)
                .unlockedBy("has_string", has(Tags.Items.STRINGS)).save(output);
        for (DyeColor color : DyeColor.values()) {
            for (ItemLike garland : List.of(ModItems.STRING_LIGHTS, ModItems.BUNTING)) {
                ItemStack dyed = new ItemStack(garland);
                dyed.set(DataComponents.BASE_COLOR, color);
                ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, dyed).requires(garland).requires(color.getTag()).group("dyed_" + getItemName(garland))
                        .unlockedBy("has_garland", has(garland)).save(output, RTTC.id(color.getName() + "_" + getItemName(garland)));
            }
        }
        ModBlocks.NEON_TUBES.forEach((color, tube) -> {
            ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, tube, 8).pattern("PPP").pattern("GDG").pattern("PPP").define('P', Tags.Items.GLASS_PANES).define('G', Tags.Items.DUSTS_GLOWSTONE).define('D', color.getTag())
                    .group("neon_tube").unlockedBy("has_glowstone", has(Tags.Items.DUSTS_GLOWSTONE)).save(output);
            ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, tube, 8).pattern("TTT").pattern("TDT").pattern("TTT").define('T', ModTags.NEON_TUBES).define('D', color.getTag())
                    .group("neon_tube").unlockedBy("has_tube", has(ModTags.NEON_TUBES)).save(output, RTTC.id("dye_" + getItemName(tube)));
        });
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.BARBED_WIRE, 8).pattern("I I").pattern(" I ").pattern("I I").define('I', Tags.Items.INGOTS_IRON)
                .unlockedBy("has_iron", has(Tags.Items.INGOTS_IRON)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModItems.LAND_MINE, 2).pattern(" S ").pattern("PDP").define('S', Items.STONE_PRESSURE_PLATE).define('P', ModTags.IRON_PLATES).define('D', ModItems.DYNAMITE)
                .unlockedBy("has_dynamite", has(ModItems.DYNAMITE)).save(output);
        ModBlocks.REDSTONE_CABLES.forEach((color, cable) -> {
            Item wool = BuiltInRegistries.ITEM.get(ResourceLocation.withDefaultNamespace(color.getName() + "_wool"));
            ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, cable, 12).pattern(" W ").pattern("RRR").pattern(" W ").define('W', wool).define('R', Tags.Items.DUSTS_REDSTONE)
                    .group("redstone_cable").unlockedBy("has_redstone", has(Tags.Items.DUSTS_REDSTONE)).save(output);
            ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, cable, 8).pattern("CCC").pattern("CDC").pattern("CCC").define('C', ModTags.REDSTONE_CABLES).define('D', color.getTag())
                    .group("redstone_cable").unlockedBy("has_cable", has(ModTags.REDSTONE_CABLES)).save(output, RTTC.id("dye_" + getItemName(cable)));
        });
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModItems.LOGIC_PLATE, 2)
                .pattern("TRT").pattern("RPR").pattern("SSS").define('T', Items.REDSTONE_TORCH).define('R', Tags.Items.DUSTS_REDSTONE).define('P', ModTags.IRON_PLATES).define('S', Items.STONE)
                .unlockedBy("has_plate", has(ModTags.IRON_PLATES)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModItems.REMOTE).pattern("B").pattern("R").pattern("C").define('B', ItemTags.BUTTONS).define('R', ModItems.RADIO).define('C', ModItems.CIRCUIT)
                .unlockedBy("has_radio", has(ModItems.RADIO)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModItems.PAGER).pattern("I").pattern("R").pattern("C").define('I', ModTags.IRON_PLATES).define('R', ModItems.RADIO).define('C', ModItems.CIRCUIT)
                .unlockedBy("has_radio", has(ModItems.RADIO)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModItems.RADIO, 2)
                .pattern("TCT").pattern("RIR").pattern("TTT").define('T', ModItems.TREATED_PLANKS).define('C', ModItems.COPPER_COIL).define('R', Tags.Items.DUSTS_REDSTONE).define('I', ModTags.IRON_PLATES)
                .unlockedBy("has_coil", has(ModItems.COPPER_COIL)).save(output);
        factory(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, ModItems.DIESEL_LOCOMOTIVE)
                .pattern("PPK").pattern("SMS").define('P', Items.PISTON).define('K', ModBlocks.TANKS.get(TankMaterial.COPPER)).define('S', ModTags.STEEL_PLATES).define('M', Items.MINECART)
                .unlockedBy("has_diesel", has(ModFluids.DIESEL.bucket)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.COOLING_TOWER)
                .pattern("SFS").pattern("KMK").pattern("SCS").define('S', ModTags.STEEL_PLATES).define('F', ModBlocks.FAN).define('K', ModBlocks.TANKS.get(TankMaterial.COPPER)).define('M', ModItems.MACHINE_CASING)
                .define('C', ModItems.CIRCUIT).unlockedBy("has_turbine", has(ModBlocks.STEAM_TURBINE)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.STEAM_TURBINE)
                .pattern("SFS").pattern("CMC").pattern("SWS").define('S', ModTags.STEEL_PLATES).define('F', ModBlocks.FAN).define('C', ModItems.CIRCUIT).define('M', ModItems.MACHINE_CASING)
                .define('W', ModBlocks.WINDING).unlockedBy("has_winding", has(ModBlocks.WINDING)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.WIND_TURBINE)
                .pattern("SCS").pattern("RMR").pattern("SWS").define('S', ModTags.STEEL_PLATES).define('C', ModItems.CIRCUIT).define('R', ModBlocks.WINDMILL).define('M', ModItems.MACHINE_CASING)
                .define('W', ModBlocks.SHAFTS.get(KineticMaterial.STEEL)).unlockedBy("has_winding", has(ModBlocks.WINDING)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.LAVA_WHEEL)
                .pattern("SGS").pattern("FMF").pattern("SWS").define('S', ModTags.STEEL_PLATES).define('G', Items.MAGMA_BLOCK).define('F', ModBlocks.FIRE_BRICKS).define('M', ModItems.MACHINE_CASING)
                .define('W', ModBlocks.SHAFTS.get(KineticMaterial.STEEL)).unlockedBy("has_fire_bricks", has(ModBlocks.FIRE_BRICKS)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.VOID_WHEEL)
                .pattern("SHS").pattern("PMP").pattern("SWS").define('S', ModTags.STEEL_PLATES).define('H', Items.CHAIN).define('P', Items.POPPED_CHORUS_FRUIT).define('M', ModItems.MACHINE_CASING)
                .define('W', ModBlocks.SHAFTS.get(KineticMaterial.STEEL)).unlockedBy("has_chorus", has(Items.POPPED_CHORUS_FRUIT)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.WATER_TURBINE)
                .pattern("SCS").pattern("RMR").pattern("SWS").define('S', ModTags.STEEL_PLATES).define('C', ModItems.CIRCUIT).define('R', ModBlocks.WATER_WHEEL).define('M', ModItems.MACHINE_CASING)
                .define('W', ModBlocks.SHAFTS.get(KineticMaterial.STEEL)).unlockedBy("has_winding", has(ModBlocks.WINDING)).save(output);
        rotor(output, ModTags.BRONZE_PLATES, ModItems.BRONZE_ROTOR);
        rotor(output, ModTags.STEEL_PLATES, ModItems.STEEL_ROTOR);
        rotor(output, ModTags.TITANIUM_PLATES, ModItems.TITANIUM_ROTOR);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.TELEPORTER)
                .pattern("CEC").pattern("SMS").pattern("SWS").define('C', ModItems.CIRCUIT).define('E', Items.ENDER_EYE).define('S', ModTags.STEEL_PLATES)
                .define('M', ModItems.MACHINE_CASING).define('W', ModBlocks.WINDING).unlockedBy("has_winding", has(ModBlocks.WINDING)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.LINKING_TOOL)
                .pattern(" E").pattern("C ").define('E', Tags.Items.ENDER_PEARLS).define('C', ModItems.CIRCUIT)
                .unlockedBy("has_teleporter", has(ModBlocks.TELEPORTER)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.PROJECTOR)
                .pattern("GDG").pattern("WMW").pattern("SCS").define('G', Items.GLASS).define('D', Tags.Items.STORAGE_BLOCKS_DIAMOND).define('W', ModBlocks.WINDING)
                .define('M', ModItems.MACHINE_CASING).define('S', ModTags.STEEL_PLATES).define('C', ModItems.CIRCUIT)
                .unlockedBy("has_winding", has(ModBlocks.WINDING)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.MOTOR)
                .pattern("KKK").pattern("CMA").pattern("KKK")
                .define('K', ModItems.COPPER_COIL).define('C', ModItems.CIRCUIT).define('M', ModItems.MACHINE_CASING).define('A', ModBlocks.SHAFTS.get(KineticMaterial.IRON))
                .unlockedBy("has_circuit", has(ModItems.CIRCUIT)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.QUARRY)
                .pattern("SCS").pattern("WMW").pattern("SDS")
                .define('S', ModTags.STEEL_PLATES).define('C', ModItems.CIRCUIT).define('W', ModBlocks.WINDING).define('M', ModItems.MACHINE_CASING).define('D', ModItems.ELECTRIC_DRILL)
                .unlockedBy("has_drill", has(ModItems.ELECTRIC_DRILL)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.BUILDER)
                .pattern("SAS").pattern("KMK").pattern("SCS")
                .define('S', ModTags.STEEL_PLATES).define('A', Items.CRAFTING_TABLE).define('K', ModItems.COPPER_COIL).define('M', ModItems.MACHINE_CASING).define('C', ModItems.CIRCUIT)
                .unlockedBy("has_circuit", has(ModItems.CIRCUIT)).save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.BLUEPRINT).requires(Items.PAPER, 2).requires(Tags.Items.DYES_BLUE).requires(Tags.Items.DYES_WHITE)
                .unlockedBy("has_builder", has(ModBlocks.BUILDER)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.FILLER)
                .pattern("SPS").pattern("KMK").pattern("SCS")
                .define('S', ModTags.STEEL_PLATES).define('P', Items.PISTON).define('K', ModItems.COPPER_COIL).define('M', ModItems.MACHINE_CASING).define('C', ModItems.CIRCUIT)
                .unlockedBy("has_circuit", has(ModItems.CIRCUIT)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.INVERTER)
                .pattern("KCK").pattern("SMS").define('K', ModItems.COPPER_COIL).define('C', ModItems.CIRCUIT).define('S', ModTags.STEEL_PLATES).define('M', ModItems.MACHINE_CASING)
                .unlockedBy("has_solar_panel", has(ModBlocks.SOLAR_PANEL)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.SOLAR_PANEL)
                .pattern("GGG").pattern("LCL").pattern("TMT")
                .define('G', Tags.Items.GLASS_BLOCKS_COLORLESS).define('L', Tags.Items.GEMS_LAPIS).define('C', ModItems.CIRCUIT).define('T', ModTags.TIN_INGOTS).define('M', ModItems.MACHINE_CASING)
                .unlockedBy("has_circuit", has(ModItems.CIRCUIT)).save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModBlocks.LANDMARK).requires(Items.TORCH).requires(Tags.Items.GEMS_LAPIS)
                .unlockedBy("has_circuit", has(ModItems.CIRCUIT)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.DYNAMO)
                .pattern(" K ").pattern("SMS").pattern(" K ")
                .define('K', ModItems.COPPER_COIL).define('M', ModItems.MACHINE_CASING).define('S', ModBlocks.SHAFTS.get(KineticMaterial.IRON))
                .unlockedBy("has_coil", has(ModItems.COPPER_COIL)).save(output);
        magnet(output, ModItems.COBALT_DUST, ModItems.COBALT_MAGNET);
        magnet(output, ModItems.NEODYMIUM_DUST, ModItems.NEODYMIUM_MAGNET);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.COBALT_DYNAMO)
                .pattern(" M ").pattern("PDP").pattern(" M ").define('M', ModItems.COBALT_MAGNET).define('P', ModTags.STEEL_PLATES).define('D', ModBlocks.DYNAMO)
                .unlockedBy("has_magnet", has(ModItems.COBALT_MAGNET)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.NEODYMIUM_DYNAMO)
                .pattern(" M ").pattern("PDP").pattern(" M ").define('M', ModItems.NEODYMIUM_MAGNET).define('P', ModItems.CIRCUIT).define('D', ModBlocks.COBALT_DYNAMO)
                .unlockedBy("has_magnet", has(ModItems.NEODYMIUM_MAGNET)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ACCUMULATOR)
                .pattern("CTC").pattern("RMR").pattern("CTC")
                .define('C', Tags.Items.INGOTS_COPPER).define('T', ModTags.TIN_INGOTS).define('R', Tags.Items.STORAGE_BLOCKS_REDSTONE).define('M', ModItems.MACHINE_CASING)
                .unlockedBy("has_casing", has(ModItems.MACHINE_CASING)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModBlocks.LAMP, 2)
                .pattern("GGG").pattern("GCG").pattern("ITI")
                .define('G', Tags.Items.GLASS_BLOCKS_COLORLESS).define('C', ModItems.COPPER_COIL).define('I', ModTags.IRON_PLATES).define('T', ModTags.TIN_INGOTS)
                .unlockedBy("has_coil", has(ModItems.COPPER_COIL)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.MACERATOR)
                .pattern("FTF").pattern("KMK").pattern(" C ")
                .define('F', Items.FLINT).define('T', ModBlocks.MILLSTONE).define('K', ModItems.COPPER_COIL).define('M', ModItems.MACHINE_CASING).define('C', ModItems.CIRCUIT)
                .unlockedBy("has_circuit", has(ModItems.CIRCUIT)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.ELECTRIC_FURNACE)
                .pattern(" F ").pattern("KMK").pattern(" C ")
                .define('F', Items.FURNACE).define('K', ModItems.COPPER_COIL).define('M', ModItems.MACHINE_CASING).define('C', ModItems.CIRCUIT)
                .unlockedBy("has_circuit", has(ModItems.CIRCUIT)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.PLATE_PRESS)
                .pattern("SPS").pattern("KMK").pattern(" C ")
                .define('S', ModTags.STEEL_PLATES).define('P', Items.PISTON).define('K', ModItems.COPPER_COIL).define('M', ModItems.MACHINE_CASING).define('C', ModItems.CIRCUIT)
                .unlockedBy("has_circuit", has(ModItems.CIRCUIT)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.RECYCLER)
                .pattern("DPD").pattern("KMK").pattern("DCD")
                .define('D', Items.DIRT).define('P', Items.PISTON).define('K', ModItems.COPPER_COIL).define('M', ModItems.MACHINE_CASING).define('C', ModItems.CIRCUIT)
                .unlockedBy("has_circuit", has(ModItems.CIRCUIT)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.SCRAP_BOX).pattern("SSS").pattern("SSS").pattern("SSS").define('S', ModItems.SCRAP)
                .unlockedBy("has_scrap", has(ModItems.SCRAP)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.CHARGING_PAD)
                .pattern("KKK").pattern("SBS").pattern(" C ")
                .define('K', ModItems.COPPER_COIL).define('S', ModTags.STEEL_PLATES).define('B', ModItems.BATTERY).define('C', ModItems.CIRCUIT)
                .unlockedBy("has_battery", has(ModItems.BATTERY)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.MATTER_FABRICATOR)
                .pattern("RDR").pattern("WMW").pattern("RCR")
                .define('R', ModBlocks.REACTOR_CASING).define('D', Tags.Items.STORAGE_BLOCKS_DIAMOND).define('W', ModBlocks.WINDING).define('M', ModItems.MACHINE_CASING).define('C', ModItems.CIRCUIT)
                .unlockedBy("has_reactor_casing", has(ModBlocks.REACTOR_CASING)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.BATTERY)
                .pattern(" C ").pattern("TRT").pattern("TRT")
                .define('C', ModItems.INSULATED_COPPER_CABLE).define('T', ModTags.TIN_INGOTS).define('R', Tags.Items.DUSTS_REDSTONE)
                .unlockedBy("has_cable", has(ModItems.INSULATED_COPPER_CABLE)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.ELECTRIC_DRILL)
                .pattern("SDS").pattern("KCK").pattern(" B ")
                .define('S', ModTags.STEEL_PLATES).define('D', Tags.Items.GEMS_DIAMOND).define('K', ModItems.COPPER_COIL).define('C', ModItems.CIRCUIT).define('B', ModItems.BATTERY)
                .unlockedBy("has_circuit", has(ModItems.CIRCUIT)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.CHAINSAW)
                .pattern("SSK").pattern("SSC").pattern("  B")
                .define('S', ModTags.STEEL_PLATES).define('K', ModItems.COPPER_COIL).define('C', ModItems.CIRCUIT).define('B', ModItems.BATTERY)
                .unlockedBy("has_circuit", has(ModItems.CIRCUIT)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.EXCHANGER)
                .pattern(" DE").pattern("SBD").pattern("CS ").define('D', Tags.Items.GEMS_DIAMOND).define('E', Tags.Items.ENDER_PEARLS).define('S', ModTags.STEEL_PLATES)
                .define('B', ModItems.BATTERY).define('C', ModItems.CIRCUIT).unlockedBy("has_battery", has(ModItems.BATTERY)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.STASIS_CAPSULE)
                .pattern("PGP").pattern("GEG").pattern("SCS").define('P', Items.POPPED_CHORUS_FRUIT).define('G', Tags.Items.GLASS_BLOCKS).define('E', Tags.Items.ENDER_PEARLS)
                .define('S', ModTags.STEEL_PLATES).define('C', ModItems.CIRCUIT).unlockedBy("has_chorus", has(Items.POPPED_CHORUS_FRUIT)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.SAFETY_LAMP)
                .pattern(" B ").pattern("GLG").pattern(" B ").define('B', ModTags.BRONZE_PLATES).define('G', Items.GLASS_PANE).define('L', Items.LANTERN)
                .unlockedBy("has_bronze", has(ModTags.BRONZE_PLATES)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.SUPPLY_LINK)
                .pattern(" E ").pattern("PCP").pattern("PBP").define('E', Items.ENDER_PEARL).define('P', ModItems.TITANIUM_PLATE).define('C', ModItems.CIRCUIT).define('B', ModItems.BATTERY)
                .unlockedBy("has_storage", has(ModItems.QUANTUM_STORAGE)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModItems.SORTING_CARD, 4)
                .pattern(" P ").pattern("PRP").pattern(" P ").define('P', Items.PAPER).define('R', Tags.Items.DUSTS_REDSTONE)
                .unlockedBy("has_pipe", has(ModItems.SORTING_CARD)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.STORAGE_TABLET)
                .pattern(" S ").pattern("PLP").pattern(" D ").define('S', Items.SHULKER_SHELL).define('P', ModItems.TITANIUM_PLATE).define('L', ModItems.SUPPLY_LINK).define('D', ModBlocks.STORE_DESK)
                .unlockedBy("has_link", has(ModItems.SUPPLY_LINK)).save(upgradeOutput(output));
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.MAGNET)
                .pattern("S S").pattern("K K").pattern("RBR").define('S', ModTags.STEEL_PLATES).define('K', ModItems.COPPER_COIL).define('R', Tags.Items.STORAGE_BLOCKS_REDSTONE).define('B', ModItems.BATTERY)
                .unlockedBy("has_battery", has(ModItems.BATTERY)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.ENDER_POUCH)
                .pattern("LWL").pattern("LEL").pattern("LCL").define('L', Tags.Items.LEATHERS).define('W', Tags.Items.STRINGS).define('E', Items.ENDER_CHEST).define('C', ModItems.CIRCUIT)
                .unlockedBy("has_ender_chest", has(Items.ENDER_CHEST)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.ORE_SCANNER)
                .pattern("KGK").pattern("SCS").pattern("SBS").define('K', ModItems.COPPER_COIL).define('G', Tags.Items.GLASS_BLOCKS).define('S', ModTags.STEEL_PLATES).define('C', ModItems.CIRCUIT)
                .define('B', ModItems.BATTERY).unlockedBy("has_battery", has(ModItems.BATTERY)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModItems.LIGHT_BRIDGE, 2).pattern("PPP").pattern("CSG").pattern("PPP").define('P', ModTags.TITANIUM_PLATES).define('C', ModItems.CIRCUIT)
                .define('S', ModItems.STAR_CRYSTAL).define('G', Tags.Items.GLASS_BLOCKS).unlockedBy("has_star_crystal", has(ModItems.STAR_CRYSTAL)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModItems.AIR_CURTAIN, 2).pattern("PCP").pattern("PSP").pattern("PGP").define('P', ModTags.TITANIUM_PLATES).define('C', ModItems.CIRCUIT)
                .define('S', ModItems.STAR_CRYSTAL).define('G', Tags.Items.GLASS_BLOCKS).unlockedBy("has_star_crystal", has(ModItems.STAR_CRYSTAL)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.TRACTOR_BEAM).pattern("S P").pattern("PSC").pattern(" BP").define('P', ModTags.TITANIUM_PLATES).define('C', ModItems.CIRCUIT)
                .define('S', ModItems.STAR_CRYSTAL).define('B', ModItems.BATTERY).unlockedBy("has_star_crystal", has(ModItems.STAR_CRYSTAL)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.MINING_LASER)
                .pattern("DGG").pattern("SCW").pattern(" BB")
                .define('D', Tags.Items.STORAGE_BLOCKS_DIAMOND).define('G', ModBlocks.REINFORCED_GLASS).define('S', ModTags.STEEL_PLATES).define('C', ModItems.CIRCUIT)
                .define('W', ModBlocks.WINDING).define('B', ModItems.BATTERY).unlockedBy("has_winding", has(ModBlocks.WINDING)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.GOGGLES)
                .pattern("LBL").pattern("GCG")
                .define('L', Tags.Items.LEATHERS).define('B', ModItems.BATTERY).define('G', Items.GREEN_STAINED_GLASS).define('C', ModItems.CIRCUIT)
                .unlockedBy("has_circuit", has(ModItems.CIRCUIT)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.ELECTRIC_LEGGINGS)
                .pattern("SBS").pattern("KCK").pattern("S S")
                .define('S', ModTags.STEEL_PLATES).define('B', ModItems.BATTERY).define('K', ModItems.COPPER_COIL).define('C', ModItems.CIRCUIT)
                .unlockedBy("has_circuit", has(ModItems.CIRCUIT)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.SPRING_BOOTS)
                .pattern("SBS").pattern("PCP").pattern("O O")
                .define('S', ModTags.STEEL_PLATES).define('B', ModItems.BATTERY).define('P', Items.PISTON).define('C', ModItems.CIRCUIT).define('O', Tags.Items.SLIMEBALLS)
                .unlockedBy("has_circuit", has(ModItems.CIRCUIT)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, ModItems.JETPACK)
                .pattern("SCS").pattern("BSB").pattern("F F")
                .define('S', ModTags.STEEL_PLATES).define('C', ModItems.CIRCUIT).define('B', ModItems.BATTERY).define('F', ModBlocks.FAN)
                .unlockedBy("has_circuit", has(ModItems.CIRCUIT)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.VOLT_HELMET)
                .pattern("SCS").pattern("SBS")
                .define('S', ModTags.STEEL_PLATES).define('C', ModItems.CIRCUIT).define('B', ModItems.BATTERY)
                .unlockedBy("has_circuit", has(ModItems.CIRCUIT)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.VOLT_CHESTPLATE)
                .pattern("SBS").pattern("SCS").pattern("SSS")
                .define('S', ModTags.STEEL_PLATES).define('C', ModItems.CIRCUIT).define('B', ModItems.BATTERY)
                .unlockedBy("has_circuit", has(ModItems.CIRCUIT)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.VOLT_LEGGINGS)
                .pattern("SCS").pattern("SBS").pattern("S S")
                .define('S', ModTags.STEEL_PLATES).define('C', ModItems.CIRCUIT).define('B', ModItems.BATTERY)
                .unlockedBy("has_circuit", has(ModItems.CIRCUIT)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.VOLT_BOOTS)
                .pattern("CBC").pattern("S S")
                .define('S', ModTags.STEEL_PLATES).define('C', ModItems.CIRCUIT).define('B', ModItems.BATTERY)
                .unlockedBy("has_circuit", has(ModItems.CIRCUIT)).save(output);
        RecipeOutput upgrading = upgradeOutput(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.ECLIPSE_HELMET)
                .pattern("TMT").pattern("TVT").pattern(" C ")
                .define('T', ModTags.TITANIUM_PLATES).define('M', ModItems.MOON_CRYSTAL).define('V', ModItems.VOLT_HELMET).define('C', ModItems.CIRCUIT)
                .unlockedBy("has_titanium", has(ModTags.TITANIUM_PLATES)).save(upgrading);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.ECLIPSE_CHESTPLATE)
                .pattern("TMT").pattern("TVT").pattern("TOT")
                .define('T', ModTags.TITANIUM_PLATES).define('M', ModItems.MOON_CRYSTAL).define('V', ModItems.VOLT_CHESTPLATE).define('O', ModBlocks.TANKS.get(TankMaterial.GLASS))
                .unlockedBy("has_titanium", has(ModTags.TITANIUM_PLATES)).save(upgrading);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.ECLIPSE_LEGGINGS)
                .pattern("TCT").pattern("TVT").pattern("T T")
                .define('T', ModTags.TITANIUM_PLATES).define('C', ModItems.CIRCUIT).define('V', ModItems.VOLT_LEGGINGS)
                .unlockedBy("has_titanium", has(ModTags.TITANIUM_PLATES)).save(upgrading);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.ECLIPSE_BOOTS)
                .pattern("T T").pattern("TVT").pattern(" C ")
                .define('T', ModTags.TITANIUM_PLATES).define('V', ModItems.VOLT_BOOTS).define('C', ModItems.CIRCUIT)
                .unlockedBy("has_titanium", has(ModTags.TITANIUM_PLATES)).save(upgrading);
        nova(upgrading, ModItems.NOVA_HELMET, ModItems.ECLIPSE_HELMET, ModItems.GOGGLES, "NMN", "NEN", " G ");
        nova(upgrading, ModItems.NOVA_CHESTPLATE, ModItems.ECLIPSE_CHESTPLATE, ModBlocks.LITHIUM_CELL, "NMN", "NEN", "NGN");
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.ZERO_G_CHESTPLATE).pattern("NMN").pattern("LEL").pattern("NJN")
                .define('N', ModTags.NIOBIUM_PLATES).define('M', ModItems.MOON_FIELD).define('L', ModBlocks.LITHIUM_CELL).define('E', ModItems.NOVA_CHESTPLATE).define('J', ModItems.JETPACK)
                .unlockedBy("has_nova", has(ModItems.NOVA_CHESTPLATE)).save(upgrading);
        nova(upgrading, ModItems.NOVA_LEGGINGS, ModItems.ECLIPSE_LEGGINGS, ModItems.ELECTRIC_LEGGINGS, "NMN", "NEN", "NGN");
        nova(upgrading, ModItems.NOVA_BOOTS, ModItems.ECLIPSE_BOOTS, ModItems.SPRING_BOOTS, "NMN", "NEN", " G ");
        macerating(output, Tags.Items.RAW_MATERIALS_IRON, ModItems.CRUSHED_IRON, new ProcessingRecipe.Extra(ModItems.COBALT_DUST.toStack(), COBALT_CHANCE));
        macerating(output, Tags.Items.RAW_MATERIALS_COPPER, ModItems.CRUSHED_COPPER, new ProcessingRecipe.Extra(ModItems.COBALT_DUST.toStack(), COBALT_CHANCE));
        macerating(output, Tags.Items.RAW_MATERIALS_GOLD, ModItems.CRUSHED_GOLD);
        macerating(output, ModTags.RAW_TIN, ModItems.CRUSHED_TIN);
        macerating(output, ModTags.RAW_NIOBIUM, ModItems.CRUSHED_NIOBIUM);
        macerating(output, ModTags.RAW_URANIUM, ModItems.CRUSHED_URANIUM, new ProcessingRecipe.Extra(ModItems.NEODYMIUM_DUST.toStack(), NEODYMIUM_CHANCE));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.ELECTROLYZER).pattern("GKG").pattern("SMS").pattern(" C ").define('G', Tags.Items.INGOTS_GOLD).define('K', ModItems.COPPER_COIL).define('S', ModTags.STEEL_PLATES).define('M', ModItems.MACHINE_CASING).define('C', ModItems.CIRCUIT)
                .unlockedBy("has_circuit", has(ModItems.CIRCUIT)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.ARC_FURNACE).pattern("SCS").pattern("EME").pattern("SCS").define('S', ModTags.STEEL_PLATES).define('C', ModItems.CIRCUIT)
                .define('E', ModBlocks.ELECTRIC_FURNACE).define('M', ModItems.MACHINE_CASING).unlockedBy("has_electric_furnace", has(ModBlocks.ELECTRIC_FURNACE)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.ASTEROID_CATCHER).pattern("PTP").pattern("CMC").pattern("PSP").define('P', ModItems.TITANIUM_PLATE).define('T', ModItems.TRACTOR_BEAM)
                .define('C', ModItems.CIRCUIT).define('M', ModBlocks.MACHINE_CASING).define('S', ModItems.STAR_CRYSTAL).unlockedBy("has_star_crystal", has(ModItems.STAR_CRYSTAL)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.SALT_CRUST).pattern("SS").pattern("SS").define('S', ModItems.SALT).unlockedBy("has_salt", has(ModItems.SALT)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.CRYSTAL_VAT).pattern("SCS").pattern("AMA").pattern("SCS").define('S', ModTags.STEEL_PLATES).define('C', ModItems.CIRCUIT)
                .define('A', ModItems.MOON_CRYSTAL).define('M', ModItems.MACHINE_CASING).unlockedBy("has_moon_crystal", has(ModItems.MOON_CRYSTAL)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.LEACHING_PLANT).pattern("SCS").pattern("AMA").pattern("SCS").define('S', ModTags.STEEL_PLATES).define('C', ModItems.CIRCUIT)
                .define('A', ModBlocks.MACERATOR).define('M', ModItems.MACHINE_CASING).unlockedBy("has_macerator", has(ModBlocks.MACERATOR)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.ELECTROLYSIS_HALL).pattern("TCT").pattern("EME").pattern("TCT").define('T', ModTags.TITANIUM_PLATES).define('C', ModItems.CIRCUIT)
                .define('E', ModBlocks.ELECTROLYZER).define('M', ModItems.MACHINE_CASING).unlockedBy("has_electrolyzer", has(ModBlocks.ELECTROLYZER)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.AIR_COMPRESSOR).pattern("SPS").pattern("WMW").pattern(" C ").define('S', ModTags.STEEL_PLATES).define('P', Items.PISTON).define('W', ModBlocks.WINDING).define('M', ModItems.MACHINE_CASING).define('C', ModItems.CIRCUIT)
                .unlockedBy("has_circuit", has(ModItems.CIRCUIT)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.CRYOSTAT).pattern("SGS").pattern("XTX").pattern("SGS").define('X', ModItems.SUPERCONDUCTING_CABLE).define('S', ModTags.TITANIUM_PLATES).define('G', ModBlocks.HARDENED_GLASS).define('T', ModBlocks.FLUID_HATCH)
                .unlockedBy("has_glass", has(ModBlocks.HARDENED_GLASS)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.SUPERCONDUCTING_CABLE, 16).pattern("GGG").pattern("NXN").pattern("GGG").define('G', ModBlocks.HARDENED_GLASS).define('N', ModItems.NEODYMIUM_DUST).define('X', ModItems.MOON_CRYSTAL)
                .unlockedBy("has_moon_crystal", has(ModItems.MOON_CRYSTAL)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.SODIUM_CELL, 2).pattern("SKS").pattern("NNN").pattern("SCS").define('S', ModTags.STEEL_PLATES).define('K', ModItems.COPPER_COIL).define('N', ModItems.SODIUM).define('C', ModItems.CIRCUIT)
                .unlockedBy("has_sodium", has(ModItems.SODIUM)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.LITHIUM_CELL).pattern(" L ").pattern("LBL").pattern(" L ").define('L', ModItems.LITHIUM).define('B', ModBlocks.SODIUM_CELL)
                .unlockedBy("has_lithium", has(ModItems.LITHIUM)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.NIOBIUM_CELL).pattern(" N ").pattern("TLT").pattern(" N ").define('N', ModTags.NIOBIUM_PLATES).define('T', ModTags.TITANIUM_PLATES).define('L', ModBlocks.LITHIUM_CELL)
                .unlockedBy("has_niobium", has(ModTags.NIOBIUM_PLATES)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.BATTERY_BANK).pattern("SCS").pattern("AMA").pattern("SCS").define('S', ModTags.STEEL_PLATES).define('C', ModItems.CIRCUIT).define('A', ModItems.ACCUMULATOR).define('M', ModItems.MACHINE_CASING)
                .unlockedBy("has_sodium", has(ModItems.SODIUM)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.BANK_TERMINAL).pattern("KWK").pattern("WMW").pattern("KCK").define('K', ModItems.COPPER_COIL).define('W', ModBlocks.WINDING).define('M', ModItems.MACHINE_CASING).define('C', ModItems.CIRCUIT)
                .unlockedBy("has_sodium", has(ModItems.SODIUM)).save(output);
        electrolyzing(output, ModItems.LITHIUM, 1, Items.CLAY, 0);
        electrolyzing(output, ModItems.ALUMINIUM_INGOT, 1, ModBlocks.BAUXITE, 0);
        electrolyzing(output, ModItems.TITANIUM_PILE, 2, ModItems.ILMENITE, 0);
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModItems.ALUMINIUM_LINE, 2).pattern(" A ").pattern("ASA").pattern(" A ").define('A', ModTags.ALUMINIUM_PLATES).define('S', ModTags.STEEL_PLATES)
                .unlockedBy("has_aluminium", has(ModTags.ALUMINIUM_PLATES)).save(output);
        electrolyzing(output, ModItems.LITHIUM, 1, ModItems.MARS_POTATO, 0);
        electrolyzing(output, ModItems.MOON_ROCK, 1, ModBlocks.MOON_DUST, 250);
        output.accept(RTTC.id("electrolyzing/oxygen"), new ElectrolyzingRecipe(new FluidStack(Fluids.WATER, FluidType.BUCKET_VOLUME), ItemStack.EMPTY, List.of(), FluidType.BUCKET_VOLUME), null);
        output.accept(RTTC.id("electrolyzing/sodium"), new ElectrolyzingRecipe(new FluidStack(ModFluids.BRINE.source, FluidType.BUCKET_VOLUME), ModItems.SODIUM.toStack(2), List.of(), 0), null);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModItems.MIRROR, 4).pattern("GG").pattern("PP").define('G', Tags.Items.GLASS_BLOCKS).define('P', ModTags.IRON_PLATES)
                .unlockedBy("has_plate", has(ModTags.IRON_PLATES)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.WELL_PIPE, 16).pattern("PCP").pattern("PCP").pattern("PCP").define('P', ModTags.STEEL_PLATES).define('C', ModItems.COPPER_PLATE)
                .unlockedBy("has_steel", has(ModTags.STEEL_PLATES)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.HEAT_EXCHANGER).pattern("CPC").pattern("CBC").pattern("CCC").define('C', ModItems.COPPER_PLATE).define('P', ModItems.WELL_PIPE).define('B', ModItems.BRONZE_CASING)
                .unlockedBy("has_pipe", has(ModItems.WELL_PIPE)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.GEOTHERMAL_WELL).pattern("SCS").pattern("UMU").pattern("SPS").define('S', ModTags.STEEL_PLATES).define('C', ModItems.CIRCUIT).define('U', ModBlocks.PUMP)
                .define('M', ModItems.MACHINE_CASING).define('P', ModItems.WELL_PIPE).unlockedBy("has_pipe", has(ModItems.WELL_PIPE)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.SOLAR_TOWER).pattern("SRS").pattern("PMP").pattern("SCS").define('S', ModTags.STEEL_PLATES).define('R', ModItems.MIRROR).define('P', ModItems.COPPER_PLATE)
                .define('M', ModItems.MACHINE_CASING).define('C', ModItems.CIRCUIT).unlockedBy("has_mirror", has(ModItems.MIRROR)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.HELIOSTAT, 4).pattern("RRR").pattern("AAA").pattern("SCS").define('R', ModItems.MIRROR).define('A', ModTags.ALUMINIUM_PLATES).define('S', ModTags.STEEL_PLATES)
                .define('C', ModItems.CIRCUIT).unlockedBy("has_aluminium", has(ModTags.ALUMINIUM_INGOTS)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.EVAPORATOR).pattern("RRR").pattern("PMP").pattern("AAA").define('R', ModItems.MIRROR).define('P', ModItems.COPPER_PLATE).define('M', ModItems.MACHINE_CASING)
                .define('A', ModItems.ADOBE_BRICKS).unlockedBy("has_mirror", has(ModItems.MIRROR)).save(output);
        output.accept(RTTC.id("electrolyzing/titanium_pile"), new ElectrolyzingRecipe(new FluidStack(ModFluids.LUNAR_SOLUTION.source, FluidType.BUCKET_VOLUME),
                ModItems.TITANIUM_PILE.toStack(2), List.of(new ProcessingRecipe.Extra(ModItems.NEODYMIUM_PILE.toStack(), 0.25F)), 0), null);
        pressing(output, ModItems.IRON_PLATE, Tags.Items.INGOTS_IRON);
        pressing(output, ModItems.COPPER_PLATE, Tags.Items.INGOTS_COPPER);
        pressing(output, ModItems.BRONZE_PLATE, ModTags.BRONZE_INGOTS);
        pressing(output, ModItems.STEEL_PLATE, ModTags.STEEL_INGOTS);
        pressing(output, ModItems.TITANIUM_PLATE, ModTags.TITANIUM_INGOTS);
        pressing(output, ModItems.NIOBIUM_PLATE, ModTags.NIOBIUM_INGOTS);
        pressing(output, ModItems.ALUMINIUM_PLATE, ModTags.ALUMINIUM_INGOTS);
        new SingleItemRecipeBuilder(RecipeCategory.MISC, ElectricSmeltingRecipe::new, Ingredient.of(ModTags.BLOOMERY_ORES), Items.IRON_INGOT, 1)
                .unlockedBy("has_ore", has(ModTags.BLOOMERY_ORES)).save(output, RTTC.id("electric_smelting/iron_ingot"));
    }

    private static final float COBALT_CHANCE = 0.15F, NEODYMIUM_CHANCE = 0.25F;

    private static void macerating(RecipeOutput output, TagKey<Item> raw, ItemLike crushed, ProcessingRecipe.Extra... extras) {
        output.accept(RTTC.id("macerating/" + getItemName(crushed)), new MaceratingRecipe(Ingredient.of(raw), new ItemStack(crushed, 2), List.of(extras)), null);
    }

    private static void rotor(RecipeOutput output, TagKey<Item> plates, ItemLike rotor) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, rotor).pattern("PPP").pattern("PSP").pattern("PPP").define('P', plates).define('S', ModBlocks.SHAFTS.get(KineticMaterial.STEEL))
                .unlockedBy("has_turbine", has(ModBlocks.STEAM_TURBINE)).save(output);
    }

    private static void magnet(RecipeOutput output, ItemLike dust, ItemLike magnet) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, magnet).requires(dust, 3).requires(Tags.Items.INGOTS_IRON).unlockedBy("has_dust", has(dust)).save(output);
    }

    private static void electrolyzing(RecipeOutput output, ItemLike result, int count, ItemLike from, int oxygen) {
        output.accept(RTTC.id("electrolyzing/" + getItemName(from)), new ElectrolyzingRecipe(Ingredient.of(from), new ItemStack(result, count), oxygen), null);
    }

    private static void pressing(RecipeOutput output, ItemLike plate, TagKey<Item> ingots) {
        new SingleItemRecipeBuilder(RecipeCategory.MISC, PressingRecipe::new, Ingredient.of(ingots), plate, 1)
                .unlockedBy("has_ingot", has(ingots)).save(output, RTTC.id("pressing/" + getItemName(plate)));
    }

    /** What can be mined or is a nuisance to get. No fuel, no uranium: that would be energy for nothing. No netherite either. */
    private static void copying(RecipeOutput output) {
        Map.ofEntries(Map.entry(Items.DIAMOND, 1), Map.entry(Items.EMERALD, 1), Map.entry(Items.RAW_GOLD, 4), Map.entry(Items.RAW_IRON, 8), Map.entry(Items.RAW_COPPER, 12),
                Map.entry(ModItems.RAW_TIN.get(), 12), Map.entry(Items.REDSTONE, 16), Map.entry(Items.LAPIS_LAZULI, 16), Map.entry(Items.QUARTZ, 16), Map.entry(Items.GLOWSTONE_DUST, 16),
                Map.entry(Items.AMETHYST_SHARD, 8), Map.entry(Items.PRISMARINE_CRYSTALS, 8), Map.entry(Items.OBSIDIAN, 8), Map.entry(Items.CLAY_BALL, 32), Map.entry(Items.SLIME_BALL, 8), Map.entry(Items.ENDER_PEARL, 2))
                .forEach((item, count) -> new SingleItemRecipeBuilder(RecipeCategory.MISC, CopyingRecipe::new, Ingredient.of(item), item, count)
                        .unlockedBy("has_item", has(item)).save(output, RTTC.id("copying/" + getItemName(item))));
    }

    private static void encased(RecipeOutput output, ItemLike bricks, TagKey<Item> plates, ItemLike to) {
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, to, 2).pattern("PA").pattern("AP").define('P', plates).define('A', bricks)
                .unlockedBy("has_plate", has(plates)).save(output);
    }

    /** Bricks out of a furnace, or twice as fast out of vanilla's blast furnace. */
    private static void fired(RecipeOutput output, ItemLike from, ItemLike to) {
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(from), RecipeCategory.BUILDING_BLOCKS, to, 0.1F, 200).unlockedBy(getHasName(from), has(from)).save(output);
        SimpleCookingRecipeBuilder.blasting(Ingredient.of(from), RecipeCategory.BUILDING_BLOCKS, to, 0.1F, 100).unlockedBy(getHasName(from), has(from))
                .save(output, RTTC.id(getItemName(to) + "_from_blasting"));
    }

    private static void coking(RecipeOutput output) {
        fired(output, ModItems.ADOBE_BRICKS, ModItems.KILN_BRICKS);
        fired(output, ModItems.FIRE_CLAY, ModItems.FIRE_BRICKS);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.FIRE_CLAY, 4).requires(Items.CLAY_BALL, 4).requires(ModItems.BRICK_DUST, 4)
                .requires(Ingredient.of(Items.BLAZE_POWDER, Items.MAGMA_CREAM)).unlockedBy("has_brick_dust", has(ModItems.BRICK_DUST)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.COKE_OVEN)
                .pattern("FPF").pattern("F F").pattern("FPF")
                .define('F', ModItems.KILN_BRICKS).define('P', ModTags.IRON_PLATES)
                .unlockedBy("has_kiln_bricks", has(ModItems.KILN_BRICKS)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.BLAST_FURNACE)
                .pattern("FFF").pattern("FBF").pattern("FFF")
                .define('F', ModItems.FIRE_BRICKS).define('B', ModItems.BLOOMERY)
                .unlockedBy("has_coke", has(ModTags.COKE)).save(output);
        nineBlockStorageRecipes(output, RecipeCategory.MISC, ModItems.STEEL_INGOT, RecipeCategory.BUILDING_BLOCKS, ModItems.STEEL_BLOCK);
        output.accept(RTTC.id("coking/coke"), new CokingRecipe(Ingredient.of(Items.COAL), new ItemStack(ModItems.COKE.get()), 250), null);
        output.accept(RTTC.id("coking/charcoal"), new CokingRecipe(Ingredient.of(ItemTags.LOGS_THAT_BURN), new ItemStack(Items.CHARCOAL), 100), null);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModItems.TREATED_PLANKS, 8)
                .pattern("PPP").pattern("PCP").pattern("PPP")
                .define('P', ItemTags.PLANKS).define('C', ModFluids.CREOSOTE.bucket)
                .unlockedBy("has_creosote", has(ModFluids.CREOSOTE.bucket)).save(output);
        for (boolean breaks : new boolean[] {true, false}) {
            ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, breaks ? ModBlocks.BLOCK_BREAKER : ModBlocks.BLOCK_PLACER)
                    .pattern("CTC").pattern("SGS").pattern("CPC").define('C', Tags.Items.COBBLESTONES).define('T', breaks ? Items.IRON_PICKAXE : Items.PISTON)
                    .define('S', ModBlocks.SHAFTS.get(KineticMaterial.IRON)).define('G', ModBlocks.GEARBOXES.get(KineticMaterial.IRON)).define('P', ModTags.IRON_PLATES)
                    .unlockedBy("has_gearbox", has(ModBlocks.GEARBOXES.get(KineticMaterial.IRON))).save(output);
        }
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.MECHANICAL_HAND)
                .pattern("BTB").pattern("SGS").pattern("CPC").define('B', ModTags.BRONZE_PLATES).define('T', Items.PISTON).define('C', Tags.Items.COBBLESTONES)
                .define('S', ModBlocks.SHAFTS.get(KineticMaterial.IRON)).define('G', ModBlocks.GEARBOXES.get(KineticMaterial.IRON)).define('P', ModTags.IRON_PLATES)
                .unlockedBy("has_gearbox", has(ModBlocks.GEARBOXES.get(KineticMaterial.IRON))).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.FAN)
                .pattern("PIP").pattern("ISI").pattern("PIP")
                .define('P', ModItems.TREATED_PLANKS).define('I', ModTags.IRON_PLATES).define('S', ModBlocks.SHAFTS.get(KineticMaterial.WOOD))
                .unlockedBy("has_planks", has(ModItems.TREATED_PLANKS)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.WEIGHT_DRUM)
                .pattern("PIP").pattern("TST").pattern("PIP")
                .define('P', ModItems.TREATED_PLANKS).define('I', ModTags.IRON_PLATES).define('T', Tags.Items.STRINGS).define('S', ModBlocks.SHAFTS.get(KineticMaterial.IRON))
                .unlockedBy("has_planks", has(ModItems.TREATED_PLANKS)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.ESCAPEMENT)
                .pattern("PIP").pattern("ISI").pattern("PIP")
                .define('P', ModItems.TREATED_PLANKS).define('I', ModTags.IRON_PLATES).define('S', ModBlocks.SHAFTS.get(KineticMaterial.IRON))
                .unlockedBy("has_planks", has(ModItems.TREATED_PLANKS)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, ModBlocks.WINCH)
                .pattern("PSP").pattern("TTT").pattern("PIP")
                .define('P', ModItems.TREATED_PLANKS).define('I', ModTags.IRON_PLATES).define('T', Tags.Items.STRINGS).define('S', ModBlocks.SHAFTS.get(KineticMaterial.IRON))
                .unlockedBy("has_planks", has(ModItems.TREATED_PLANKS)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.WAXED_ADOBE_BRICKS, 8)
                .pattern("AAA").pattern("AWA").pattern("AAA").define('A', ModItems.ADOBE_BRICKS).define('W', ModItems.BEESWAX)
                .unlockedBy("has_wax", has(ModItems.BEESWAX)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.DIFFUSER, 4)
                .pattern("WIW").pattern("I I").pattern("WIW").define('W', ModBlocks.WAXED_ADOBE_BRICKS).define('I', Items.IRON_BARS)
                .unlockedBy("has_bricks", has(ModBlocks.WAXED_ADOBE_BRICKS)).save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModBlocks.ENERGY_HATCH).requires(ModItems.MACHINE_CASING).requires(ModBlocks.COPPER_CABLE)
                .unlockedBy("has_casing", has(ModItems.MACHINE_CASING)).save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModBlocks.ITEM_HATCH).requires(ModItems.BRONZE_CASING).requires(Items.HOPPER)
                .unlockedBy("has_casing", has(ModItems.BRONZE_CASING)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.CULTIVATOR)
                .pattern("SCS").pattern("HWH").pattern("SCS")
                .define('S', ModTags.STEEL_PLATES).define('C', ModItems.CIRCUIT).define('H', Items.IRON_HOE).define('W', ModBlocks.WAXED_ADOBE_BRICKS)
                .unlockedBy("has_circuit", has(ModItems.CIRCUIT)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.HYGROMETER)
                .pattern("PGP").pattern("CWC").pattern("PPP").define('G', Items.GLASS).define('P', ModTags.COPPER_PLATES).define('W', ModBlocks.WAXED_ADOBE_BRICKS).define('C', ModItems.CIRCUIT)
                .unlockedBy("has_cultivator", has(ModBlocks.CULTIVATOR)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.ACIDITY_SENSOR)
                .pattern("PLP").pattern("CWC").pattern("PPP").define('L', ModItems.LEMON).define('P', ModTags.COPPER_PLATES).define('W', ModBlocks.WAXED_ADOBE_BRICKS).define('C', ModItems.CIRCUIT)
                .unlockedBy("has_cultivator", has(ModBlocks.CULTIVATOR)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.CULTIVATOR_MOTOR)
                .pattern("SMS").pattern("CWC").pattern("SSS").define('M', ModBlocks.MOTOR).define('S', ModTags.STEEL_PLATES).define('W', ModBlocks.WAXED_ADOBE_BRICKS).define('C', ModItems.CIRCUIT)
                .unlockedBy("has_cultivator", has(ModBlocks.CULTIVATOR)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.BACKPACK)
                .pattern("LTL").pattern("LCL").pattern("LLL")
                .define('L', Tags.Items.LEATHERS).define('T', Tags.Items.STRINGS).define('C', Tags.Items.CHESTS_WOODEN)
                .unlockedBy("has_leather", has(Tags.Items.LEATHERS)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.DIVING_HELMET)
                .pattern("BBB").pattern("BGB")
                .define('B', ModTags.BRONZE_PLATES).define('G', Tags.Items.GLASS_BLOCKS_COLORLESS)
                .unlockedBy("has_plate", has(ModTags.BRONZE_PLATES)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.ROCK_DRILL)
                .pattern("BTB").pattern("BPB").pattern(" S ")
                .define('B', ModTags.BRONZE_PLATES).define('T', ModBlocks.TANKS.get(TankMaterial.GLASS)).define('P', Items.PISTON).define('S', ModTags.STEEL_INGOTS)
                .unlockedBy("has_steel", has(ModTags.STEEL_INGOTS)).save(output);
        electric(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, ModItems.HANDCAR)
                .pattern("SLS").pattern("PMP").define('S', Tags.Items.RODS_WOODEN).define('L', Items.LEVER).define('P', ItemTags.PLANKS).define('M', Items.MINECART)
                .unlockedBy("has_minecart", has(Items.MINECART)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, ModItems.SNOW_PLOUGH)
                .pattern("P  ").pattern("PP ").pattern("PPM").define('P', ModTags.IRON_PLATES).define('M', Items.MINECART)
                .unlockedBy("has_minecart", has(Items.MINECART)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, ModItems.PASSENGER_CARRIAGE)
                .pattern("PPP").pattern("B B").pattern("SMS").define('P', ModTags.IRON_PLATES).define('B', Items.IRON_BARS).define('S', ItemTags.WOODEN_STAIRS).define('M', Items.MINECART)
                .unlockedBy("has_minecart", has(Items.MINECART)).save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.TRANSPORTATION, ModItems.DINING_CAR).requires(ModItems.PASSENGER_CARRIAGE).requires(Items.SMOKER).requires(Tags.Items.CHESTS_WOODEN)
                .unlockedBy("has_carriage", has(ModItems.PASSENGER_CARRIAGE)).save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.TRANSPORTATION, ModItems.TANK_CART).requires(Items.MINECART).requires(ModBlocks.TANKS.get(TankCart.MATERIAL))
                .unlockedBy("has_minecart", has(Items.MINECART)).save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.TRANSPORTATION, ModItems.TRAIN_SCHEDULE).requires(Items.BOOK).requires(Tags.Items.DUSTS_REDSTONE).requires(ModTags.BRONZE_PLATES)
                .unlockedBy("has_station", has(ModItems.STATION_RAIL)).save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.TRANSPORTATION, ModItems.STATION_RAIL, 2).requires(Items.RAIL, 2).requires(ModTags.BRONZE_PLATES).requires(Tags.Items.DUSTS_REDSTONE)
                .unlockedBy("has_locomotive", has(ModItems.LOCOMOTIVE)).save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.TRANSPORTATION, ModItems.SIGNAL_RAIL, 2).requires(Items.RAIL, 2).requires(ModTags.BRONZE_PLATES).requires(Items.REDSTONE_TORCH)
                .unlockedBy("has_locomotive", has(ModItems.LOCOMOTIVE)).save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.TRANSPORTATION, ModItems.ROUTING_RAIL).requires(Items.DETECTOR_RAIL).requires(ModTags.BRONZE_PLATES)
                .unlockedBy("has_locomotive", has(ModItems.LOCOMOTIVE)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, ModItems.CHAIN_LIFT_RAIL, 6)
                .pattern("RCR").pattern("RSR").pattern("RCR")
                .define('R', Items.RAIL).define('C', Items.CHAIN).define('S', ModBlocks.SHAFTS.get(KineticMaterial.IRON))
                .unlockedBy("has_iron_shaft", has(ModBlocks.SHAFTS.get(KineticMaterial.IRON))).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, ModItems.STEEL_RAIL, 16)
                .pattern("S S").pattern("SPS").pattern("S S")
                .define('S', ModTags.STEEL_INGOTS).define('P', ModBlocks.TREATED_PLANKS)
                .unlockedBy("has_steel", has(ModTags.STEEL_INGOTS)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, ModItems.MAGLEV_RAIL, 6)
                .pattern("RRR").pattern("XXX").pattern("RRR")
                .define('R', ModItems.STEEL_RAIL).define('X', ModItems.SUPERCONDUCTING_CABLE)
                .unlockedBy("has_superconducting_cable", has(ModItems.SUPERCONDUCTING_CABLE)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, ModItems.MAGLEV_FEEDER)
                .pattern("SXS").pattern("KMK").pattern("SXS")
                .define('S', ModTags.STEEL_PLATES).define('X', ModItems.SUPERCONDUCTING_CABLE).define('K', ModItems.COPPER_COIL).define('M', ModItems.MACHINE_CASING)
                .unlockedBy("has_superconducting_cable", has(ModItems.SUPERCONDUCTING_CABLE)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, ModItems.TUNNEL_BORE)
                .pattern("PPP").pattern("PDL").pattern("PPP")
                .define('P', ModTags.STEEL_PLATES).define('D', ModBlocks.DRILL).define('L', ModItems.LOCOMOTIVE)
                .unlockedBy("has_locomotive", has(ModItems.LOCOMOTIVE)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, ModItems.LOCOMOTIVE)
                .pattern("BE").pattern("PM")
                .define('B', ModBlocks.BOILER).define('E', ModBlocks.STEAM_ENGINE).define('P', ModTags.BRONZE_PLATES).define('M', Items.MINECART)
                .unlockedBy("has_engine", has(ModBlocks.STEAM_ENGINE)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModItems.CALLIOPE, 4)
                .pattern(" G ").pattern("PRP").pattern("PPP")
                .define('P', ModTags.COPPER_PLATES).define('G', Tags.Items.INGOTS_GOLD).define('R', Tags.Items.DUSTS_REDSTONE)
                .unlockedBy("has_whistle", has(ModItems.WHISTLE)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.FLOOD_GATE).pattern("P P").pattern("PBP").pattern("III").define('P', ModTags.BRONZE_PLATES).define('B', Items.BUCKET).define('I', Items.IRON_BARS)
                .unlockedBy("has_pump", has(ModBlocks.PUMP)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, ModItems.LEVEL_CROSSING, 2).pattern("TNT").pattern("WPR").pattern(" P ").define('T', Items.REDSTONE_TORCH).define('N', Items.NOTE_BLOCK)
                .define('W', Tags.Items.DYES_WHITE).define('R', Tags.Items.DYES_RED).define('P', ModTags.IRON_PLATES).unlockedBy("has_plate", has(ModTags.IRON_PLATES)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, ModItems.LAUNCH_PAD, 2).pattern("PPP").pattern("SIS").pattern("PPP").define('P', ModTags.STEEL_PLATES).define('S', Tags.Items.SLIMEBALLS).define('I', Items.PISTON)
                .unlockedBy("has_steel", has(ModTags.STEEL_PLATES)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.SORTING_GATE, 4).pattern("BTB").pattern("BTB").define('B', Items.IRON_BARS).define('T', Items.REDSTONE_TORCH)
                .unlockedBy("has_bars", has(Items.IRON_BARS)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.BAIT_POST).pattern("B").pattern("S").pattern("P").define('B', Items.BOWL).define('S', Tags.Items.RODS_WOODEN).define('P', ItemTags.PLANKS)
                .unlockedBy("has_bowl", has(Items.BOWL)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.FEEDING_TROUGH).pattern("P P").pattern("PPP").pattern("S S").define('P', ItemTags.PLANKS).define('S', Tags.Items.RODS_WOODEN)
                .unlockedBy("has_wheat", has(Items.WHEAT)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.SHEARER).pattern("PSP").pattern("BCB").define('P', ModItems.TREATED_PLANKS).define('S', ModBlocks.SHAFTS.get(KineticMaterial.IRON)).define('B', ModTags.BRONZE_PLATES).define('C', Items.SHEARS)
                .unlockedBy("has_planks", has(ModItems.TREATED_PLANKS)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.PAINT_SPRAYER).pattern(" B ").pattern("PGP").pattern(" P ").define('B', Items.STONE_BUTTON).define('G', Items.GLASS_BOTTLE).define('P', ModTags.IRON_PLATES)
                .unlockedBy("has_plate", has(ModTags.IRON_PLATES)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModItems.WATCHER).pattern("PRP").pattern("GCR").pattern("PRP").define('P', ModTags.IRON_PLATES).define('G', Tags.Items.GLASS_BLOCKS)
                .define('R', Items.REDSTONE).define('C', ModItems.CIRCUIT).unlockedBy("has_circuit", has(ModItems.CIRCUIT)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModItems.STEP_CONTROLLER).pattern("PGP").pattern("LCL").pattern("PLP").define('P', ModTags.IRON_PLATES).define('G', Tags.Items.GLASS_PANES)
                .define('L', ModItems.LOGIC_PLATE).define('C', ModItems.CIRCUIT).unlockedBy("has_circuit", has(ModItems.CIRCUIT)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModItems.SEQUENCER).pattern("PGP").pattern("NCN").pattern("PRP").define('P', ModItems.TREATED_PLANKS).define('G', Tags.Items.GLASS_PANES).define('N', Items.NOTE_BLOCK).define('C', ModItems.CIRCUIT).define('R', Items.REDSTONE)
                .unlockedBy("has_circuit", has(ModItems.CIRCUIT)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.SPEAKER, 4).pattern("TWT").pattern("WCW").pattern("TWT").define('T', ModItems.TREATED_PLANKS).define('W', Items.PAPER).define('C', ModItems.COPPER_COIL)
                .unlockedBy("has_coil", has(ModItems.COPPER_COIL)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.PHONOGRAPH).pattern("C C").pattern(" C ").pattern("PSP").define('C', ModTags.COPPER_PLATES).define('P', ModItems.TREATED_PLANKS).define('S', ModBlocks.SHAFTS.get(KineticMaterial.IRON))
                .unlockedBy("has_planks", has(ModItems.TREATED_PLANKS)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.FOUNTAIN_JET, 4).pattern(" P ").pattern("PGP").pattern("PRP").define('P', ModTags.COPPER_PLATES).define('G', Items.GLOWSTONE_DUST)
                .define('R', Tags.Items.DUSTS_REDSTONE).unlockedBy("has_plate", has(ModTags.COPPER_PLATES)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.STAR_PROJECTOR).pattern("PGP").pattern("GLG").pattern("PCP").define('P', ModTags.IRON_PLATES).define('G', Tags.Items.GLASS_BLOCKS_COLORLESS)
                .define('L', Items.GLOWSTONE).define('C', ModItems.CIRCUIT).unlockedBy("has_circuit", has(ModItems.CIRCUIT)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.HOLOGRAM_TABLE).pattern("GLG").pattern("CMC").pattern("SRS").define('G', Items.GLOWSTONE_DUST).define('L', ModBlocks.LASER_PROJECTOR).define('C', ModItems.CIRCUIT)
                .define('M', ModBlocks.MACHINE_CASING).define('S', ModTags.STEEL_PLATES).define('R', ModItems.RADAR).unlockedBy("has_radar", has(ModItems.RADAR)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModItems.RADAR).pattern(" K ").pattern("CMC").pattern(" G ").define('K', Items.COMPASS).define('C', ModItems.CIRCUIT).define('M', ModBlocks.MACHINE_CASING).define('G', Tags.Items.GLASS_PANES)
                .unlockedBy("has_circuit", has(ModItems.CIRCUIT)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, ModItems.POPCORN_MACHINE).pattern("WWW").pattern("GKG").pattern("PCP").define('W', ItemTags.WOOL).define('G', Tags.Items.GLASS_BLOCKS_COLORLESS).define('K', Items.BUCKET)
                .define('P', ModTags.BRONZE_PLATES).define('C', ModItems.BRONZE_CASING).unlockedBy("has_maize", has(ModItems.MAIZE)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, ModItems.COFFEE_MACHINE).pattern("PIP").pattern("PCP").pattern("PBP").define('P', ModTags.BRONZE_PLATES).define('I', Items.IRON_BARS).define('C', ModItems.CUP).define('B', ModItems.BRONZE_CASING)
                .unlockedBy("has_beans", has(ModItems.COFFEE_BEANS)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, ModItems.CUP, 4).pattern("B B").pattern("BBB").define('B', Items.BRICK).unlockedBy("has_beans", has(ModItems.COFFEE_BEANS)).save(output);
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(ModItems.COFFEE_BEANS), RecipeCategory.FOOD, ModItems.ROASTED_COFFEE_BEANS, 0.1F, 200).unlockedBy("has_beans", has(ModItems.COFFEE_BEANS)).save(output);
        SimpleCookingRecipeBuilder.smoking(Ingredient.of(ModItems.COFFEE_BEANS), RecipeCategory.FOOD, ModItems.ROASTED_COFFEE_BEANS, 0.1F, 100).unlockedBy("has_beans", has(ModItems.COFFEE_BEANS)).save(output, RTTC.id("roasted_coffee_beans_from_smoking"));
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(ModItems.TEA_LEAVES), RecipeCategory.FOOD, ModItems.DRIED_TEA, 0.1F, 200).unlockedBy("has_tea", has(ModItems.TEA_LEAVES)).save(output);
        SimpleCookingRecipeBuilder.smoking(Ingredient.of(ModItems.TEA_LEAVES), RecipeCategory.FOOD, ModItems.DRIED_TEA, 0.1F, 100).unlockedBy("has_tea", has(ModItems.TEA_LEAVES)).save(output, RTTC.id("dried_tea_from_smoking"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.LEMON_TEA).requires(ModItems.TEA).requires(ModItems.LEMON).unlockedBy("has_tea", has(ModItems.TEA)).save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.HONEY_TEA).requires(ModItems.TEA).requires(ModItems.HONEY).unlockedBy("has_tea", has(ModItems.TEA)).save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.FRUIT_SALAD).requires(Items.APPLE).requires(ModItems.LEMON).requires(ModItems.MANGO).requires(Items.BOWL).unlockedBy("has_mango", has(ModItems.MANGO)).save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.WALNUT_COOKIE, 8).requires(ModItems.FLOUR, 2).requires(ModItems.WALNUT).unlockedBy("has_walnut", has(ModItems.WALNUT)).save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.PANCAKES, 2).requires(ModItems.FLOUR).requires(Tags.Items.EGGS).requires(ModItems.MAPLE_SYRUP).unlockedBy("has_syrup", has(ModItems.MAPLE_SYRUP)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.TREE_TAP).pattern("II").pattern(" B").define('I', Tags.Items.INGOTS_IRON).define('B', Items.BUCKET).unlockedBy("has_maple", has(Timber.MAPLE.logItems)).save(output);
        ModBlocks.TIMBER.forEach((timber, parts) -> {
            planksFromLogs(output, parts.planks(), timber.logItems, 4);
            sawing(output, timber.logItems, parts.planks().asItem(), 6);
            woodFromLogs(output, parts.wood(), parts.log());
            woodFromLogs(output, parts.strippedWood(), parts.strippedLog());
            generateRecipes(output, parts.family(), FeatureFlags.VANILLA_SET);
        });
        for (Fruit fruit : Fruit.values()) {
            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.FRUIT_SAPLINGS.get(fruit)).requires(Items.OAK_SAPLING).requires(fruit.item()).unlockedBy("has_fruit", has(fruit.item())).save(output);
        }
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.FERTILIZER, 4).requires(Items.BONE_MEAL, 2).requires(ItemTags.COALS).requires(ItemTags.DIRT).unlockedBy("has_bone_meal", has(Items.BONE_MEAL)).save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.FERTILIZER, 8).requires(Items.BONE_MEAL, 2).requires(ModItems.SALTPETRE).requires(ItemTags.DIRT).unlockedBy("has_saltpetre", has(ModItems.SALTPETRE)).save(output, RTTC.id("fertilizer_from_saltpetre"));
        ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, ModItems.PASSENGER_TUBE, 8).pattern("GGG").pattern("P P").pattern("GGG").define('G', Tags.Items.GLASS_BLOCKS_COLORLESS).define('P', ModTags.BRONZE_PLATES)
                .unlockedBy("has_plate", has(ModTags.BRONZE_PLATES)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CARRIER_FRAME, 8).pattern("TST").pattern("S S").pattern("TST").define('T', ModBlocks.TREATED_PLANKS).define('S', ModTags.STEEL_PLATES)
                .unlockedBy("has_steel", has(ModTags.STEEL_PLATES)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CARRIER_MOTOR).pattern("SFS").pattern("FMF").pattern("SCS").define('S', ModTags.STEEL_PLATES).define('F', ModItems.CARRIER_FRAME)
                .define('M', ModBlocks.MOTOR).define('C', ModItems.CIRCUIT).unlockedBy("has_frame", has(ModItems.CARRIER_FRAME)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.MELTER).pattern("WCW").pattern("PMP").pattern("PBP").define('W', ModBlocks.WINDING).define('C', ModItems.CIRCUIT).define('M', ModBlocks.MACHINE_CASING).define('P', ModTags.STEEL_PLATES)
                .define('B', Items.MAGMA_BLOCK).unlockedBy("has_casing", has(ModBlocks.MACHINE_CASING)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.FREEZER).pattern("WCW").pattern("PMP").define('W', ModBlocks.WINDING).define('C', ModItems.CIRCUIT).define('M', ModBlocks.MACHINE_CASING).define('P', ModTags.IRON_PLATES)
                .unlockedBy("has_circuit", has(ModItems.CIRCUIT)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ENGRAVER).pattern("SDS").pattern("CTC").pattern("SMS")
                .define('S', ModTags.STEEL_PLATES).define('D', Tags.Items.GEMS_DIAMOND).define('C', ModItems.CIRCUIT).define('T', Items.ENCHANTING_TABLE).define('M', ModBlocks.MACHINE_CASING)
                .unlockedBy("has_circuit", has(ModItems.CIRCUIT)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.TRADING_POST).pattern("PEP").pattern("CMC").pattern("PBP").define('P', ItemTags.PLANKS).define('E', Items.EMERALD).define('C', ModItems.CIRCUIT)
                .define('M', ModBlocks.MACHINE_CASING).define('B', Items.CHEST).unlockedBy("has_emerald", has(Items.EMERALD)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.BREWING_VAT).pattern("GBG").pattern("CMC").pattern("PPP")
                .define('G', Tags.Items.GLASS_BLOCKS).define('B', Items.BREWING_STAND).define('C', ModItems.CIRCUIT).define('M', ModBlocks.MACHINE_CASING).define('P', ModTags.IRON_PLATES)
                .unlockedBy("has_stand", has(Items.BREWING_STAND)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.TELEPORT_JAMMER).pattern("SES").pattern("CMC").pattern("SRS").define('S', ModTags.STEEL_PLATES).define('E', Items.ENDER_EYE).define('C', ModItems.CIRCUIT)
                .define('M', ModBlocks.MACHINE_CASING).define('R', Items.REDSTONE_BLOCK).unlockedBy("has_eye", has(Items.ENDER_EYE)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.VAPORIZER).pattern("BBB").pattern("CMC").pattern("PFP")
                .define('B', Items.IRON_BARS).define('C', ModItems.CIRCUIT).define('M', ModBlocks.MACHINE_CASING).define('P', ModTags.IRON_PLATES).define('F', ModBlocks.FLUID_PIPE)
                .unlockedBy("has_vat", has(ModItems.BREWING_VAT)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.POCKET_ROOM).pattern("PSP").pattern("CMC").pattern("PSP")
                .define('P', Items.POPPED_CHORUS_FRUIT).define('S', Items.SHULKER_SHELL).define('C', ModItems.CIRCUIT).define('M', ModBlocks.MACHINE_CASING)
                .unlockedBy("has_shell", has(Items.SHULKER_SHELL)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.MONSTER_MACHINE).pattern("SCS").pattern("DMD").pattern("SES")
                .define('S', ModTags.STEEL_PLATES).define('C', ModItems.CIRCUIT).define('M', ModBlocks.MACHINE_CASING).define('D', Tags.Items.STORAGE_BLOCKS_DIAMOND).define('E', Items.ENDER_EYE)
                .unlockedBy("has_circuit", has(ModItems.CIRCUIT)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.EXPERIENCE_DRAIN).pattern("BBB").pattern("LGL").pattern("PPP").define('B', Items.IRON_BARS).define('L', Tags.Items.GEMS_LAPIS).define('G', Items.GLASS_BOTTLE).define('P', ModTags.BRONZE_PLATES)
                .unlockedBy("has_plate", has(ModTags.BRONZE_PLATES)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.SKY_SIGN).pattern("WWW").pattern("WRW").pattern("TIT").define('W', ItemTags.WOOL).define('R', ModItems.STEEL_ROPE).define('T', ModItems.TREATED_PLANKS)
                .define('I', ModTags.IRON_PLATES).unlockedBy("has_rope", has(ModItems.STEEL_ROPE)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.NEON_SIGN).pattern("TTT").pattern("PRP").define('T', ModTags.NEON_TUBES).define('P', ModTags.IRON_PLATES).define('R', Items.REDSTONE)
                .unlockedBy("has_tube", has(ModTags.NEON_TUBES)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ROBOT_ARM).pattern("PPM").pattern("P C").pattern("KM ").define('P', ModTags.IRON_PLATES).define('M', ModBlocks.WINDING).define('C', ModItems.CIRCUIT).define('K', ModBlocks.MACHINE_CASING)
                .unlockedBy("has_circuit", has(ModItems.CIRCUIT)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.COLLECTOR).pattern(" H ").pattern("WMW").pattern(" C ").define('H', Items.HOPPER).define('W', ModBlocks.WINDING).define('M', ModBlocks.MACHINE_CASING).define('C', ModItems.CIRCUIT)
                .unlockedBy("has_circuit", has(ModItems.CIRCUIT)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PARCEL_OFFICE).pattern("SPS").pattern("TCT").pattern("TTT").define('S', Tags.Items.STRINGS).define('P', Items.PAPER).define('T', ModBlocks.TREATED_PLANKS).define('C', Tags.Items.CHESTS_WOODEN)
                .unlockedBy("has_planks", has(ModBlocks.TREATED_PLANKS)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.DRAFTING_TABLE).pattern("PIP").pattern("TTT").pattern("T T").define('P', Items.PAPER).define('I', ModTags.IRON_PLATES).define('T', ModBlocks.TREATED_PLANKS)
                .unlockedBy("has_planks", has(ModBlocks.TREATED_PLANKS)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.MISSION_CONTROL).pattern("GRG").pattern("CMC").pattern("SAS").define('G', Tags.Items.GLASS_PANES).define('R', ModItems.RADAR).define('C', ModItems.CIRCUIT)
                .define('M', ModBlocks.MACHINE_CASING).define('S', ModTags.STEEL_PLATES).define('A', ModBlocks.ACCUMULATOR).unlockedBy("has_radar", has(ModItems.RADAR)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.MIXING_TANK).pattern("GPG").pattern("CMC").pattern("SBS").define('G', ModBlocks.HARDENED_GLASS).define('P', ModBlocks.AGITATED_VAT)
                .define('C', ModItems.CIRCUIT).define('M', ModBlocks.MACHINE_CASING).define('S', ModTags.STEEL_PLATES).define('B', Items.BUCKET).unlockedBy("has_moon_dust", has(ModItems.MOON_DUST)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.TITANIUM_DUST).pattern("PP").pattern("PP").define('P', ModItems.TITANIUM_PILE).unlockedBy("has_titanium_pile", has(ModItems.TITANIUM_PILE)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.NEODYMIUM_DUST).pattern("PP").pattern("PP").define('P', ModItems.NEODYMIUM_PILE).unlockedBy("has_neodymium_pile", has(ModItems.NEODYMIUM_PILE)).save(output);
        smelting(output, ModItems.TITANIUM_DUST, ModItems.TITANIUM_INGOT, 1);
        nineBlockStorageRecipes(output, RecipeCategory.MISC, ModItems.TITANIUM_INGOT, RecipeCategory.BUILDING_BLOCKS, ModItems.TITANIUM_BLOCK);
        nineBlockStorageRecipes(output, RecipeCategory.MISC, ModItems.ION_CRYSTAL, RecipeCategory.BUILDING_BLOCKS, ModItems.ION_CRYSTAL_BLOCK);
        nineBlockStorageRecipes(output, RecipeCategory.MISC, ModItems.NIOBIUM_INGOT, RecipeCategory.BUILDING_BLOCKS, ModItems.NIOBIUM_BLOCK);
        nineBlockStorageRecipes(output, RecipeCategory.MISC, ModItems.ALUMINIUM_INGOT, RecipeCategory.BUILDING_BLOCKS, ModItems.ALUMINIUM_BLOCK);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModItems.MARS_BRICKS, 4).pattern("SS").pattern("SS").define('S', Ingredient.of(ModItems.MARS_STONE, ModItems.BANDED_MARS_STONE)).unlockedBy("has_mars_stone", has(ModItems.MARS_STONE)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModItems.MOON_STONE, 4).pattern("RR").pattern("RR").define('R', ModItems.MOON_ROCK).unlockedBy("has_moon_rock", has(ModItems.MOON_ROCK)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModItems.MOON_BRICKS, 4).pattern("SS").pattern("SS").define('S', ModItems.MOON_STONE).unlockedBy("has_moon_rock", has(ModItems.MOON_ROCK)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.MOON_BOOTS).pattern("RBR").pattern("R R").define('R', ModItems.MOON_ROCK).define('B', Items.LEATHER_BOOTS).unlockedBy("has_moon_rock", has(ModItems.MOON_ROCK)).save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.MOON_PANEL).requires(ModBlocks.SOLAR_PANEL).requires(ModItems.MOON_ROCK, 4).unlockedBy("has_moon_rock", has(ModItems.MOON_ROCK)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModItems.WEATHER_STATION).pattern("BIB").pattern(" I ").pattern("PRP").define('B', Items.BOWL).define('I', Tags.Items.INGOTS_IRON).define('P', ModTags.IRON_PLATES).define('R', Tags.Items.DUSTS_REDSTONE)
                .unlockedBy("has_plate", has(ModTags.IRON_PLATES)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.AQUARIUM, 4).pattern("IGI").pattern("GWG").pattern("ISI").define('I', ModTags.IRON_PLATES).define('G', Tags.Items.GLASS_BLOCKS).define('W', Items.WATER_BUCKET).define('S', Items.GRAVEL)
                .unlockedBy("has_plate", has(ModTags.IRON_PLATES)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.SHOWCASE).pattern("GGG").pattern("G G").pattern("TTT").define('G', Tags.Items.GLASS_PANES).define('T', ModBlocks.TREATED_PLANKS)
                .unlockedBy("has_planks", has(ModBlocks.TREATED_PLANKS)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, ModItems.FUEL_PUMP).pattern("SGS").pattern("PTP").pattern("SSS").define('S', ModTags.STEEL_PLATES).define('G', ModItems.GAUGE).define('P', ModBlocks.FLUID_PIPE).define('T', ModBlocks.TANKS.get(TankMaterial.COPPER))
                .unlockedBy("has_diesel", has(ModFluids.DIESEL.bucket)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.BALSA_GLIDER).pattern("BSB").pattern(" P ").define('B', ItemTags.WOODEN_SLABS).define('S', Tags.Items.RODS_WOODEN).define('P', Items.PAPER)
                .unlockedBy("has_paper", has(Items.PAPER)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.KITE).pattern(" P ").pattern("PTP").pattern(" S ").define('P', Items.PAPER).define('T', Tags.Items.RODS_WOODEN).define('S', Tags.Items.STRINGS)
                .unlockedBy("has_paper", has(Items.PAPER)).save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, ModItems.EMPTY_BALLOON, 4).requires(Tags.Items.SLIMEBALLS).requires(Tags.Items.STRINGS).unlockedBy("has_slime", has(Tags.Items.SLIMEBALLS)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, ModItems.AIRSHIP).pattern("WWW").pattern("SBS").pattern("PCP").define('W', ItemTags.WOOL).define('S', ModTags.STEEL_PLATES).define('B', ModItems.HOT_AIR_BALLOON)
                .define('P', Items.PISTON).define('C', Tags.Items.CHESTS_WOODEN).unlockedBy("has_diesel", has(ModFluids.DIESEL.bucket)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, ModItems.BUMPER_CAR).pattern("ILI").pattern("INI").pattern("WWW").define('I', ModTags.IRON_PLATES).define('L', Items.LEATHER).define('N', ModBlocks.WINDING).define('W', ItemTags.WOOL)
                .unlockedBy("has_floor", has(ModItems.DISCO_FLOOR)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, ModItems.SLEDGE).pattern("W S").pattern("PPP").pattern("III").define('W', ItemTags.WOOL).define('S', Items.STRING).define('P', ItemTags.PLANKS).define('I', Tags.Items.INGOTS_IRON)
                .unlockedBy("has_snowball", has(Items.SNOWBALL)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.SKATES).pattern("B").pattern("P").define('B', Items.LEATHER_BOOTS).define('P', ModTags.IRON_PLATES)
                .unlockedBy("has_iron_plate", has(ModTags.IRON_PLATES)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.FLAMETHROWER).pattern("FPP").pattern(" LT").define('F', Items.FLINT_AND_STEEL).define('P', ModTags.STEEL_PLATES).define('L', Items.LEVER)
                .define('T', ModBlocks.TANKS.get(TankMaterial.GLASS)).unlockedBy("has_diesel", has(ModFluids.DIESEL.bucket)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.SNOWBALL_GUN).pattern("IIP").pattern(" LW").define('I', ModTags.IRON_PLATES).define('P', Items.PISTON).define('L', Items.LEVER).define('W', ItemTags.PLANKS)
                .unlockedBy("has_snowball", has(Items.SNOWBALL)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.LIGHTHOUSE).pattern("SSS").pattern("GLG").pattern("SCS").define('S', ModTags.STEEL_PLATES).define('G', Tags.Items.GLASS_BLOCKS).define('L', Items.GLOWSTONE)
                .define('C', ModItems.CIRCUIT).unlockedBy("has_circuit", has(ModItems.CIRCUIT)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.STREET_LAMP, 8).pattern("II").pattern("GI").pattern(" I").define('I', ModTags.IRON_PLATES).define('G', Items.GLOWSTONE)
                .unlockedBy("has_asphalt", has(ModItems.ASPHALT)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, ModItems.BULLDOZER).pattern("PDM").pattern("PEP").pattern("III").define('P', ModTags.STEEL_PLATES).define('D', Tags.Items.DYES_YELLOW).define('M', ModItems.MACHINE_CASING)
                .define('E', Items.PISTON).define('I', ModTags.IRON_PLATES).unlockedBy("has_diesel", has(ModFluids.DIESEL.bucket)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, ModItems.TRAILER).pattern("P P").pattern("CIC").pattern("W W").define('P', ModTags.STEEL_PLATES).define('C', Items.CHEST).define('I', ModTags.IRON_PLATES)
                .define('W', Items.COAL_BLOCK).unlockedBy("has_car", has(ModItems.ROAD_CAR)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, ModItems.CARAVAN).pattern("PPP").pattern("GBG").pattern("PTP").define('P', ItemTags.PLANKS).define('G', Items.GLASS_PANE).define('B', ItemTags.BEDS)
                .define('T', ModItems.TRAILER).unlockedBy("has_trailer", has(ModItems.TRAILER)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, ModItems.HOVERCRAFT).pattern("PFP").pattern("SES").pattern("LLL").define('P', ModTags.STEEL_PLATES).define('F', ModBlocks.FAN).define('S', ModTags.IRON_PLATES)
                .define('E', Items.PISTON).define('L', Items.LEATHER).unlockedBy("has_diesel", has(ModFluids.DIESEL.bucket)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, ModItems.HELICOPTER).pattern(" F ").pattern("GDF").pattern("SCS").define('F', ModBlocks.FAN).define('G', Tags.Items.GLASS_BLOCKS_COLORLESS).define('D', ModBlocks.DIESEL_ENGINE)
                .define('S', ModTags.STEEL_PLATES).define('C', Items.CHAIN).unlockedBy("has_engine", has(ModBlocks.DIESEL_ENGINE)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, ModItems.MONSTER_TRUCK).pattern("SES").pattern("CRC").pattern("CSC").define('S', ModTags.STEEL_PLATES).define('E', ModBlocks.DIESEL_ENGINE).define('C', Items.COAL_BLOCK)
                .define('R', ModItems.ROAD_CAR).unlockedBy("has_road_car", has(ModItems.ROAD_CAR)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, ModItems.MOTORBIKE).pattern(" L ").pattern("SPS").pattern("CBC").define('L', Items.LEATHER).define('S', ModTags.STEEL_PLATES).define('P', Items.PISTON)
                .define('C', Items.COAL_BLOCK).define('B', ModItems.BICYCLE).unlockedBy("has_bicycle", has(ModItems.BICYCLE)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, ModItems.FIRE_ENGINE).pattern(" L ").pattern("PCT").pattern(" S ").define('L', Items.REDSTONE_LAMP).define('P', ModBlocks.PUMP).define('C', ModItems.ROAD_CAR)
                .define('T', ModBlocks.TANKS.get(TankMaterial.IRON)).define('S', ModTags.STEEL_PLATES).unlockedBy("has_car", has(ModItems.ROAD_CAR)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, ModItems.BIPLANE).pattern("WFW").pattern("SES").pattern("WLW").define('W', ItemTags.WOOL).define('F', ModBlocks.FAN).define('S', ModTags.STEEL_PLATES).define('E', Items.PISTON)
                .define('L', Items.LEATHER).unlockedBy("has_diesel", has(ModFluids.DIESEL.bucket)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, ModItems.BICYCLE).pattern("L I").pattern("III").pattern("C C").define('L', Items.LEATHER).define('I', Tags.Items.INGOTS_IRON).define('C', Items.CHAIN)
                .unlockedBy("has_chain", has(Items.CHAIN)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, ModItems.WALKER).pattern("PCP").pattern("AEA").pattern("P P").define('P', ModTags.STEEL_PLATES).define('C', ModItems.CIRCUIT).define('A', ModBlocks.ROBOT_ARM)
                .define('E', ModBlocks.DIESEL_ENGINE).unlockedBy("has_arm", has(ModBlocks.ROBOT_ARM)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, ModItems.WRECKING_CRANE).pattern("BBC").pattern("PEC").pattern("PDI").define('B', ModBlocks.STEEL_BEAM).define('C', Items.CHAIN).define('P', ModTags.STEEL_PLATES)
                .define('E', ModBlocks.DIESEL_ENGINE).define('D', ModItems.BULLDOZER).define('I', Items.IRON_BLOCK).unlockedBy("has_bulldozer", has(ModItems.BULLDOZER)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, ModItems.EXCAVATOR).pattern("SDS").pattern("EBE").pattern("SCS").define('S', ModItems.STEEL_BLOCK).define('D', Tags.Items.STORAGE_BLOCKS_DIAMOND).define('E', ModBlocks.DIESEL_ENGINE)
                .define('B', ModItems.BULLDOZER).define('C', ModItems.CIRCUIT).unlockedBy("has_bulldozer", has(ModItems.BULLDOZER)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, ModItems.FORKLIFT).pattern("SLY").pattern("PEP").pattern("IIP").define('P', ModTags.STEEL_PLATES).define('Y', Tags.Items.DYES_YELLOW).define('L', Items.LEATHER)
                .define('E', Items.PISTON).define('I', ModTags.IRON_PLATES).define('S', ModBlocks.STEEL_BEAM).unlockedBy("has_diesel", has(ModFluids.DIESEL.bucket)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, ModItems.TRACTOR).pattern("RLP").pattern("PEP").pattern("CHC").define('P', ModTags.STEEL_PLATES).define('R', Tags.Items.DYES_RED).define('L', Items.LEATHER)
                .define('E', Items.PISTON).define('C', Items.COAL_BLOCK).define('H', Items.IRON_HOE).unlockedBy("has_diesel", has(ModFluids.DIESEL.bucket)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, ModItems.MOWER).pattern(" LD").pattern("PEP").pattern("ISI").define('P', ModTags.STEEL_PLATES).define('D', Tags.Items.DYES_GREEN).define('L', Items.LEATHER)
                .define('E', Items.PISTON).define('I', ModTags.IRON_PLATES).define('S', Items.SHEARS).unlockedBy("has_diesel", has(ModFluids.DIESEL.bucket)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, ModItems.ROAD_CAR).pattern("PLP").pattern("SES").pattern("CCC").define('P', ModTags.STEEL_PLATES).define('L', Tags.Items.DYES_RED).define('S', Items.LEATHER)
                .define('E', Items.PISTON).define('C', Items.COAL_BLOCK).unlockedBy("has_diesel", has(ModFluids.DIESEL.bucket)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.FINISH_LINE, 6).pattern("WBW").pattern("BWB").define('W', Tags.Items.DYES_WHITE).define('B', Tags.Items.DYES_BLACK).unlockedBy("has_dye", has(Tags.Items.DYES_BLACK)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.ROAD_LINE, 12).pattern("W").pattern("W").pattern("W").define('W', Tags.Items.DYES_WHITE).unlockedBy("has_asphalt", has(ModItems.ASPHALT)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.ROAD_ARROW, 16).pattern(" W ").pattern("W W").pattern(" W ").define('W', Tags.Items.DYES_WHITE).unlockedBy("has_asphalt", has(ModItems.ASPHALT)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.ROAD_CROSSING, 16).pattern("W W").pattern("W W").define('W', Tags.Items.DYES_WHITE).unlockedBy("has_asphalt", has(ModItems.ASPHALT)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.ROAD_PARKING, 16).pattern("WW").pattern("WW").pattern("W ").define('W', Tags.Items.DYES_WHITE).unlockedBy("has_asphalt", has(ModItems.ASPHALT)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.LIFE_SUPPORT).pattern("LGL").pattern("CMC").pattern("SBS").define('L', ItemTags.LEAVES).define('G', Tags.Items.GLASS_BLOCKS).define('C', ModItems.CIRCUIT)
                .define('M', ModBlocks.MACHINE_CASING).define('S', ModTags.STEEL_PLATES).define('B', ModItems.BATTERY).unlockedBy("has_circuit", has(ModItems.CIRCUIT)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.KEG).pattern("PPP").pattern("I C").pattern("PPP").define('P', ItemTags.PLANKS).define('I', ModTags.IRON_PLATES).define('C', Tags.Items.INGOTS_COPPER)
                .unlockedBy("has_plate", has(ModTags.IRON_PLATES)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.LAVA_LAMP).pattern("I").pattern("G").pattern("T").define('I', ModTags.IRON_PLATES).define('G', Tags.Items.GLASS_BLOCKS).define('T', Items.TORCH)
                .unlockedBy("has_plate", has(ModTags.IRON_PLATES)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, ModItems.ROPE_BRIDGE, 6).pattern("S S").pattern("PPP").define('S', Tags.Items.STRINGS).define('P', ItemTags.PLANKS)
                .unlockedBy("has_string", has(Tags.Items.STRINGS)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.SCARECROW).pattern(" P ").pattern("SWS").pattern(" H ").define('P', Ingredient.of(Items.PUMPKIN, Items.CARVED_PUMPKIN)).define('S', Tags.Items.RODS_WOODEN).define('W', ItemTags.WOOL).define('H', Items.HAY_BLOCK)
                .unlockedBy("has_hay", has(Items.HAY_BLOCK)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.CHANDELIER).pattern(" H ").pattern("GGG").pattern("CCC").define('H', Items.CHAIN).define('G', Tags.Items.INGOTS_GOLD).define('C', ItemTags.CANDLES)
                .unlockedBy("has_gold", has(Tags.Items.INGOTS_GOLD)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.TABLE_LAMP).pattern("W").pattern("T").pattern("P").define('W', ItemTags.WOOL).define('T', Items.TORCH).define('P', ItemTags.PLANKS)
                .unlockedBy("has_wool", has(ItemTags.WOOL)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.CURTAIN, 6).pattern("SSS").pattern("W W").pattern("W W").define('W', ItemTags.WOOL).define('S', Tags.Items.RODS_WOODEN)
                .unlockedBy("has_wool", has(ItemTags.WOOL)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.QUANTUM_STORAGE).pattern("TXT").pattern("CDC").pattern("TET").define('T', ModTags.TITANIUM_PLATES).define('X', ModItems.MOON_CRYSTAL)
                .define('C', ModItems.CIRCUIT).define('D', ModBlocks.STORE_DESK).define('E', Items.ENDER_PEARL).unlockedBy("has_moon_crystal", has(ModItems.MOON_CRYSTAL)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.STORAGE_UNIT).pattern("SGS").pattern("GCG").pattern("SGS").define('S', ModTags.STEEL_PLATES).define('G', Tags.Items.GLASS_BLOCKS)
                .define('C', ModItems.CIRCUIT).unlockedBy("has_terminal", has(ModBlocks.QUANTUM_STORAGE)).save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModBlocks.EXPORT_PORT).requires(ModBlocks.ITEM_HATCH).requires(ModItems.CIRCUIT)
                .unlockedBy("has_terminal", has(ModBlocks.QUANTUM_STORAGE)).save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModBlocks.CRAFTING_PORT).requires(ModBlocks.EXPORT_PORT).requires(Items.CRAFTING_TABLE)
                .unlockedBy("has_terminal", has(ModBlocks.QUANTUM_STORAGE)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.STORAGE_CABLE, 12).pattern("LLL").pattern("CCC").pattern("LLL").define('L', Items.LEATHER).define('C', ModItems.COPPER_PLATE)
                .unlockedBy("has_desk", has(ModBlocks.STORE_DESK)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.STORAGE_INTERFACE, 2).pattern("PIP").pattern("ICI").pattern("PIP").define('P', ItemTags.PLANKS).define('I', ModTags.IRON_PLATES).define('C', ModBlocks.STORAGE_CABLE)
                .unlockedBy("has_cable", has(ModBlocks.STORAGE_CABLE)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.STORE_DESK).pattern("IBI").pattern("CWC").pattern("PPP").define('I', ModTags.IRON_PLATES).define('B', Items.BOOK).define('C', Tags.Items.CHESTS_WOODEN)
                .define('W', Items.CRAFTING_TABLE).define('P', ItemTags.PLANKS).unlockedBy("has_iron_plate", has(ModTags.IRON_PLATES)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModBlocks.WOODWORKING_BENCH).pattern(" I ").pattern("PCP").pattern("PPP").define('I', Tags.Items.INGOTS_IRON).define('P', ItemTags.PLANKS).define('C', Items.CRAFTING_TABLE)
                .unlockedBy("has_iron", has(Tags.Items.INGOTS_IRON)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.WATER_TOWER).pattern("PIP").pattern("PBI").pattern("PIP").define('P', ModItems.TREATED_PLANKS).define('I', ModTags.IRON_PLATES).define('B', Items.BUCKET)
                .unlockedBy("has_planks", has(ModItems.TREATED_PLANKS)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.LOADING_STATION).pattern("SHS").pattern("ACA").pattern("SHS").define('S', ModTags.STEEL_PLATES).define('H', Items.HOPPER).define('A', ModBlocks.ACTUATOR)
                .define('C', ModBlocks.BRONZE_CASING).unlockedBy("has_actuator", has(ModBlocks.ACTUATOR)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.TITANIUM_SHELL, 16).pattern(" T ").pattern("TMT").pattern(" T ").define('T', ModTags.TITANIUM_PLATES).define('M', ModBlocks.MACHINE_CASING)
                .unlockedBy("has_niobium", has(ModTags.NIOBIUM_PLATES)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.FUSION_COIL, 8).pattern(" N ").pattern("TWT").pattern(" N ").define('N', ModTags.NIOBIUM_PLATES).define('T', ModTags.TIN_INGOTS).define('W', ModBlocks.WINDING)
                .unlockedBy("has_niobium", has(ModTags.NIOBIUM_PLATES)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.EXPORT_DEPOT).pattern("SCS").pattern("POP").pattern("SCS").define('S', ModTags.STEEL_PLATES).define('C', ModItems.CIRCUIT)
                .define('P', ModItems.TREATED_PLANKS).define('O', ModItems.PARCEL_OFFICE).unlockedBy("has_office", has(ModItems.PARCEL_OFFICE)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.LASER_LENS).pattern("TTT").pattern("GXG").pattern(" G ").define('T', ModItems.TITANIUM_PLATE).define('G', ModBlocks.HARDENED_GLASS)
                .define('X', ModItems.MOON_CRYSTAL).unlockedBy("has_crystal", has(ModItems.MOON_CRYSTAL)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.CORE_LASER).pattern("SCS").pattern("CLC").pattern("SCS").define('S', ModBlocks.TITANIUM_SHELL).define('C', ModItems.CIRCUIT)
                .define('L', ModItems.MINING_LASER).unlockedBy("has_niobium", has(ModTags.NIOBIUM_PLATES)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.SUPPLY_CANNON).pattern("TCT").pattern("WMW").pattern("TCT").define('T', ModTags.TITANIUM_PLATES).define('C', ModItems.CIRCUIT)
                .define('W', ModBlocks.WINDING).define('M', ModItems.MACHINE_CASING).unlockedBy("has_titanium", has(ModTags.TITANIUM_PLATES)).save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.TOOLS, ModItems.SUPPLY_FLARE, 4).requires(ModItems.FLARE, 4).requires(ModItems.CIRCUIT)
                .unlockedBy("has_supply_cannon", has(ModBlocks.SUPPLY_CANNON)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.SPACE_ELEVATOR).pattern("SKS").pattern("CTC").pattern("SKS").define('S', ModBlocks.TITANIUM_SHELL).define('K', ModBlocks.FUSION_COIL)
                .define('C', ModItems.CIRCUIT).define('T', ModBlocks.TELEPORTER).unlockedBy("has_niobium", has(ModTags.NIOBIUM_PLATES)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.PARTICLE_COLLIDER).pattern("SCS").pattern("NMN").pattern("SCS").define('S', ModBlocks.TITANIUM_SHELL).define('C', ModItems.CIRCUIT)
                .define('N', ModBlocks.FUSION_COIL).define('M', ModItems.MOON_CRYSTAL).unlockedBy("has_fusion_coil", has(ModBlocks.FUSION_COIL)).save(output);
        Map.of(Items.IRON_BLOCK, ModItems.BLACK_HOLE, Items.GOLD_BLOCK, Items.NETHERITE_SCRAP, Items.AMETHYST_BLOCK, Items.ECHO_SHARD, Items.SEA_LANTERN, Items.HEART_OF_THE_SEA, ModItems.MOON_CRYSTAL, ModItems.STAR_CRYSTAL)
                .forEach((from, to) -> new SingleItemRecipeBuilder(RecipeCategory.MISC, CollidingRecipe::new, Ingredient.of(from), to, 1)
                        .unlockedBy("has_item", has(from)).save(output, RTTC.id("colliding/" + getItemName(to))));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.RADIO_TELESCOPE).pattern("III").pattern("CKC").pattern("SMS").define('I', Items.IRON_BLOCK).define('C', ModItems.CIRCUIT)
                .define('K', ModItems.STAR_CRYSTAL).define('S', ModTags.STEEL_PLATES).define('M', ModBlocks.MACHINE_CASING).unlockedBy("has_star_crystal", has(ModItems.STAR_CRYSTAL)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.GOLDEN_RECORD).pattern(" G ").pattern("GNG").pattern(" G ").define('G', Tags.Items.INGOTS_GOLD).define('N', Items.NOTE_BLOCK)
                .unlockedBy("has_telescope", has(ModBlocks.RADIO_TELESCOPE)).save(output);
        Map.of(Items.CAKE, new ItemStack(ModItems.STAR_CRYSTAL.get()), Items.HONEY_BOTTLE, new ItemStack(ModItems.MOON_CRYSTAL.get()), Items.PUMPKIN_PIE, new ItemStack(Items.DIAMOND),
                Items.PAINTING, new ItemStack(Items.ENDER_PEARL, 2), Items.GOLDEN_CARROT, new ItemStack(Items.EXPERIENCE_BOTTLE, 4), Items.EGG, new ItemStack(Items.ECHO_SHARD))
                .forEach((from, to) -> output.accept(RTTC.id("trading/" + getItemName(from)), new TradingRecipe("", Ingredient.of(from), to), null));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.INDUCTION_SPIRE).pattern("SXS").pattern("CPC").pattern("SXS").define('S', ModBlocks.TITANIUM_SHELL).define('X', ModItems.ION_CRYSTAL)
                .define('C', ModItems.CIRCUIT).define('P', ModBlocks.CHARGING_PAD).unlockedBy("has_ion_crystal", has(ModItems.ION_CRYSTAL)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.ATMOSPHERE_SPIRE).pattern("SXS").pattern("CLC").pattern("SXS").define('S', ModBlocks.TITANIUM_SHELL).define('X', ModItems.STAR_CRYSTAL)
                .define('C', ModItems.CIRCUIT).define('L', ModItems.LIFE_SUPPORT).unlockedBy("has_star_crystal", has(ModItems.STAR_CRYSTAL)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.WARP_GATE).pattern("SXS").pattern("CTC").pattern("SXS").define('S', ModBlocks.TITANIUM_SHELL).define('X', ModItems.STAR_CRYSTAL)
                .define('C', ModItems.CIRCUIT).define('T', ModBlocks.TELEPORTER).unlockedBy("has_star_crystal", has(ModItems.STAR_CRYSTAL)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.ORBITAL_DOCK).pattern("SKS").pattern("CMC").pattern("SKS").define('S', ModBlocks.TITANIUM_SHELL).define('K', ModBlocks.FUSION_COIL)
                .define('C', ModItems.CIRCUIT).define('M', ModBlocks.MACHINE_CASING).unlockedBy("has_niobium", has(ModTags.NIOBIUM_PLATES)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.FUSION_REACTOR).pattern("SCS").pattern("XKX").pattern("SCS").define('S', ModBlocks.TITANIUM_SHELL).define('C', ModItems.CIRCUIT)
                .define('X', ModItems.MOON_CRYSTAL).define('K', ModBlocks.FUSION_COIL).unlockedBy("has_niobium", has(ModTags.NIOBIUM_PLATES)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.SEED_PRESS).pattern("IPI").pattern("CMC").pattern("ITI").define('I', ModTags.IRON_PLATES).define('P', Items.PISTON).define('C', ModItems.CIRCUIT)
                .define('M', ModBlocks.MACHINE_CASING).define('T', ModBlocks.TANKS.get(TankMaterial.GLASS)).unlockedBy("has_circuit", has(ModItems.CIRCUIT)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.FERMENTER).pattern("PCP").pattern("BMB").pattern("PCP").define('P', ModItems.TREATED_PLANKS).define('C', ModItems.CIRCUIT)
                .define('B', Items.BARREL).define('M', ModBlocks.MACHINE_CASING).unlockedBy("has_circuit", has(ModItems.CIRCUIT)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.BIO_REFINERY).pattern("SCS").pattern("OME").pattern("SCS").define('S', ModTags.STEEL_PLATES).define('C', ModItems.CIRCUIT)
                .define('O', ModFluids.PLANT_OIL.bucket).define('E', ModFluids.ETHANOL.bucket).define('M', ModBlocks.MACHINE_CASING).unlockedBy("has_plant_oil", has(ModFluids.PLANT_OIL.bucket)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.COMBUSTION_GENERATOR).pattern("SPS").pattern("OMO").pattern("STS").define('S', ModTags.STEEL_PLATES).define('P', Items.PISTON).define('O', ModItems.COPPER_COIL)
                .define('M', ModBlocks.MACHINE_CASING).define('T', ModBlocks.TANKS.get(TankMaterial.COPPER)).unlockedBy("has_circuit", has(ModItems.CIRCUIT)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.TERRAFORMER).pattern("SNS").pattern("PMK").pattern("SCS").define('S', ModTags.STEEL_PLATES).define('N', Items.SNOW_BLOCK).define('P', ItemTags.SAPLINGS)
                .define('M', ModBlocks.MACHINE_CASING).define('K', Items.CACTUS).define('C', ModItems.CIRCUIT).unlockedBy("has_circuit", has(ModItems.CIRCUIT)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.GREENHOUSE).pattern("GGG").pattern("FMF").pattern("GCG").define('G', ModBlocks.GREENHOUSE_GLASS).define('F', ModItems.FERTILIZER)
                .define('M', ModBlocks.MACHINE_CASING).define('C', ModItems.CIRCUIT).unlockedBy("has_circuit", has(ModItems.CIRCUIT)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.GREENHOUSE_GLASS, 8).pattern("GGG").pattern("GIG").pattern("GGG").define('G', Tags.Items.GLASS_BLOCKS_COLORLESS)
                .define('I', ModTags.IRON_PLATES).unlockedBy("has_iron_plate", has(ModTags.IRON_PLATES)).save(output);
        for (Map.Entry<ItemLike, ItemLike> pipe : Map.<ItemLike, ItemLike>of(ModBlocks.GLASS_FLUID_PIPE, ModItems.FLUID_PIPE, ModBlocks.GLASS_ITEM_PIPE, ModBlocks.ITEM_PIPES.get(PipeMaterial.BRONZE), ModBlocks.GLASS_CABLE, ModItems.INSULATED_COPPER_CABLE).entrySet()) {
            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, pipe.getKey()).requires(ModBlocks.GREENHOUSE_GLASS).requires(pipe.getValue())
                    .unlockedBy("has_glass", has(ModBlocks.GREENHOUSE_GLASS)).save(output);
        }
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.OXYGEN_VENT).pattern("SBS").pattern("TMT").pattern("SCS").define('S', ModTags.STEEL_PLATES).define('B', Items.IRON_BARS)
                .define('T', ModBlocks.TANKS.get(TankMaterial.GLASS)).define('M', ModBlocks.MACHINE_CASING).define('C', ModItems.CIRCUIT).unlockedBy("has_circuit", has(ModItems.CIRCUIT)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.RECALL_DEVICE).pattern("XEX").pattern("CLC").pattern("SBS").define('X', ModItems.MOON_CRYSTAL).define('E', Items.ENDER_EYE).define('C', ModItems.CIRCUIT)
                .define('L', ModItems.LINKING_TOOL).define('S', ModTags.STEEL_PLATES).define('B', ModItems.BATTERY).unlockedBy("has_moon_crystal", has(ModItems.MOON_CRYSTAL)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.WRENCH).pattern("P P").pattern(" P ").pattern(" P ").define('P', ModTags.IRON_PLATES).unlockedBy("has_iron_plate", has(ModTags.IRON_PLATES)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.LINE_TESTER).pattern("T").pattern("P").pattern("R").define('T', Items.REDSTONE_TORCH).define('P', ModTags.IRON_PLATES).define('R', Tags.Items.DUSTS_REDSTONE)
                .unlockedBy("has_iron_plate", has(ModTags.IRON_PLATES)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.MOON_FIELD).pattern("SXS").pattern("CMC").pattern("SWS").define('X', ModItems.MOON_CRYSTAL).define('C', ModItems.CIRCUIT).define('M', ModBlocks.MACHINE_CASING)
                .define('S', ModTags.STEEL_PLATES).define('W', ModBlocks.WINDING).unlockedBy("has_moon_crystal", has(ModItems.MOON_CRYSTAL)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModItems.MOON_LAMP, 4).pattern(" G ").pattern("GXG").pattern(" G ").define('G', Tags.Items.GLASS_BLOCKS).define('X', ModItems.MOON_CRYSTAL)
                .unlockedBy("has_moon_crystal", has(ModItems.MOON_CRYSTAL)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ENDER_CRATE).pattern("SPS").pattern("PCP").pattern("SPS").define('S', ModTags.STEEL_PLATES).define('P', Tags.Items.ENDER_PEARLS).define('C', Tags.Items.CHESTS_WOODEN)
                .unlockedBy("has_ender_pearl", has(Tags.Items.ENDER_PEARLS)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ENDER_TANK).pattern("SPS").pattern("PTP").pattern("SPS").define('S', ModTags.STEEL_PLATES).define('P', Tags.Items.ENDER_PEARLS).define('T', ModBlocks.TANKS.get(TankMaterial.GLASS))
                .unlockedBy("has_ender_pearl", has(Tags.Items.ENDER_PEARLS)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.GRAPPLING_HOOK).pattern(" PP").pattern("SXP").pattern("S  ").define('P', ModTags.IRON_PLATES).define('S', Tags.Items.STRINGS).define('X', Items.PISTON)
                .unlockedBy("has_iron_plate", has(ModTags.IRON_PLATES)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModItems.DISCO_FLOOR, 8).pattern("GRG").pattern("YLB").pattern("GPG").define('G', Tags.Items.GLASS_BLOCKS).define('R', Tags.Items.DYES_RED).define('Y', Tags.Items.DYES_YELLOW)
                .define('B', Tags.Items.DYES_BLUE).define('P', Tags.Items.DYES_PINK).define('L', Items.REDSTONE_LAMP).unlockedBy("has_lamp", has(Items.REDSTONE_LAMP)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.THEREMIN).pattern("C C").pattern("PNP").pattern("PRP").define('P', ItemTags.PLANKS).define('C', Tags.Items.INGOTS_COPPER)
                .define('N', Items.NOTE_BLOCK).define('R', Tags.Items.DUSTS_REDSTONE).unlockedBy("has_note_block", has(Items.NOTE_BLOCK)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModItems.HOURGLASS).pattern("PGP").pattern(" S ").pattern("PGP").define('P', ItemTags.PLANKS).define('G', Items.GLASS)
                .define('S', ItemTags.SAND).unlockedBy("has_glass", has(Items.GLASS)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.WIND_CHIMES).pattern(" S ").pattern("PPP").pattern("CSC").define('S', Tags.Items.STRINGS).define('P', ItemTags.PLANKS)
                .define('C', Tags.Items.INGOTS_COPPER).unlockedBy("has_copper", has(Tags.Items.INGOTS_COPPER)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.POGO_STICK).pattern("SSS").pattern(" I ").pattern(" B ").define('S', Tags.Items.RODS_WOODEN).define('I', Tags.Items.INGOTS_IRON)
                .define('B', Tags.Items.SLIMEBALLS).unlockedBy("has_slime", has(Tags.Items.SLIMEBALLS)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.HANG_GLIDER).pattern("LLL").pattern("LIL").pattern("S S").define('L', Tags.Items.LEATHERS).define('I', ModTags.IRON_PLATES).define('S', Tags.Items.RODS_WOODEN)
                .unlockedBy("has_iron_plate", has(ModTags.IRON_PLATES)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.LIGHTNING_TOWER).pattern("SOS").pattern("OAO").pattern("SCS").define('S', ModTags.STEEL_PLATES).define('O', ModItems.COPPER_COIL).define('A', ModItems.ACCUMULATOR).define('C', ModBlocks.MACHINE_CASING)
                .unlockedBy("has_accumulator", has(ModItems.ACCUMULATOR)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.BRAZIER).pattern("BSB").pattern("PPP").pattern(" P ").define('B', Items.IRON_BARS).define('S', ModItems.SULPHUR)
                .define('P', ModTags.IRON_PLATES).unlockedBy("has_sulphur", has(ModItems.SULPHUR)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.RELAY, 2).pattern(" E ").pattern("CMC").pattern(" E ").define('E', Tags.Items.ENDER_PEARLS).define('C', ModItems.CIRCUIT)
                .define('M', ModBlocks.MACHINE_CASING).unlockedBy("has_circuit", has(ModItems.CIRCUIT)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.THERMOPILE).pattern("CIC").pattern("IOI").pattern("CIC").define('C', ModTags.COPPER_PLATES).define('I', ModTags.IRON_PLATES).define('O', ModItems.COPPER_COIL)
                .unlockedBy("has_coil", has(ModItems.COPPER_COIL)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.LAVA_GENERATOR).pattern("SGS").pattern("OTO").pattern("SCS").define('S', ModTags.STEEL_PLATES).define('O', ModItems.COPPER_COIL).define('G', Tags.Items.GLASS_BLOCKS).define('T', ModBlocks.TANKS.get(TankMaterial.GLASS)).define('C', ModBlocks.MACHINE_CASING)
                .unlockedBy("has_copper_coil", has(ModItems.COPPER_COIL)).save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.CHEESE, 3).requires(Items.MILK_BUCKET).requires(Items.BROWN_MUSHROOM).unlockedBy("has_milk", has(Items.MILK_BUCKET)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, ModItems.RAW_PIZZA).pattern("CBC").pattern("FFF").define('C', ModTags.CHEESE).define('B', Items.BEETROOT).define('F', ModItems.FLOUR).unlockedBy("has_cheese", has(ModTags.CHEESE)).save(output);
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(ModItems.RAW_PIZZA), RecipeCategory.FOOD, ModItems.PIZZA, 0.35F, 200).unlockedBy("has_raw_pizza", has(ModItems.RAW_PIZZA)).save(output);
        SimpleCookingRecipeBuilder.smoking(Ingredient.of(ModItems.RAW_PIZZA), RecipeCategory.FOOD, ModItems.PIZZA, 0.35F, 100).unlockedBy("has_raw_pizza", has(ModItems.RAW_PIZZA)).save(output, RTTC.id("pizza_from_smoking"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.TOOLS, ModItems.POCKET_WORKBENCH).requires(Items.CRAFTING_TABLE).requires(Tags.Items.LEATHERS).requires(Tags.Items.STRINGS).unlockedBy("has_leather", has(Tags.Items.LEATHERS)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.BUILDERS_WAND).pattern(" PD").pattern(" SP").pattern("S  ").define('P', ModTags.STEEL_PLATES).define('D', Tags.Items.GEMS_DIAMOND).define('S', Tags.Items.RODS_WOODEN)
                .unlockedBy("has_steel_plate", has(ModTags.STEEL_PLATES)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.SLEEPING_BAG).pattern("LWW").define('L', Tags.Items.LEATHERS).define('W', ItemTags.WOOL).unlockedBy("has_wool", has(ItemTags.WOOL)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.HAMMOCK).pattern("S S").pattern("WWW").pattern("I I").define('S', Tags.Items.STRINGS).define('W', ItemTags.WOOL).define('I', Tags.Items.RODS_WOODEN)
                .unlockedBy("has_wool", has(ItemTags.WOOL)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.SWING).pattern("S S").pattern("S S").pattern("SPS").define('S', Tags.Items.STRINGS).define('P', ItemTags.WOODEN_SLABS)
                .unlockedBy("has_string", has(Tags.Items.STRINGS)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.WATER_SLIDE, 8).pattern("P P").pattern("PBP").define('P', ModTags.IRON_PLATES).define('B', Items.WATER_BUCKET).unlockedBy("has_plate", has(ModTags.IRON_PLATES)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.CAROUSEL).pattern("WWW").pattern("GSG").pattern("PPP").define('W', ItemTags.WOOL).define('G', Tags.Items.INGOTS_GOLD).define('S', ModBlocks.SHAFTS.get(KineticMaterial.WOOD)).define('P', ItemTags.PLANKS)
                .unlockedBy("has_shaft", has(ModBlocks.SHAFTS.get(KineticMaterial.WOOD))).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.TRAMPOLINE, 4).pattern("SWS").pattern("SWS").pattern("I I").define('S', Tags.Items.STRINGS).define('W', ItemTags.WOOL).define('I', Tags.Items.INGOTS_IRON)
                .unlockedBy("has_wool", has(ItemTags.WOOL)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.SOFA, 2).pattern("W  ").pattern("WWW").pattern("P P").define('W', ItemTags.WOOL).define('P', ItemTags.PLANKS).unlockedBy("has_wool", has(ItemTags.WOOL)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModItems.SMOKE_MACHINE).pattern("PBP").pattern("RCR").pattern("PPP").define('P', ModTags.IRON_PLATES).define('B', Items.IRON_BARS).define('R', Tags.Items.DUSTS_REDSTONE).define('C', Items.CAMPFIRE)
                .unlockedBy("has_iron_plate", has(ModTags.IRON_PLATES)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.SPRINKLER)
                .pattern("PIP").pattern(" F ")
                .define('P', ModTags.COPPER_PLATES).define('I', Items.IRON_BARS).define('F', ModItems.FLUID_PIPE)
                .unlockedBy("has_pipe", has(ModItems.FLUID_PIPE)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModItems.WHISTLE)
                .pattern(" G ").pattern("BRB").pattern(" B ")
                .define('B', ModTags.BRONZE_PLATES).define('G', Tags.Items.INGOTS_GOLD).define('R', Tags.Items.DUSTS_REDSTONE)
                .unlockedBy("has_plate", has(ModTags.BRONZE_PLATES)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, ModBlocks.INCLINED_BELT, 3).pattern("  B").pattern(" B ").pattern("B  ").define('B', ModBlocks.CONVEYOR_BELT)
                .unlockedBy("has_conveyor_belt", has(ModBlocks.CONVEYOR_BELT)).save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.TRANSPORTATION, ModBlocks.CONVEYOR_BELT).requires(ModBlocks.INCLINED_BELT)
                .unlockedBy("has_inclined_belt", has(ModBlocks.INCLINED_BELT)).save(output, RTTC.id("conveyor_belt_from_inclined"));
        ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, ModBlocks.CONVEYOR_BELT, 6)
                .pattern("LLL").pattern("PSP")
                .define('L', Tags.Items.LEATHERS).define('P', ModItems.TREATED_PLANKS).define('S', ModBlocks.SHAFTS.get(KineticMaterial.WOOD))
                .unlockedBy("has_planks", has(ModItems.TREATED_PLANKS)).save(output);
        stairBuilder(ModItems.TREATED_STAIRS, Ingredient.of(ModItems.TREATED_PLANKS)).unlockedBy("has_planks", has(ModItems.TREATED_PLANKS)).save(output);
        slab(output, RecipeCategory.BUILDING_BLOCKS, ModItems.TREATED_SLAB, ModItems.TREATED_PLANKS);
    }

    /** By hand it is 4 planks, or 2 for bamboo. */
    private static void sawing(RecipeOutput output, TagKey<Item> from, Item to, int count) {
        new SingleItemRecipeBuilder(RecipeCategory.BUILDING_BLOCKS, SawingRecipe::new, Ingredient.of(from), to, count)
                .unlockedBy("has_wood", has(from))
                .save(output, RTTC.id("sawing/" + getItemName(to)));
    }

    private static void bees(RecipeOutput output) {
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.BEE_SMOKER).pattern(" L").pattern("CK").pattern("CC")
                .define('L', Tags.Items.LEATHERS).define('C', Tags.Items.INGOTS_COPPER).define('K', ItemTags.COALS)
                .unlockedBy("has_copper", has(Tags.Items.INGOTS_COPPER)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.BEEHOUSE).pattern("SSS").pattern("PCP").pattern("PPP")
                .define('S', ItemTags.WOODEN_SLABS).define('P', ItemTags.PLANKS).define('C', ModTags.COMBS)
                .unlockedBy("has_comb", has(ModTags.COMBS)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.APIARY).pattern("PIP").pattern("WBW").pattern("PPP")
                .define('P', ModItems.TREATED_PLANKS).define('I', ModTags.IRON_PLATES).define('W', ModItems.BEESWAX).define('B', ModItems.BEEHOUSE)
                .unlockedBy("has_beehouse", has(ModItems.BEEHOUSE)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.BEE_TOWER).pattern("PAP").pattern("PCP").pattern("PAP")
                .define('P', ModTags.BRONZE_PLATES).define('A', ModItems.APIARY).define('C', ModItems.BRONZE_CASING)
                .unlockedBy("has_apiary", has(ModItems.APIARY)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.GRAND_APIARY).pattern("PTP").pattern("CMC").pattern("PTP")
                .define('P', ModTags.STEEL_PLATES).define('T', ModItems.BEE_TOWER).define('C', ModItems.CIRCUIT).define('M', ModItems.MACHINE_CASING)
                .unlockedBy("has_bee_tower", has(ModItems.BEE_TOWER)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.WOODEN_FRAME).pattern("SSS").pattern("STS").pattern("SSS").define('S', Tags.Items.RODS_WOODEN).define('T', Tags.Items.STRINGS)
                .unlockedBy("has_comb", has(ModTags.COMBS)).save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.WAXED_FRAME).requires(ModItems.WOODEN_FRAME).requires(ModItems.BEESWAX, 2)
                .unlockedBy("has_frame", has(ModItems.WOODEN_FRAME)).save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.INSULATED_FRAME).requires(ModItems.WOODEN_FRAME).requires(ItemTags.WOOL).requires(ItemTags.WOOL).requires(ModItems.BEE_GLUE)
                .unlockedBy("has_frame", has(ModItems.WOODEN_FRAME)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ROYAL_FRAME).pattern("GJG").pattern("JFJ").pattern("GJG")
                .define('G', Tags.Items.INGOTS_GOLD).define('J', ModItems.ROYAL_JELLY).define('F', ModItems.WAXED_FRAME)
                .unlockedBy("has_jelly", has(ModItems.ROYAL_JELLY)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PRINTING_PRESS).pattern("IDI").pattern("LSL").pattern("PPP")
                .define('I', ModTags.IRON_PLATES).define('D', Tags.Items.DYES_BLACK).define('L', ItemTags.LOGS).define('S', ModBlocks.SHAFTS.get(KineticMaterial.WOOD)).define('P', ItemTags.PLANKS)
                .unlockedBy("has_shaft", has(ModBlocks.SHAFTS.get(KineticMaterial.WOOD))).save(output);
        new SingleItemRecipeBuilder(RecipeCategory.MISC, PrintingRecipe::new, Ingredient.of(Items.PAPER), ModItems.NEWSPAPER.get(), 1)
                .unlockedBy("has_paper", has(Items.PAPER)).save(output, RTTC.id("printing/newspaper"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CENTRIFUGE).pattern("PGP").pattern("GFG").pattern("PSP")
                .define('P', ItemTags.PLANKS).define('G', Tags.Items.GLASS_BLOCKS).define('F', ModItems.WOODEN_FRAME).define('S', ModBlocks.SHAFTS.get(KineticMaterial.WOOD))
                .unlockedBy("has_comb", has(ModTags.COMBS)).save(output);
        for (BeeBreed breed : BeeBreed.values()) {
            int count = breed == BeeBreed.GOLDEN ? 2 : 1;
            List<ProcessingRecipe.Extra> extras = new ArrayList<>(List.of(new ProcessingRecipe.Extra(ModItems.HONEY.toStack(count), 1)));
            switch (breed) {
                case FOREST -> extras.add(new ProcessingRecipe.Extra(ModItems.BEE_GLUE.toStack(), 0.5F));
                case DUNE -> extras.add(new ProcessingRecipe.Extra(ModItems.SALTPETRE.toStack(), 0.5F));
                case ORCHARD -> extras.add(new ProcessingRecipe.Extra(ModItems.POLLEN.toStack(), 0.5F));
                case DUSK -> extras.add(new ProcessingRecipe.Extra(new ItemStack(Items.GLOWSTONE_DUST), 0.5F));
                case ROYAL -> extras.add(new ProcessingRecipe.Extra(ModItems.ROYAL_JELLY.toStack(), 0.25F));
                case SMOKY -> extras.add(new ProcessingRecipe.Extra(new ItemStack(Items.COAL), 0.5F));
                case RUSTY -> extras.add(new ProcessingRecipe.Extra(new ItemStack(Items.RAW_IRON), 0.35F));
                case VERDIGRIS -> extras.add(new ProcessingRecipe.Extra(new ItemStack(Items.RAW_COPPER), 0.5F));
                case FROST -> extras.add(new ProcessingRecipe.Extra(new ItemStack(Items.QUARTZ), 0.4F));
                case EMBER -> extras.add(new ProcessingRecipe.Extra(new ItemStack(Items.REDSTONE), 0.75F));
                case GILDED -> extras.add(new ProcessingRecipe.Extra(new ItemStack(Items.RAW_GOLD), 0.2F));
                case CRYSTAL -> extras.add(new ProcessingRecipe.Extra(new ItemStack(Items.DIAMOND), 0.04F));
                case FALLOUT -> extras.add(new ProcessingRecipe.Extra(ModItems.RAW_URANIUM.toStack(), 0.1F));
                case VOID -> extras.add(new ProcessingRecipe.Extra(new ItemStack(Items.ENDER_PEARL), 0.1F));
                case MEADOW, GOLDEN -> {}
            }
            output.accept(RTTC.id("centrifuging/" + getItemName(breed.combs().getItem())), new CentrifugingRecipe(Ingredient.of(breed.combs().getItem()), ModItems.BEESWAX.toStack(count), extras), null);
        }
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, Items.HONEY_BOTTLE).requires(ModItems.HONEY, 3).requires(Items.GLASS_BOTTLE)
                .unlockedBy("has_honey", has(ModItems.HONEY)).save(output, RTTC.id("honey_bottle"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Items.GUNPOWDER, 3).requires(ModItems.SALTPETRE, 2).requires(ItemTags.COALS)
                .unlockedBy("has_saltpetre", has(ModItems.SALTPETRE)).save(output, RTTC.id("gunpowder"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Items.GUNPOWDER, 4).requires(ModItems.SALTPETRE).requires(ModItems.SULPHUR).requires(ItemTags.COALS)
                .unlockedBy("has_sulphur", has(ModItems.SULPHUR)).save(output, RTTC.id("gunpowder_from_sulphur"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.REDSTONE, Items.STICKY_PISTON).requires(Items.PISTON).requires(ModItems.BEE_GLUE)
                .unlockedBy("has_glue", has(ModItems.BEE_GLUE)).save(output, RTTC.id("sticky_piston"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.REDSTONE, ModItems.INSULATED_COPPER_CABLE, 6).requires(ModItems.COPPER_CABLE, 6).requires(ModItems.BEE_GLUE, 2)
                .unlockedBy("has_glue", has(ModItems.BEE_GLUE)).save(output, RTTC.id("insulated_copper_cable_from_bee_glue"));
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, Items.CANDLE, 2).pattern("S").pattern("W").define('S', Tags.Items.STRINGS).define('W', ModItems.BEESWAX)
                .unlockedBy("has_wax", has(ModItems.BEESWAX)).save(output, RTTC.id("candle"));
    }

    /** Twice what crafting gives, for everything that crafting grinds. */
    private static void milling(RecipeOutput output) {
        new SingleItemRecipeBuilder(RecipeCategory.MISC, MillingRecipe::new, Ingredient.of(ItemTags.LOGS), ModItems.TANNING_AGENT.get(), 1)
                .unlockedBy("has_log", has(ItemTags.LOGS)).save(output, RTTC.id("milling/logs"));
        milling(output, Items.BONE, Items.BONE_MEAL, 6);
        milling(output, Items.BLAZE_ROD, Items.BLAZE_POWDER, 4);
        milling(output, ModItems.FIRE_PEPPER.get(), Items.BLAZE_POWDER, 1);
        milling(output, Items.SUGAR_CANE, Items.SUGAR, 2);
        milling(output, Items.WHEAT, ModItems.FLOUR.get(), 1);
        milling(output, Items.COBBLESTONE, Items.GRAVEL, 1);
        milling(output, Items.BRICK, ModItems.BRICK_DUST.get(), 1);
        milling(output, Items.GRAVEL, Items.SAND, 1);
        milling(output, Items.DANDELION, Items.YELLOW_DYE, 2);
        milling(output, Items.SUNFLOWER, Items.YELLOW_DYE, 4);
        milling(output, Items.POPPY, Items.RED_DYE, 2);
        milling(output, Items.RED_TULIP, Items.RED_DYE, 2);
        milling(output, Items.BEETROOT, Items.RED_DYE, 2);
        milling(output, Items.ROSE_BUSH, Items.RED_DYE, 4);
        milling(output, Items.BLUE_ORCHID, Items.LIGHT_BLUE_DYE, 2);
        milling(output, Items.ALLIUM, Items.MAGENTA_DYE, 2);
        milling(output, Items.LILAC, Items.MAGENTA_DYE, 4);
        milling(output, Items.AZURE_BLUET, Items.LIGHT_GRAY_DYE, 2);
        milling(output, Items.OXEYE_DAISY, Items.LIGHT_GRAY_DYE, 2);
        milling(output, Items.WHITE_TULIP, Items.LIGHT_GRAY_DYE, 2);
        milling(output, Items.ORANGE_TULIP, Items.ORANGE_DYE, 2);
        milling(output, Items.TORCHFLOWER, Items.ORANGE_DYE, 2);
        milling(output, Items.PINK_TULIP, Items.PINK_DYE, 2);
        milling(output, Items.PINK_PETALS, Items.PINK_DYE, 2);
        milling(output, Items.PEONY, Items.PINK_DYE, 4);
        milling(output, Items.CORNFLOWER, Items.BLUE_DYE, 2);
        milling(output, Items.LILY_OF_THE_VALLEY, Items.WHITE_DYE, 2);
        milling(output, Items.WITHER_ROSE, Items.BLACK_DYE, 2);
        milling(output, Items.PITCHER_PLANT, Items.CYAN_DYE, 4);
    }

    private static void milling(RecipeOutput output, Item from, Item to, int count) {
        new SingleItemRecipeBuilder(RecipeCategory.MISC, MillingRecipe::new, Ingredient.of(from), to, count)
                .unlockedBy("has_input", has(from))
                .save(output, RTTC.id("milling/" + getItemName(from)));
    }

    private static void factory(RecipeOutput output) {
        Block checker = ModBlocks.SHEETS.get(0).block().get(), corrugated = ModBlocks.SHEETS.get(1).block().get(), rusty = ModBlocks.SHEETS.get(2).block().get();
        building(ModItems.VAULT_DOOR, 1).pattern("BPB").pattern("PDP").pattern("BGB").define('P', ModTags.STEEL_PLATES).define('B', ModBlocks.STEEL_BLOCK).define('D', ModItems.STEEL_DOOR)
                .define('G', ModBlocks.GEARBOXES.get(KineticMaterial.STEEL)).unlockedBy("has_steel", has(ModTags.STEEL_PLATES)).save(output);
        building(ModItems.STEEL_DOOR, 3).pattern("PP").pattern("PP").pattern("PP").define('P', ModTags.STEEL_PLATES).unlockedBy("has_steel", has(ModTags.STEEL_PLATES)).save(output);
        building(ModItems.STEEL_TRAPDOOR, 2).pattern("PPP").pattern("PPP").define('P', ModTags.STEEL_PLATES).unlockedBy("has_steel", has(ModTags.STEEL_PLATES)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModItems.KEYPAD).pattern("BBB").pattern("PCP").pattern(" R ")
                .define('B', Items.STONE_BUTTON).define('P', ModTags.STEEL_PLATES).define('C', ModItems.CIRCUIT).define('R', Tags.Items.DUSTS_REDSTONE)
                .unlockedBy("has_circuit", has(ModItems.CIRCUIT)).save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, ModItems.WRAPPING_PAPER, 4).requires(Items.PAPER, 4).requires(Tags.Items.STRINGS).requires(Tags.Items.DYES_RED)
                .unlockedBy("has_paper", has(Items.PAPER)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.PERISCOPE_TUBE, 6).pattern("P P").pattern("P P").pattern("P P").define('P', ModTags.IRON_PLATES).unlockedBy("has_plate", has(ModTags.IRON_PLATES)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.PERISCOPE).pattern(" G ").pattern("PTP").pattern(" G ").define('G', Tags.Items.GLASS_BLOCKS).define('P', ModTags.IRON_PLATES).define('T', ModItems.PERISCOPE_TUBE)
                .unlockedBy("has_tube", has(ModItems.PERISCOPE_TUBE)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.TELESCOPE).pattern("  G").pattern("BB ").pattern("SSS").define('G', Tags.Items.GLASS_BLOCKS).define('B', ModTags.BRONZE_PLATES).define('S', Tags.Items.RODS_WOODEN)
                .unlockedBy("has_bronze", has(ModTags.BRONZE_PLATES)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.ORRERY).pattern(" G ").pattern("BCB").pattern("SSS").define('G', Items.GLOWSTONE_DUST).define('B', ModTags.BRONZE_PLATES).define('C', Items.CLOCK)
                .define('S', ItemTags.WOODEN_SLABS).unlockedBy("has_clock", has(Items.CLOCK)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.DRAUGHTS_TABLE).pattern("RBW").pattern("PPP").pattern(" S ").define('R', Tags.Items.DYES_RED).define('B', Tags.Items.DYES_BLACK).define('W', Tags.Items.DYES_WHITE).define('P', ItemTags.PLANKS).define('S', Tags.Items.RODS_WOODEN)
                .unlockedBy("has_planks", has(ItemTags.PLANKS)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.POP_UP_TARGET, 3).pattern(" Y ").pattern("PPP").pattern("SRS").define('Y', Tags.Items.DYES_YELLOW).define('P', ItemTags.PLANKS).define('S', Tags.Items.RODS_WOODEN).define('R', Tags.Items.DUSTS_REDSTONE)
                .unlockedBy("has_redstone", has(Tags.Items.DUSTS_REDSTONE)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.GALLERY).pattern("RWR").pattern("PDP").pattern("PPP").define('R', Items.RED_WOOL).define('W', Items.WHITE_WOOL).define('P', ItemTags.PLANKS).define('D', Tags.Items.DUSTS_REDSTONE)
                .unlockedBy("has_duck", has(ModItems.POP_UP_TARGET)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.SAUNA_STOVE).pattern("CCC").pattern("N N").pattern("NNN").define('C', Items.COBBLESTONE).define('N', ModTags.IRON_PLATES)
                .unlockedBy("has_iron_plate", has(ModTags.IRON_PLATES)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.HOT_TUB, 4).pattern("P P").pattern("NPN").define('P', ModItems.TREATED_PLANKS).define('N', ModTags.IRON_PLATES)
                .unlockedBy("has_treated_planks", has(ModItems.TREATED_PLANKS)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.TOY_RAILS, 16).pattern("N N").pattern("SSS").define('N', Tags.Items.NUGGETS_IRON).define('S', Tags.Items.RODS_WOODEN)
                .unlockedBy("has_nugget", has(Tags.Items.NUGGETS_IRON)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.TOY_TRAIN).pattern("CR ").pattern("PPP").pattern("NNN").define('C', ItemTags.COALS).define('R', Tags.Items.DYES_RED).define('P', ItemTags.PLANKS).define('N', Tags.Items.NUGGETS_IRON)
                .unlockedBy("has_toy_rails", has(ModItems.TOY_RAILS)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModItems.RACE_POST, 2).pattern(" L ").pattern("BPW").pattern(" P ").define('L', Items.REDSTONE_LAMP).define('B', Tags.Items.DYES_BLACK).define('W', Tags.Items.DYES_WHITE).define('P', ModTags.IRON_PLATES)
                .unlockedBy("has_iron_plate", has(ModTags.IRON_PLATES)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.TOWER_BELL).pattern("TTT").pattern("BBB").pattern("BIB").define('T', ModBlocks.TREATED_PLANKS).define('B', ModTags.BRONZE_PLATES).define('I', Tags.Items.INGOTS_IRON)
                .unlockedBy("has_bronze", has(ModTags.BRONZE_PLATES)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.CUCKOO_CLOCK).pattern(" P ").pattern("PCP").pattern("IFI").define('P', ItemTags.PLANKS).define('C', Items.CLOCK).define('I', Tags.Items.NUGGETS_IRON).define('F', Tags.Items.FEATHERS)
                .unlockedBy("has_clock", has(Items.CLOCK)).save(output);
        building(ModItems.STATION_CLOCK, 3).pattern("PGP").pattern("GCG").pattern("PGP").define('P', ModTags.IRON_PLATES).define('G', Tags.Items.GLASS_PANES).define('C', Items.CLOCK)
                .unlockedBy("has_clock", has(Items.CLOCK)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, ModItems.TIN_CAN, 8).pattern("T T").pattern(" T ").define('T', ModTags.TIN_INGOTS).unlockedBy("has_tin", has(ModTags.TIN_INGOTS)).save(output);
        SpecialRecipeBuilder.special(CanningRecipe::new).save(output, RTTC.id("canning"));
        SpecialRecipeBuilder.special(BlueprintCopyingRecipe::new).save(output, RTTC.id("blueprint_copying"));
        building(ModBlocks.COPPER_SCAFFOLDING, 16).pattern("P P").pattern(" P ").pattern("P P").define('P', ModTags.COPPER_PLATES).unlockedBy("has_plate", has(ModTags.COPPER_PLATES)).save(output);
        building(ModBlocks.STEEL_BEAM, 16).pattern("PPP").pattern(" P ").pattern("PPP").define('P', ModTags.STEEL_PLATES).unlockedBy("has_steel", has(ModTags.STEEL_PLATES)).save(output);
        building(ModItems.CATWALK, 12).pattern("BBB").pattern("PPP").define('B', Items.IRON_BARS).define('P', ModTags.IRON_PLATES).unlockedBy("has_plate", has(ModTags.IRON_PLATES)).save(output);
        building(ModBlocks.DRAWBRIDGE, 6).pattern("PPP").pattern("III").pattern("CRC").define('P', ModBlocks.TREATED_PLANKS).define('I', ModTags.IRON_PLATES).define('C', Items.CHAIN).define('R', Tags.Items.DUSTS_REDSTONE)
                .unlockedBy("has_plate", has(ModTags.IRON_PLATES)).save(output);
        building(ModBlocks.SHUTTER, 6).pattern("CCC").pattern("CCC").pattern(" R ").define('C', corrugated).define('R', Tags.Items.DUSTS_REDSTONE).unlockedBy("has_sheet", has(corrugated)).save(output);
        building(ModBlocks.CHAIN_LINK_FENCE, 8).pattern("N N").pattern(" N ").pattern("N N").define('N', Tags.Items.NUGGETS_IRON).unlockedBy("has_nugget", has(Tags.Items.NUGGETS_IRON)).save(output);
        building(ModBlocks.FACTORY_WINDOW, 8).pattern("PGP").pattern("GGG").pattern("PGP").define('P', ModTags.STEEL_PLATES).define('G', Items.GLASS).unlockedBy("has_steel", has(ModTags.STEEL_PLATES)).save(output);
        building(checker, 8).pattern("PP").pattern("PP").define('P', ModTags.STEEL_PLATES).unlockedBy("has_steel", has(ModTags.STEEL_PLATES)).save(output);
        building(corrugated, 8).pattern("P P").pattern("P P").define('P', ModTags.IRON_PLATES).unlockedBy("has_plate", has(ModTags.IRON_PLATES)).save(output);
        building(rusty, 8).pattern("CCC").pattern("CWC").pattern("CCC").define('C', corrugated).define('W', Items.WATER_BUCKET).unlockedBy("has_sheet", has(corrugated)).save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, ModBlocks.HAZARD_BLOCK, 8).requires(ModTags.IRON_PLATES).requires(Tags.Items.DYES_YELLOW).requires(Tags.Items.DYES_BLACK)
                .unlockedBy("has_plate", has(ModTags.IRON_PLATES)).save(output);
        for (ModBlocks.Masonry stone : ModBlocks.MASONRY) {
            stairBuilder(stone.stairs(), Ingredient.of(stone.block())).unlockedBy("has_stone", has(stone.block())).save(output);
            slab(output, RecipeCategory.BUILDING_BLOCKS, stone.slab(), stone.block());
            wall(output, RecipeCategory.BUILDING_BLOCKS, stone.wall(), stone.block());
            cut(output, stone.block(), stone.stairs(), 1);
            cut(output, stone.block(), stone.slab(), 2);
            cut(output, stone.block(), stone.wall(), 1);
        }
        for (ModBlocks.Cut sheet : ModBlocks.SHEETS) {
            stairBuilder(sheet.stairs(), Ingredient.of(sheet.block())).unlockedBy("has_sheet", has(sheet.block())).save(output);
            slab(output, RecipeCategory.BUILDING_BLOCKS, sheet.slab(), sheet.block());
            cut(output, sheet.block(), sheet.stairs(), 1);
            cut(output, sheet.block(), sheet.slab(), 2);
        }
    }

    private static ShapedRecipeBuilder building(ItemLike result, int count) {
        return ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, result, count);
    }

    private static void cut(RecipeOutput output, ItemLike from, ItemLike to, int count) {
        SingleItemRecipeBuilder.stonecutting(Ingredient.of(from), RecipeCategory.BUILDING_BLOCKS, to, count).unlockedBy("has_block", has(from))
                .save(output, RTTC.id(getItemName(to) + "_stonecutting"));
    }
}
