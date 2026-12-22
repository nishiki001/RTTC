package io.github.nishiki001.rttc.content.kinetic;

import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModRecipes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.SingleItemRecipe;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/** What the saw does. */
public class SawingRecipe extends SingleItemRecipe {
    public SawingRecipe(String group, Ingredient ingredient, ItemStack result) {
        super(ModRecipes.SAWING.get(), ModRecipes.SAWING_SERIALIZER.get(), group, ingredient, result);
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return this.ingredient.test(input.item());
    }

    /** Keeps it out of the recipe book, which has no page for it. */
    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public ItemStack getToastSymbol() {
        return new ItemStack(ModBlocks.SAW.get());
    }
}
