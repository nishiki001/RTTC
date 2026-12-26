package io.github.nishiki001.rttc.kinetic;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleItemRecipe;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;

/** What a {@link ProcessorBlock} does: one kind of item in, one out, and maybe some extras. Each machine has its own subclass and recipe type. */
public abstract class ProcessingRecipe extends SingleItemRecipe {
    private final List<Extra> extras;

    protected ProcessingRecipe(RecipeType<?> type, RecipeSerializer<?> serializer, String group, Ingredient ingredient, ItemStack result) {
        super(type, serializer, group, ingredient, result);
        this.extras = List.of();
    }

    /** For machines with room for extras; they use {@link ExtrasSerializer}. */
    protected ProcessingRecipe(RecipeType<?> type, RecipeSerializer<?> serializer, Ingredient ingredient, ItemStack result, List<Extra> extras) {
        super(type, serializer, "", ingredient, result);
        this.extras = extras;
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return this.ingredient.test(input.item());
    }

    /** Something that comes out besides the result, with a chance from 0 to 1. Each has a slot of its own. */
    public record Extra(ItemStack stack, float chance) {
        public static final Codec<Extra> CODEC = RecordCodecBuilder.create(i -> i.group(
                ItemStack.STRICT_CODEC.fieldOf("item").forGetter(Extra::stack),
                Codec.floatRange(0, 1).optionalFieldOf("chance", 1F).forGetter(Extra::chance)).apply(i, Extra::new));
        public static final StreamCodec<RegistryFriendlyByteBuf, Extra> STREAM_CODEC = StreamCodec.composite(ItemStack.STREAM_CODEC, Extra::stack, ByteBufCodecs.FLOAT, Extra::chance, Extra::new);
    }

    public final List<Extra> extras() {
        return this.extras;
    }

    /** How many of the item it takes. */
    public int inputCount() {
        return 1;
    }

    /** What it takes besides, if anything. It is only shown: the machine has to know about it. */
    public ItemStack usedUp() {
        return ItemStack.EMPTY;
    }

    /** A fluid that goes in instead of an item, if any. */
    public FluidStack fluidInput() {
        return FluidStack.EMPTY;
    }

    /** A fluid that comes out besides the item, if any. */
    public FluidStack fluid() {
        return FluidStack.EMPTY;
    }

    /** Keeps it out of the recipe book, which has no page for it. */
    @Override
    public boolean isSpecial() {
        return true;
    }

    public interface Factory<R extends ProcessingRecipe> {
        R create(Ingredient ingredient, ItemStack result, List<Extra> extras);
    }

    /** For recipes with extras. */
    public static final class ExtrasSerializer<R extends ProcessingRecipe> implements RecipeSerializer<R> {
        private final MapCodec<R> codec;
        private final StreamCodec<RegistryFriendlyByteBuf, R> streamCodec;

        /** outputs is how many slots the machine has for what comes out, the result included. */
        public ExtrasSerializer(Factory<R> factory, int outputs) {
            this.codec = RecordCodecBuilder.mapCodec(i -> i.group(
                    Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(ExtrasSerializer::ingredient),
                    ItemStack.STRICT_CODEC.fieldOf("result").forGetter(ExtrasSerializer::result),
                    Extra.CODEC.listOf(0, outputs - 1).optionalFieldOf("extras", List.of()).forGetter(ProcessingRecipe::extras)).apply(i, factory::create));
            this.streamCodec = StreamCodec.composite(Ingredient.CONTENTS_STREAM_CODEC, ExtrasSerializer::ingredient, ItemStack.STREAM_CODEC, ExtrasSerializer::result,
                    Extra.STREAM_CODEC.apply(ByteBufCodecs.list()), ProcessingRecipe::extras, factory::create);
        }

        private static Ingredient ingredient(ProcessingRecipe recipe) {
            return recipe.ingredient;
        }

        private static ItemStack result(ProcessingRecipe recipe) {
            return recipe.result;
        }

        @Override
        public MapCodec<R> codec() {
            return this.codec;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, R> streamCodec() {
            return this.streamCodec;
        }
    }
}
