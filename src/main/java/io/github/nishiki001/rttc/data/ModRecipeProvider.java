package io.github.nishiki001.rttc.data;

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
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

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
    }
}
