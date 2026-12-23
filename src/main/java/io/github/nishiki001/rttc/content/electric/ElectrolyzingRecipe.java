package io.github.nishiki001.rttc.content.electric;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.nishiki001.rttc.kinetic.ProcessingRecipe;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModRecipes;
import java.util.List;
import java.util.Optional;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;

/** What the {@link ElectrolyzerBlockEntity electrolyzer} splits: either an item or a fluid, into items, extras and/or oxygen (in mB). */
public class ElectrolyzingRecipe extends ProcessingRecipe {
    private final FluidStack fluidInput;
    private final int oxygen;

    public ElectrolyzingRecipe(Ingredient ingredient, FluidStack fluidInput, ItemStack result, List<Extra> extras, int oxygen) {
        super(ModRecipes.ELECTROLYZING.get(), ModRecipes.ELECTROLYZING_SERIALIZER.get(), ingredient, result.isEmpty() ? ItemStack.EMPTY : result, extras);
        this.fluidInput = fluidInput.isEmpty() ? FluidStack.EMPTY : fluidInput;
        this.oxygen = oxygen;
    }

    public ElectrolyzingRecipe(Ingredient ingredient, ItemStack result, int oxygen) {
        this(ingredient, FluidStack.EMPTY, result, List.of(), oxygen);
    }

    public ElectrolyzingRecipe(FluidStack fluidInput, ItemStack result, List<Extra> extras, int oxygen) {
        this(Ingredient.EMPTY, fluidInput, result, extras, oxygen);
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return !this.ingredient.isEmpty() && this.ingredient.test(input.item());
    }

    @Override
    public FluidStack fluidInput() {
        return this.fluidInput;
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
        private static final MapCodec<ElectrolyzingRecipe> CODEC = RecordCodecBuilder.<ElectrolyzingRecipe>mapCodec(i -> i.group(
                Ingredient.CODEC_NONEMPTY.optionalFieldOf("ingredient").forGetter(r -> ingredient(r).isEmpty() ? Optional.empty() : Optional.of(ingredient(r))),
                FluidStack.CODEC.optionalFieldOf("fluid").forGetter(r -> r.fluidInput.isEmpty() ? Optional.empty() : Optional.of(r.fluidInput)),
                ItemStack.STRICT_CODEC.optionalFieldOf("result").forGetter(r -> result(r).isEmpty() ? Optional.empty() : Optional.of(result(r))),
                Extra.CODEC.listOf(0, ElectrolyzerBlockEntity.OUTPUTS - 1).optionalFieldOf("extras", List.of()).forGetter(ProcessingRecipe::extras),
                Codec.intRange(0, ElectrolyzerBlockEntity.CAPACITY).optionalFieldOf("oxygen", 0).forGetter(ElectrolyzingRecipe::oxygen))
                .apply(i, (ingredient, fluid, result, extras, oxygen) -> new ElectrolyzingRecipe(
                        ingredient.orElse(Ingredient.EMPTY), fluid.orElse(FluidStack.EMPTY), result.orElse(ItemStack.EMPTY), extras, oxygen)))
                .validate(Serializer::validate);
        private static final StreamCodec<RegistryFriendlyByteBuf, ElectrolyzingRecipe> STREAM_CODEC = StreamCodec.composite(
                Ingredient.CONTENTS_STREAM_CODEC, ElectrolyzingRecipe::ingredient,
                FluidStack.OPTIONAL_STREAM_CODEC, ElectrolyzingRecipe::fluidInput,
                ItemStack.OPTIONAL_STREAM_CODEC, ElectrolyzingRecipe::result,
                Extra.STREAM_CODEC.apply(ByteBufCodecs.list()), ProcessingRecipe::extras,
                ByteBufCodecs.VAR_INT, ElectrolyzingRecipe::oxygen,
                ElectrolyzingRecipe::new);

        private static DataResult<ElectrolyzingRecipe> validate(ElectrolyzingRecipe recipe) {
            boolean hasItem = !ingredient(recipe).isEmpty(), hasFluid = !recipe.fluidInput.isEmpty();
            if (hasItem == hasFluid) {
                return DataResult.error(() -> hasItem ? "electrolyzing recipe cannot have both ingredient and fluid" : "electrolyzing recipe needs an ingredient or a fluid");
            }
            if (hasFluid && recipe.fluidInput.getAmount() > ElectrolyzerBlockEntity.CAPACITY) {
                return DataResult.error(() -> "electrolyzing fluid amount exceeds tank capacity");
            }
            if (result(recipe).isEmpty() && recipe.extras().isEmpty() && recipe.oxygen <= 0) {
                return DataResult.error(() -> "electrolyzing recipe needs a result, an extra or oxygen");
            }
            return DataResult.success(recipe);
        }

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
