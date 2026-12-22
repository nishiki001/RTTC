package io.github.nishiki001.rttc.compat.jei;

import io.github.nishiki001.rttc.content.kinetic.SawBlockEntity;
import io.github.nishiki001.rttc.content.kinetic.SawingRecipe;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModRecipes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeHolder;

/** What the saw does, how long it takes and how much power it needs. */
final class SawingCategory extends AbstractRecipeCategory<RecipeHolder<SawingRecipe>> {
    static final RecipeType<RecipeHolder<SawingRecipe>> TYPE = RecipeType.createFromVanilla(ModRecipes.SAWING.get());

    SawingCategory(IGuiHelper gui) {
        super(TYPE, Component.translatable("block.rttc.saw"), gui.createDrawableItemLike(ModBlocks.SAW.get()), 100, 40);
    }

    @Override
    public ResourceLocation getRegistryName(RecipeHolder<SawingRecipe> recipe) {
        return recipe.id();
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<SawingRecipe> recipe, IFocusGroup focuses) {
        builder.addInputSlot(8, 5).setStandardSlotBackground().addIngredients(recipe.value().getIngredients().getFirst());
        builder.addOutputSlot(74, 5).setOutputSlotBackground()
                .addItemStack(recipe.value().getResultItem(Minecraft.getInstance().level.registryAccess()));
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, RecipeHolder<SawingRecipe> recipe, IFocusGroup focuses) {
        builder.addAnimatedRecipeArrowWidget(SawBlockEntity.TICKS).setPosition(36, 5);
        builder.addText(Component.translatable("jei.rttc.kinetic", SawBlockEntity.TICKS / 20, SawBlockEntity.POWER), 100, 10)
                .setPosition(0, 30).setColor(0xFF808080);
    }
}
