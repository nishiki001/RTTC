package io.github.nishiki001.rttc.content.saucer;

import io.github.nishiki001.rttc.kinetic.ProcessingRecipe;
import io.github.nishiki001.rttc.registry.ModRecipes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

/** What the visitors give for something. */
public class TradingRecipe extends ProcessingRecipe {
    public TradingRecipe(String group, Ingredient ingredient, ItemStack result) {
        super(ModRecipes.TRADING.get(), ModRecipes.TRADING_SERIALIZER.get(), group, ingredient, result);
    }
}
