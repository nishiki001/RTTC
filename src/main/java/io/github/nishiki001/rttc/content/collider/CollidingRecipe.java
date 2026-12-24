package io.github.nishiki001.rttc.content.collider;

import io.github.nishiki001.rttc.kinetic.ProcessingRecipe;
import io.github.nishiki001.rttc.registry.ModRecipes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

/** What becomes of something in the particle collider. */
public class CollidingRecipe extends ProcessingRecipe {
    public CollidingRecipe(String group, Ingredient ingredient, ItemStack result) {
        super(ModRecipes.COLLIDING.get(), ModRecipes.COLLIDING_SERIALIZER.get(), group, ingredient, result);
    }
}
