package io.github.nishiki001.rttc.content.electric;

import io.github.nishiki001.rttc.kinetic.ProcessingRecipe;
import io.github.nishiki001.rttc.registry.ModRecipes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

/** Out of nothing but electricity. The ingredient is only looked at. */
public class CopyingRecipe extends ProcessingRecipe {
    public CopyingRecipe(String group, Ingredient ingredient, ItemStack result) {
        super(ModRecipes.COPYING.get(), ModRecipes.COPYING_SERIALIZER.get(), group, ingredient, result);
    }

    @Override
    public int inputCount() {
        return 0;
    }
}
