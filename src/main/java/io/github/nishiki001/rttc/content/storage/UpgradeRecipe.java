package io.github.nishiki001.rttc.content.storage;

import io.github.nishiki001.rttc.electric.EnergyItem;
import java.util.Comparator;
import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.registry.ModRecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;

/** A shaped recipe that keeps what is in the tank, crate or suit piece being upgraded, and its name. */
public class UpgradeRecipe extends ShapedRecipe {
    private final ShapedRecipe shaped;

    public UpgradeRecipe(ShapedRecipe shaped) {
        super(shaped.getGroup(), shaped.category(), shaped.pattern, shaped.getResultItem(null), shaped.showNotification());
        this.shaped = shaped;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        ItemStack result = super.assemble(input, registries);
        Class<?> kind = result.getItem().getClass();
        input.items().stream()
                .filter(s -> (kind.isInstance(s.getItem()) || s.getItem().getClass().isInstance(result.getItem())))
                .max(Comparator.comparingInt(UpgradeRecipe::capacity).thenComparing(s -> !s.isComponentsPatchEmpty()))
                .ifPresent(s -> result.applyComponents(s.getComponentsPatch()));
        return result;
    }

    /** Of two with a battery, the larger one is being upgraded and the other one is built in. */
    private static int capacity(ItemStack stack) {
        return stack.getItem() instanceof EnergyItem item ? item.capacity() : 0;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.UPGRADE_SERIALIZER.get();
    }

    public static final class Serializer implements RecipeSerializer<UpgradeRecipe> {
        private static final MapCodec<UpgradeRecipe> CODEC = ShapedRecipe.Serializer.CODEC.xmap(UpgradeRecipe::new, r -> r.shaped);
        private static final StreamCodec<RegistryFriendlyByteBuf, UpgradeRecipe> STREAM_CODEC =
                ShapedRecipe.Serializer.STREAM_CODEC.map(UpgradeRecipe::new, r -> r.shaped);

        @Override
        public MapCodec<UpgradeRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, UpgradeRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
