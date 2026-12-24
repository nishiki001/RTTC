package io.github.nishiki001.rttc.content.news;

import io.github.nishiki001.rttc.kinetic.ProcessingRecipe;
import io.github.nishiki001.rttc.registry.ModRecipes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

/** What a printing press does. Newspapers get the news of the day in there, see {@link News}. */
public class PrintingRecipe extends ProcessingRecipe {
    public PrintingRecipe(String group, Ingredient ingredient, ItemStack result) {
        super(ModRecipes.PRINTING.get(), ModRecipes.PRINTING_SERIALIZER.get(), group, ingredient, result);
    }
}
