package io.github.nishiki001.rttc.content.electric;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.nishiki001.rttc.kinetic.ProcessingRecipe;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModRecipes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.neoforge.fluids.FluidStack;

/** What the {@link ElectrolyzerBlockEntity electrolyzer} splits, and how much oxygen, in mB, comes out of it. */
public class ElectrolyzingRecipe extends ProcessingRecipe {
    private final int oxygen;

    public ElectrolyzingRecipe(Ingredient ingredient, ItemStack result, int oxygen) {
        super(ModRecipes.ELECTROLYZING.get(), ModRecipes.ELECTROLYZING_SERIALIZER.get(), "", ingredient, result);
        this.oxygen = oxygen;
    }

    /** In mB. */
    public int oxygen() {
        return this.oxygen;
    }

    @Override
    public FluidStack fluid() {
        return this.oxygen > 0 ? new FluidStack(ModFluids.OXYGEN, this.oxygen) : FluidStack.EMPTY;
    }

    private static Ingredient ingredient(ElectrolyzingRecipe recipe) {
        return recipe.ingredient;
    }

    private static ItemStack result(ElectrolyzingRecipe recipe) {
        return recipe.result;
    }

    public static final class Serializer implements RecipeSerializer<ElectrolyzingRecipe> {
        private static final MapCodec<ElectrolyzingRecipe> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(ElectrolyzingRecipe::ingredient),
                ItemStack.STRICT_CODEC.fieldOf("result").forGetter(ElectrolyzingRecipe::result),
                Codec.intRange(0, ElectrolyzerBlockEntity.CAPACITY).optionalFieldOf("oxygen", 0).forGetter(ElectrolyzingRecipe::oxygen))
                .apply(i, ElectrolyzingRecipe::new));
        private static final StreamCodec<RegistryFriendlyByteBuf, ElectrolyzingRecipe> STREAM_CODEC = StreamCodec.composite(
                Ingredient.CONTENTS_STREAM_CODEC, ElectrolyzingRecipe::ingredient,
                ItemStack.STREAM_CODEC, ElectrolyzingRecipe::result,
                ByteBufCodecs.VAR_INT, ElectrolyzingRecipe::oxygen,
                ElectrolyzingRecipe::new);

        @Override
        public MapCodec<ElectrolyzingRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, ElectrolyzingRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
