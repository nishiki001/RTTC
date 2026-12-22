package io.github.nishiki001.rttc.content.bronze;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.nishiki001.rttc.registry.ModRecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

/** Two metals that melt together in the {@link CrucibleBlock crucible}, in either order. */
public record AlloyingRecipe(SizedIngredient first, SizedIngredient second, ItemStack result) implements Recipe<AlloyingRecipe.Input> {
    public record Input(ItemStack first, ItemStack second) implements RecipeInput {
        @Override
        public ItemStack getItem(int index) {
            return index == 0 ? this.first : this.second;
        }

        @Override
        public int size() {
            return 2;
        }
    }

    /** Whether it may go into this input slot (0 or 1). It must go with what the other one holds, or a hopper would fill both with copper. */
    public static boolean accepts(Level level, Container inputs, int slot, ItemStack stack) {
        ItemStack other = inputs.getItem(1 - slot);
        return level.getRecipeManager().getAllRecipesFor(ModRecipes.ALLOYING.get()).stream()
                .anyMatch(r -> goTogether(r.value().first, stack, r.value().second, other) || goTogether(r.value().second, stack, r.value().first, other));
    }

    private static boolean goTogether(SizedIngredient one, ItemStack stack, SizedIngredient two, ItemStack other) {
        return one.ingredient().test(stack) && (other.isEmpty() || two.ingredient().test(other));
    }

    @Override
    public boolean matches(Input input, Level level) {
        return inOrder(input) || this.first.test(input.second) && this.second.test(input.first);
    }

    private boolean inOrder(Input input) {
        return this.first.test(input.first) && this.second.test(input.second);
    }

    /** Takes what it needs out of a matching input. */
    void take(Input input) {
        boolean inOrder = inOrder(input);
        input.first.shrink(inOrder ? this.first.count() : this.second.count());
        input.second.shrink(inOrder ? this.second.count() : this.first.count());
    }

    /** As many as went in: what a hotter fire makes of it. */
    ItemStack refined() {
        return this.result.copyWithCount(this.first.count() + this.second.count());
    }

    @Override
    public ItemStack assemble(Input input, HolderLookup.Provider registries) {
        return this.result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return this.result;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return NonNullList.of(Ingredient.EMPTY, this.first.ingredient(), this.second.ingredient());
    }

    /** Keeps it out of the recipe book, which has no page for it. */
    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.ALLOYING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.ALLOYING.get();
    }

    public static final class Serializer implements RecipeSerializer<AlloyingRecipe> {
        private static final MapCodec<AlloyingRecipe> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                SizedIngredient.FLAT_CODEC.fieldOf("first").forGetter(AlloyingRecipe::first),
                SizedIngredient.FLAT_CODEC.fieldOf("second").forGetter(AlloyingRecipe::second),
                ItemStack.STRICT_CODEC.fieldOf("result").forGetter(AlloyingRecipe::result)).apply(i, AlloyingRecipe::new));
        private static final StreamCodec<RegistryFriendlyByteBuf, AlloyingRecipe> STREAM_CODEC = StreamCodec.composite(
                SizedIngredient.STREAM_CODEC, AlloyingRecipe::first, SizedIngredient.STREAM_CODEC, AlloyingRecipe::second,
                ItemStack.STREAM_CODEC, AlloyingRecipe::result, AlloyingRecipe::new);

        @Override
        public MapCodec<AlloyingRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, AlloyingRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
