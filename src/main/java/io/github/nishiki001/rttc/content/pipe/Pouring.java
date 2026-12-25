package io.github.nishiki001.rttc.content.pipe;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

/** What a bucket of something makes of 8 items: every crafting recipe with a full bucket and 8 times the same around it. Nobody has to write those down twice. */
public final class Pouring {
    public static final int ITEMS = 8;
    private static final int GRID = ITEMS + 1;
    /** A reload makes new managers. */
    private static final Map<RecipeManager, Pouring> KNOWN = Collections.synchronizedMap(new WeakHashMap<>());

    private final Map<Item, Map<Fluid, ItemStack>> results = new HashMap<>();

    private Pouring(ServerLevel level) {
        for (RecipeHolder<CraftingRecipe> holder : level.getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING)) {
            NonNullList<Ingredient> ingredients = holder.value().getIngredients();
            if (ingredients.size() == GRID && !holder.value().isSpecial()) {
                add(ingredients, holder.value().getResultItem(level.registryAccess()));
            }
        }
    }

    private void add(NonNullList<Ingredient> ingredients, ItemStack result) {
        Ingredient same = null;
        Fluid fluid = Fluids.EMPTY;
        for (Ingredient ingredient : ingredients) {
            if (fluid == Fluids.EMPTY && ingredient.getItems().length == 1 && ingredient.getItems()[0].getItem() instanceof BucketItem bucket && bucket.content != Fluids.EMPTY) {
                fluid = bucket.content;
            } else if (same == null) {
                same = ingredient;
            } else if (!same.equals(ingredient)) {
                return;
            }
        }
        if (fluid != Fluids.EMPTY && same != null && !result.isEmpty()) {
            for (ItemStack item : same.getItems()) {
                this.results.computeIfAbsent(item.getItem(), i -> new HashMap<>()).putIfAbsent(fluid, result);
            }
        }
    }

    static Pouring of(ServerLevel level) {
        return KNOWN.computeIfAbsent(level.getRecipeManager(), manager -> new Pouring(level));
    }

    /** Whether there is a fluid that makes something of it. */
    boolean takes(ItemStack stack) {
        return this.results.containsKey(stack.getItem());
    }

    /** Or an empty stack. */
    ItemStack result(ItemStack stack, Fluid fluid) {
        return this.results.getOrDefault(stack.getItem(), Map.of()).getOrDefault(fluid, ItemStack.EMPTY);
    }
}
