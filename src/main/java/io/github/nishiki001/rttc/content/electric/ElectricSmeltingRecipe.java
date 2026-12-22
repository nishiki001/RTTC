package io.github.nishiki001.rttc.content.electric;

import io.github.nishiki001.rttc.kinetic.ProcessingRecipe;
import io.github.nishiki001.rttc.registry.ModRecipes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

public class ElectricSmeltingRecipe extends ProcessingRecipe {
    public ElectricSmeltingRecipe(String group, Ingredient ingredient, ItemStack result) {
        super(ModRecipes.ELECTRIC_SMELTING.get(), ModRecipes.ELECTRIC_SMELTING_SERIALIZER.get(), group, ingredient, result);
    }
}
