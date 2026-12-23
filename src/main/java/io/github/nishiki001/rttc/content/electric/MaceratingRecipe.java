package io.github.nishiki001.rttc.content.electric;

import io.github.nishiki001.rttc.kinetic.ProcessingRecipe;
import io.github.nishiki001.rttc.registry.ModRecipes;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

public class MaceratingRecipe extends ProcessingRecipe {
    public MaceratingRecipe(Ingredient ingredient, ItemStack result, List<Extra> extras) {
        super(ModRecipes.MACERATING.get(), ModRecipes.MACERATING_SERIALIZER.get(), ingredient, result, extras);
    }
}
