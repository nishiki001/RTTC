package io.github.nishiki001.rttc.content.electric;

import io.github.nishiki001.rttc.kinetic.ProcessingRecipe;
import io.github.nishiki001.rttc.registry.ModRecipes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

public class PressingRecipe extends ProcessingRecipe {
    public PressingRecipe(String group, Ingredient ingredient, ItemStack result) {
        super(ModRecipes.PRESSING.get(), ModRecipes.PRESSING_SERIALIZER.get(), group, ingredient, result);
    }
}
