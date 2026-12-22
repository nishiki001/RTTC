package io.github.nishiki001.rttc.compat.jei;

import io.github.nishiki001.rttc.content.steel.CokeOvenBlockEntity;
import io.github.nishiki001.rttc.content.steel.CokingRecipe;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModRecipes;
import java.util.List;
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
import net.neoforged.neoforge.fluids.FluidType;

/** What the coke oven bakes. */
final class CokingCategory extends AbstractRecipeCategory<RecipeHolder<CokingRecipe>> {
    private static final int WIDTH = 140, HEIGHT = 40, ARROW_TICKS = 200;

    CokingCategory(IGuiHelper gui) {
        super(type(), ModBlocks.COKE_OVEN.get().getName(), gui.createDrawableItemLike(ModBlocks.COKE_OVEN.get()), WIDTH, HEIGHT);
    }

    static RecipeType<RecipeHolder<CokingRecipe>> type() {
        return RecipeType.createFromVanilla(ModRecipes.COKING.get());
    }

    static List<RecipeHolder<CokingRecipe>> recipes() {
        return Minecraft.getInstance().level.getRecipeManager().getAllRecipesFor(ModRecipes.COKING.get());
    }

    @Override
    public ResourceLocation getRegistryName(RecipeHolder<CokingRecipe> recipe) {
        return recipe.id();
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<CokingRecipe> recipe, IFocusGroup focuses) {
        builder.addInputSlot(5, 7).setStandardSlotBackground().addIngredients(recipe.value().ingredient());
        builder.addOutputSlot(74, 7).setOutputSlotBackground().addItemStack(recipe.value().result());
        if (recipe.value().creosote() > 0) {
            builder.addOutputSlot(105, 7).setStandardSlotBackground().setFluidRenderer(FluidType.BUCKET_VOLUME, false, 16, 16)
                    .addFluidStack(ModFluids.CREOSOTE.source.get(), recipe.value().creosote());
        }
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, RecipeHolder<CokingRecipe> recipe, IFocusGroup focuses) {
        builder.addAnimatedRecipeArrowWidget(ARROW_TICKS).setPosition(36, 7);
        builder.addText(Component.translatable("jei.rttc.coking", CokeOvenBlockEntity.TICKS / 20), WIDTH, 10)
                .setPosition(0, 30).setColor(0xFF808080);
    }
}
