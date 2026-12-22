package io.github.nishiki001.rttc.content.steam;

import io.github.nishiki001.rttc.kinetic.ProcessingRecipe;
import io.github.nishiki001.rttc.registry.ModRecipes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

/** What the trip hammer makes of {@link #INPUTS} ingots. */
public class HammeringRecipe extends ProcessingRecipe {
    public static final int INPUTS = 3;

    public HammeringRecipe(String group, Ingredient ingredient, ItemStack result) {
        super(ModRecipes.HAMMERING.get(), ModRecipes.HAMMERING_SERIALIZER.get(), group, ingredient, result);
    }

    @Override
    public int inputCount() {
        return INPUTS;
    }
}
