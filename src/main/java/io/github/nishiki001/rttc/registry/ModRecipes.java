package io.github.nishiki001.rttc.registry;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.kinetic.SawingRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleItemRecipe;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Recipe types of our machines, with their serializers. */
public final class ModRecipes {
    public static final DeferredHolder<RecipeType<?>, RecipeType<SawingRecipe>> SAWING =
            ModRegistries.RECIPE_TYPES.register("sawing", () -> RecipeType.simple(RTTC.id("sawing")));
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<SawingRecipe>> SAWING_SERIALIZER =
            ModRegistries.RECIPE_SERIALIZERS.register("sawing", () -> new Serializer<>(SawingRecipe::new));

    /** Vanilla's, whose constructor is protected. */
    private static final class Serializer<T extends SingleItemRecipe> extends SingleItemRecipe.Serializer<T> {
        Serializer(SingleItemRecipe.Factory<T> factory) {
            super(factory);
        }
    }

    private ModRecipes() {}

    static void init() {}
}
