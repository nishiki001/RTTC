package io.github.nishiki001.rttc.content.cover;

import io.github.nishiki001.rttc.registry.ModRecipes;
import io.github.nishiki001.rttc.registry.ModTags;
import javax.annotation.Nullable;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

/** An iron plate and any whole block. */
public class CoverRecipe extends CustomRecipe {
    public CoverRecipe(CraftingBookCategory category) {
        super(category);
    }

    @Nullable
    private static Block block(CraftingInput input) {
        Block block = null;
        boolean plate = false;
        for (ItemStack stack : input.items()) {
            if (stack.is(ModTags.IRON_PLATES)) {
                plate = true;
            } else if (stack.getItem() instanceof BlockItem item && CoverItem.canLookLike(item.getBlock())) {
                block = item.getBlock();
            }
        }
        return plate && input.ingredientCount() == 2 ? block : null;
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return block(input) != null;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        Block block = block(input);
        return block == null ? ItemStack.EMPTY : CoverItem.of(block).copyWithCount(CoverItem.FROM_ONE);
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.COVER_SERIALIZER.get();
    }
}
