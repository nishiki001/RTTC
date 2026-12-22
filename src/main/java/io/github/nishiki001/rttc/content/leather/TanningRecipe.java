package io.github.nishiki001.rttc.content.leather;

import io.github.nishiki001.rttc.kinetic.ProcessingRecipe;
import io.github.nishiki001.rttc.registry.ModRecipes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

/** What becomes of one item in the {@link AgitatedVatBlockEntity agitated vat}; water and tanning agent are the same for all. */
public class TanningRecipe extends ProcessingRecipe {
    public TanningRecipe(String group, Ingredient ingredient, ItemStack result) {
        super(ModRecipes.TANNING.get(), ModRecipes.TANNING_SERIALIZER.get(), group, ingredient, result);
    }
}
