package io.github.nishiki001.rttc.compat.jei;

import io.github.nishiki001.rttc.content.leather.AgitatedVatBlockEntity;
import io.github.nishiki001.rttc.content.leather.TanningRecipe;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModRecipes;
import io.github.nishiki001.rttc.registry.ModTags;
import java.util.List;
import java.util.stream.Stream;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;

/** What a bucket of water and a tanning agent do in the agitated vat. */
final class TanningCategory extends AbstractRecipeCategory<RecipeHolder<TanningRecipe>> {
    private static final int WIDTH = 140, HEIGHT = 40, ARROW_TICKS = 200;

    TanningCategory(IGuiHelper gui) {
        super(type(), ModBlocks.AGITATED_VAT.get().getName(), gui.createDrawableItemLike(ModBlocks.AGITATED_VAT.get()), WIDTH, HEIGHT);
    }

    static RecipeType<RecipeHolder<TanningRecipe>> type() {
        return RecipeType.createFromVanilla(ModRecipes.TANNING.get());
    }

    static List<RecipeHolder<TanningRecipe>> recipes() {
        return Minecraft.getInstance().level.getRecipeManager().getAllRecipesFor(ModRecipes.TANNING.get());
    }

    @Override
    public ResourceLocation getRegistryName(RecipeHolder<TanningRecipe> recipe) {
        return recipe.id();
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<TanningRecipe> recipe, IFocusGroup focuses) {
        int count = AgitatedVatBlockEntity.HIDES_PER_BUCKET;
        builder.addInputSlot(5, 5).setStandardSlotBackground().addItemStacks(
                Stream.of(recipe.value().getIngredients().getFirst().getItems()).map(s -> s.copyWithCount(count)).toList());
        builder.addInputSlot(25, 5).setStandardSlotBackground().addIngredients(Ingredient.of(ModTags.TANNING_AGENTS));
        builder.addInputSlot(45, 5).setStandardSlotBackground().addItemStack(new ItemStack(Items.WATER_BUCKET));
        ItemStack result = recipe.value().getResultItem(Minecraft.getInstance().level.registryAccess());
        builder.addOutputSlot(109, 5).setOutputSlotBackground().addItemStack(result.copyWithCount(result.getCount() * count));
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, RecipeHolder<TanningRecipe> recipe, IFocusGroup focuses) {
        builder.addAnimatedRecipeArrowWidget(ARROW_TICKS).setPosition(74, 5);
        builder.addText(Component.translatable("jei.rttc.agitated_vat", AgitatedVatBlockEntity.TICKS / 1200, AgitatedVatBlockEntity.POWER), WIDTH, 10)
                .setPosition(0, 30).setColor(0xFF808080);
    }
}
