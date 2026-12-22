package io.github.nishiki001.rttc.content.kinetic;

import io.github.nishiki001.rttc.kinetic.ProcessingRecipe;
import io.github.nishiki001.rttc.registry.ModRecipes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

/** What the saw does. */
public class SawingRecipe extends ProcessingRecipe {
    public SawingRecipe(String group, Ingredient ingredient, ItemStack result) {
        super(ModRecipes.SAWING.get(), ModRecipes.SAWING_SERIALIZER.get(), group, ingredient, result);
    }
}
