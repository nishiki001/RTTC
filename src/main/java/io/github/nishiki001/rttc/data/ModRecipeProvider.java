package io.github.nishiki001.rttc.data;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.kinetic.SawingRecipe;
import io.github.nishiki001.rttc.kinetic.KineticMaterial;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.data.recipes.SingleItemRecipeBuilder;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.Tags;

/** RTTC recipes. Disabled vanilla recipes are hand-written neoforge:false overrides in src/main/resources. */
public class ModRecipeProvider extends RecipeProvider {
    public ModRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void buildRecipes(RecipeOutput output) {
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.FLINT_PICKAXE.get())
                .pattern("FFF").pattern(" S ").pattern(" S ")
                .define('F', Items.FLINT).define('S', Items.STICK)
                .unlockedBy("has_flint", has(Items.FLINT))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.FLINT_AXE.get())
                .pattern("FF").pattern("FS").pattern(" S")
                .define('F', Items.FLINT).define('S', Items.STICK)
                .unlockedBy("has_flint", has(Items.FLINT))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.FLINT_SHOVEL.get())
                .pattern("F").pattern("S").pattern("S")
                .define('F', Items.FLINT).define('S', Items.STICK)
                .unlockedBy("has_flint", has(Items.FLINT))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.FLINT_HOE.get())
                .pattern("FF").pattern(" S").pattern(" S")
                .define('F', Items.FLINT).define('S', Items.STICK)
                .unlockedBy("has_flint", has(Items.FLINT))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.FLINT_SWORD.get())
                .pattern("F").pattern("F").pattern("S")
                .define('F', Items.FLINT).define('S', Items.STICK)
                .unlockedBy("has_flint", has(Items.FLINT))
                .save(output);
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
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.SAW.get())
                .pattern(" I ").pattern("III").pattern("PSP")
                .define('I', Tags.Items.INGOTS_IRON).define('P', ItemTags.PLANKS).define('S', woodenShaft)
                .unlockedBy("has_shaft", has(woodenShaft))
                .save(output);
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
    }

    /** By hand it is 4 planks, or 2 for bamboo. */
    private static void sawing(RecipeOutput output, TagKey<Item> logs, Item planks, int count) {
        new SingleItemRecipeBuilder(RecipeCategory.BUILDING_BLOCKS, SawingRecipe::new, Ingredient.of(logs), planks, count)
                .unlockedBy("has_log", has(logs))
                .save(output, RTTC.id("sawing/" + getItemName(planks)));
    }
}
