package io.github.nishiki001.rttc.content.bees;

import io.github.nishiki001.rttc.kinetic.ProcessingRecipe;
import io.github.nishiki001.rttc.registry.ModRecipes;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

/** What the centrifuge does. */
public class CentrifugingRecipe extends ProcessingRecipe {
    public CentrifugingRecipe(Ingredient ingredient, ItemStack result, List<Extra> extras) {
        super(ModRecipes.CENTRIFUGING.get(), ModRecipes.CENTRIFUGING_SERIALIZER.get(), ingredient, result, extras);
    }
}
