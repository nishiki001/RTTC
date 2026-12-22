package io.github.nishiki001.rttc.content.kinetic;

import io.github.nishiki001.rttc.kinetic.ProcessingRecipe;
import io.github.nishiki001.rttc.registry.ModRecipes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

/** What the millstone does. */
public class MillingRecipe extends ProcessingRecipe {
    public MillingRecipe(String group, Ingredient ingredient, ItemStack result) {
        super(ModRecipes.MILLING.get(), ModRecipes.MILLING_SERIALIZER.get(), group, ingredient, result);
    }
}
