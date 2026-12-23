package io.github.nishiki001.rttc.content.bees;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.nishiki001.rttc.kinetic.ProcessingRecipe;
import io.github.nishiki001.rttc.registry.ModRecipes;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;

/** What the centrifuge does. */
public class CentrifugingRecipe extends ProcessingRecipe {
    private final List<Extra> extras;

    public CentrifugingRecipe(Ingredient ingredient, ItemStack result, List<Extra> extras) {
        super(ModRecipes.CENTRIFUGING.get(), ModRecipes.CENTRIFUGING_SERIALIZER.get(), "", ingredient, result);
        this.extras = extras;
    }

    @Override
    public List<Extra> extras() {
        return this.extras;
    }

    public static final class Serializer implements RecipeSerializer<CentrifugingRecipe> {
        private static final Codec<Extra> EXTRA = RecordCodecBuilder.create(i -> i.group(
                ItemStack.STRICT_CODEC.fieldOf("item").forGetter(Extra::stack),
                Codec.floatRange(0, 1).optionalFieldOf("chance", 1F).forGetter(Extra::chance)).apply(i, Extra::new));
        private static final MapCodec<CentrifugingRecipe> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(recipe -> recipe.ingredient),
                ItemStack.STRICT_CODEC.fieldOf("result").forGetter(recipe -> recipe.result),
                EXTRA.listOf(0, CentrifugeBlockEntity.OUTPUTS - 1).optionalFieldOf("extras", List.of()).forGetter(CentrifugingRecipe::extras)).apply(i, CentrifugingRecipe::new));
        private static final StreamCodec<RegistryFriendlyByteBuf, Extra> EXTRA_STREAM = StreamCodec.composite(ItemStack.STREAM_CODEC, Extra::stack, ByteBufCodecs.FLOAT, Extra::chance, Extra::new);
        private static final StreamCodec<RegistryFriendlyByteBuf, CentrifugingRecipe> STREAM_CODEC = StreamCodec.composite(
                Ingredient.CONTENTS_STREAM_CODEC, recipe -> recipe.ingredient, ItemStack.STREAM_CODEC, recipe -> recipe.result,
                EXTRA_STREAM.apply(ByteBufCodecs.list()), CentrifugingRecipe::extras, CentrifugingRecipe::new);

        @Override
        public MapCodec<CentrifugingRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, CentrifugingRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
