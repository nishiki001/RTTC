package io.github.nishiki001.rttc.content.electric;

import io.github.nishiki001.rttc.kinetic.ProcessingRecipe;
import io.github.nishiki001.rttc.registry.ModRecipes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;

public class ElectricSmeltingRecipe extends ProcessingRecipe {
    public ElectricSmeltingRecipe(String group, Ingredient ingredient, ItemStack result) {
        super(ModRecipes.ELECTRIC_SMELTING.get(), ModRecipes.ELECTRIC_SMELTING_SERIALIZER.get(), group, ingredient, result);
    }

    /** What an electric furnace makes of all of this, or the same again if that is nothing. */
    public static ItemStack smelt(ServerLevel level, ItemStack stack) {
        SingleRecipeInput input = new SingleRecipeInput(stack);
        ItemStack made = level.getRecipeManager().getRecipeFor(ModRecipes.ELECTRIC_SMELTING.get(), input, level).map(r -> r.value().assemble(input, level.registryAccess()))
                .or(() -> level.getRecipeManager().getRecipeFor(RecipeType.SMELTING, input, level).map(r -> r.value().assemble(input, level.registryAccess()))).orElse(ItemStack.EMPTY);
        return made.isEmpty() ? stack : made.copyWithCount(made.getCount() * stack.getCount());
    }
}
