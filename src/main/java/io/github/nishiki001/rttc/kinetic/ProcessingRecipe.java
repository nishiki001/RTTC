package io.github.nishiki001.rttc.kinetic;

import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleItemRecipe;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/** What a {@link ProcessorBlock} does: one kind of item in, one out. Each machine has its own subclass and recipe type. */
public abstract class ProcessingRecipe extends SingleItemRecipe {
    protected ProcessingRecipe(RecipeType<?> type, RecipeSerializer<?> serializer, String group, Ingredient ingredient, ItemStack result) {
        super(type, serializer, group, ingredient, result);
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return this.ingredient.test(input.item());
    }

    /** Something that comes out besides the result, with a chance from 0 to 1. Each has a slot of its own. */
    public record Extra(ItemStack stack, float chance) {}

    public List<Extra> extras() {
        return List.of();
    }

    /** How many of the item it takes. */
    public int inputCount() {
        return 1;
    }

    /** Keeps it out of the recipe book, which has no page for it. */
    @Override
    public boolean isSpecial() {
        return true;
    }
}
