package io.github.nishiki001.rttc.content.builder;

import io.github.nishiki001.rttc.registry.ModDataComponents;
import io.github.nishiki001.rttc.registry.ModItems;
import io.github.nishiki001.rttc.registry.ModRecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

/** One written blueprint and any number of blank ones, as with vanilla's books: the original stays. */
public class BlueprintCopyingRecipe extends CustomRecipe {
    public BlueprintCopyingRecipe(CraftingBookCategory category) {
        super(category);
    }

    private static boolean isWritten(ItemStack stack) {
        return stack.has(ModDataComponents.BLUEPRINT);
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return input.ingredientCount() > 1 && input.items().stream().allMatch(stack -> stack.isEmpty() || stack.is(ModItems.BLUEPRINT))
                && input.items().stream().filter(BlueprintCopyingRecipe::isWritten).count() == 1;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        return input.items().stream().filter(BlueprintCopyingRecipe::isWritten).findFirst().map(written -> written.copyWithCount(input.ingredientCount() - 1)).orElse(ItemStack.EMPTY);
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        NonNullList<ItemStack> left = NonNullList.withSize(input.size(), ItemStack.EMPTY);
        for (int i = 0; i < left.size(); i++) {
            if (isWritten(input.getItem(i))) {
                left.set(i, input.getItem(i).copyWithCount(1));
            }
        }
        return left;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.BLUEPRINT_COPYING_SERIALIZER.get();
    }
}
