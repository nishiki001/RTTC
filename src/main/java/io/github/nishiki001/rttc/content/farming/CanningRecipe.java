package io.github.nishiki001.rttc.content.farming;

import io.github.nishiki001.rttc.registry.ModItems;
import io.github.nishiki001.rttc.registry.ModRecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

/** Any food, and a can for every two drumsticks that it is worth. Nothing that comes in a bowl or does something to whoever eats it. */
public class CanningRecipe extends CustomRecipe {
    /** What a can holds, as hunger points. */
    public static final int NUTRITION = 4;

    public CanningRecipe(CraftingBookCategory category) {
        super(category);
    }

    /** How many full cans it makes, or 0 if it doesn't fit. */
    private static int cans(CraftingInput input) {
        int cans = 0, nutrition = 0;
        for (ItemStack stack : input.items()) {
            if (stack.is(ModItems.TIN_CAN)) {
                cans++;
            } else if (!stack.isEmpty()) {
                FoodProperties food = stack.get(DataComponents.FOOD);
                if (food == null || food.usingConvertsTo().isPresent() || !food.effects().isEmpty() || stack.hasCraftingRemainingItem() || stack.getUseAnimation() != UseAnim.EAT) {
                    return 0;
                }
                nutrition += food.nutrition();
            }
        }
        return nutrition / NUTRITION == cans ? cans : 0;
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return cans(input) > 0;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        return ModItems.CANNED_FOOD.toStack(cans(input));
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.CANNING_SERIALIZER.get();
    }
}
