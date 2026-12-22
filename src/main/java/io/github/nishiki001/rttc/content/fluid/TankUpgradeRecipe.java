package io.github.nishiki001.rttc.content.fluid;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import io.github.nishiki001.rttc.registry.ModRecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;

/** A shaped recipe that keeps the fluid of the tank in it. */
public class TankUpgradeRecipe extends ShapedRecipe {
    private final ShapedRecipe shaped;

    public TankUpgradeRecipe(ShapedRecipe shaped) {
        super(shaped.getGroup(), shaped.category(), shaped.pattern, shaped.getResultItem(null), shaped.showNotification());
        this.shaped = shaped;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        ItemStack result = super.assemble(input, registries);
        input.items().stream().filter(s -> s.has(ModDataComponents.FLUID.get())).findFirst()
                .ifPresent(s -> result.set(ModDataComponents.FLUID.get(), s.get(ModDataComponents.FLUID.get())));
        return result;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.TANK_UPGRADE_SERIALIZER.get();
    }

    public static final class Serializer implements RecipeSerializer<TankUpgradeRecipe> {
        private static final MapCodec<TankUpgradeRecipe> CODEC = ShapedRecipe.Serializer.CODEC.xmap(TankUpgradeRecipe::new, r -> r.shaped);
        private static final StreamCodec<RegistryFriendlyByteBuf, TankUpgradeRecipe> STREAM_CODEC =
                ShapedRecipe.Serializer.STREAM_CODEC.map(TankUpgradeRecipe::new, r -> r.shaped);

        @Override
        public MapCodec<TankUpgradeRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, TankUpgradeRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
