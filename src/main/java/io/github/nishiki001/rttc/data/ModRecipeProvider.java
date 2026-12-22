package io.github.nishiki001.rttc.data;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.world.item.Items;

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
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.BLOOMERY.get())
                .pattern("BBB").pattern("BCB").pattern("BBB")
                .define('B', Items.BRICK).define('C', Items.CHARCOAL)
                .unlockedBy("has_brick", has(Items.BRICK))
                .save(output);
        // vanilla's recipe needs an ingot, but lighting the bloomery is how you get the first one
        ShapelessRecipeBuilder.shapeless(RecipeCategory.TOOLS, Items.FLINT_AND_STEEL)
                .requires(Items.RAW_IRON).requires(Items.FLINT)
                .unlockedBy("has_raw_iron", has(Items.RAW_IRON))
                .save(output, RTTC.id("flint_and_steel_from_raw_iron"));
    }
}
