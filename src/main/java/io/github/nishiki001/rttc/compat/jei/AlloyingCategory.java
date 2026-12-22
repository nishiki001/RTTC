package io.github.nishiki001.rttc.compat.jei;

import io.github.nishiki001.rttc.content.steam.SteamCrucibleBlockEntity;
import io.github.nishiki001.rttc.client.HearthScreen;
import io.github.nishiki001.rttc.content.bronze.AlloyingRecipe;
import io.github.nishiki001.rttc.content.bronze.CrucibleBlockEntity;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModRecipes;
import java.util.List;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeHolder;

/** Which metals melt together in the crucible. */
final class AlloyingCategory extends AbstractRecipeCategory<RecipeHolder<AlloyingRecipe>> {
    private static final int WIDTH = 130, HEIGHT = 68;
    private static final int MILLIS = CrucibleBlockEntity.TICKS_PER_ALLOY * 50;

    AlloyingCategory(IGuiHelper gui) {
        super(type(), Component.translatable("block.rttc.crucible"), gui.createDrawableItemLike(ModBlocks.CRUCIBLE.get()), WIDTH, HEIGHT);
    }

    static RecipeType<RecipeHolder<AlloyingRecipe>> type() {
        return RecipeType.createFromVanilla(ModRecipes.ALLOYING.get());
    }

    static List<RecipeHolder<AlloyingRecipe>> recipes() {
        return Minecraft.getInstance().level.getRecipeManager().getAllRecipesFor(ModRecipes.ALLOYING.get());
    }

    @Override
    public ResourceLocation getRegistryName(RecipeHolder<AlloyingRecipe> recipe) {
        return recipe.id();
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<AlloyingRecipe> recipe, IFocusGroup focuses) {
        builder.addInputSlot(7, 3).setStandardSlotBackground().addItemStacks(List.of(recipe.value().first().getItems()));
        builder.addInputSlot(7, 23).setStandardSlotBackground().addItemStacks(List.of(recipe.value().second().getItems()));
        builder.addOutputSlot(100, 12).setOutputSlotBackground().addItemStack(recipe.value().result());
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, RecipeHolder<AlloyingRecipe> recipe, IFocusGroup focuses) {
        builder.addText(Component.translatable("jei.rttc.crucible", CrucibleBlockEntity.TICKS_PER_ALLOY / 20, CrucibleBlockEntity.MELTING), WIDTH, 10)
                .setPosition(0, 46).setColor(0xFF808080);
        builder.addText(Component.translatable("jei.rttc.crucible.steam", recipe.value().refined().getCount(),
                SteamCrucibleBlockEntity.TICKS_WITH_STEAM / 20), WIDTH, 10)
                .setPosition(0, 57).setColor(0xFF808080);
    }

    @Override
    public void draw(RecipeHolder<AlloyingRecipe> recipe, IRecipeSlotsView slots, GuiGraphics g, double mouseX, double mouseY) {
        HearthScreen.drawArrow(g, 32, 8, Util.getMillis() % MILLIS / (float) MILLIS);
    }
}
