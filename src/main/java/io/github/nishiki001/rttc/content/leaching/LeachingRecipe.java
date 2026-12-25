package io.github.nishiki001.rttc.content.leaching;

import io.github.nishiki001.rttc.kinetic.ProcessingRecipe;
import io.github.nishiki001.rttc.registry.ModRecipes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

/** What a leaching plant gets out of one raw ore. */
public class LeachingRecipe extends ProcessingRecipe {
    public LeachingRecipe(String group, Ingredient ingredient, ItemStack result) {
        super(ModRecipes.LEACHING.get(), ModRecipes.LEACHING_SERIALIZER.get(), group, ingredient, result);
    }
}
