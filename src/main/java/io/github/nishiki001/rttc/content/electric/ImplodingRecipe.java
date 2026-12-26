package io.github.nishiki001.rttc.content.electric;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.nishiki001.rttc.kinetic.ProcessingRecipe;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModRecipes;
import java.util.List;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;

/** What the {@link ImplosionCompressorBlockEntity implosion compressor} presses out of so many of one item, with so much Industrial TNT. */
public class ImplodingRecipe extends ProcessingRecipe {
    private final int count, tnt;

    public ImplodingRecipe(Ingredient ingredient, int count, int tnt, ItemStack result) {
        super(ModRecipes.IMPLODING.get(), ModRecipes.IMPLODING_SERIALIZER.get(), ingredient, result, List.of());
        this.count = count;
        this.tnt = tnt;
    }

    @Override
    public int inputCount() {
        return this.count;
    }

    @Override
    public ItemStack usedUp() {
        return new ItemStack(ModBlocks.INDUSTRIAL_TNT.get(), this.tnt);
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return NonNullList.of(Ingredient.EMPTY, this.ingredient, Ingredient.of(ModBlocks.INDUSTRIAL_TNT));
    }

    private static Ingredient ingredient(ImplodingRecipe recipe) {
        return recipe.ingredient;
    }

    private static ItemStack result(ImplodingRecipe recipe) {
        return recipe.result;
    }

    public static final class Serializer implements RecipeSerializer<ImplodingRecipe> {
        private static final Codec<Integer> AMOUNT = Codec.intRange(1, Item.DEFAULT_MAX_STACK_SIZE);
        private static final MapCodec<ImplodingRecipe> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(ImplodingRecipe::ingredient), AMOUNT.optionalFieldOf("count", 1).forGetter(r -> r.count),
                AMOUNT.optionalFieldOf("tnt", 1).forGetter(r -> r.tnt), ItemStack.STRICT_CODEC.fieldOf("result").forGetter(ImplodingRecipe::result)).apply(i, ImplodingRecipe::new));
        private static final StreamCodec<RegistryFriendlyByteBuf, ImplodingRecipe> STREAM_CODEC = StreamCodec.composite(Ingredient.CONTENTS_STREAM_CODEC, ImplodingRecipe::ingredient,
                ByteBufCodecs.VAR_INT, r -> r.count, ByteBufCodecs.VAR_INT, r -> r.tnt, ItemStack.STREAM_CODEC, ImplodingRecipe::result, ImplodingRecipe::new);

        @Override
        public MapCodec<ImplodingRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, ImplodingRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
