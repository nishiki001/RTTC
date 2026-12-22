package io.github.nishiki001.rttc.content.steam;

import io.github.nishiki001.rttc.kinetic.ProcessingRecipe;
import io.github.nishiki001.rttc.registry.ModRecipes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

/** What the stamp mill makes of {@link #INPUTS} raw ores. */
public class StampingRecipe extends ProcessingRecipe {
    public static final int INPUTS = 2;

    public StampingRecipe(String group, Ingredient ingredient, ItemStack result) {
        super(ModRecipes.STAMPING.get(), ModRecipes.STAMPING_SERIALIZER.get(), group, ingredient, result);
    }

    @Override
    public int inputCount() {
        return INPUTS;
    }
}
