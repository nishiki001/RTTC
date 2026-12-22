package io.github.nishiki001.rttc.content.steel;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.nishiki001.rttc.registry.ModRecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/** What one item becomes in the {@link CokeOvenBlock coke oven}, and how much creosote, in mB, runs out of it. */
public record CokingRecipe(Ingredient ingredient, ItemStack result, int creosote) implements Recipe<SingleRecipeInput> {
    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return this.ingredient.test(input.item());
    }

    @Override
    public ItemStack assemble(SingleRecipeInput input, HolderLookup.Provider registries) {
        return this.result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return this.result;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return NonNullList.of(Ingredient.EMPTY, this.ingredient);
    }

    /** Keeps it out of the recipe book, which has no page for it. */
    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.COKING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.COKING.get();
    }

    public static final class Serializer implements RecipeSerializer<CokingRecipe> {
        private static final MapCodec<CokingRecipe> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(CokingRecipe::ingredient),
                ItemStack.STRICT_CODEC.fieldOf("result").forGetter(CokingRecipe::result),
                Codec.intRange(0, CokeOvenBlockEntity.CAPACITY).optionalFieldOf("creosote", 0).forGetter(CokingRecipe::creosote)).apply(i, CokingRecipe::new));
        private static final StreamCodec<RegistryFriendlyByteBuf, CokingRecipe> STREAM_CODEC = StreamCodec.composite(
                Ingredient.CONTENTS_STREAM_CODEC, CokingRecipe::ingredient, ItemStack.STREAM_CODEC, CokingRecipe::result,
                ByteBufCodecs.VAR_INT, CokingRecipe::creosote, CokingRecipe::new);

        @Override
        public MapCodec<CokingRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, CokingRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
