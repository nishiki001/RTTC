package io.github.nishiki001.rttc.compat.jei;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.bees.BeeBreed;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.List;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** Which bees make which comb, and which two breeds they come from. */
final class BeeCategory extends AbstractRecipeCategory<BeeBreed> {
    static final RecipeType<BeeBreed> TYPE = RecipeType.create(RTTC.MODID, "bees", BeeBreed.class);
    private static final int WIDTH = 140, HEIGHT = 52, ARROW_TICKS = 200;

    BeeCategory(IGuiHelper gui) {
        super(TYPE, Component.translatable("jei.rttc.bees"), gui.createDrawableItemLike(ModBlocks.APIARY.get()), WIDTH, HEIGHT);
    }

    static List<BeeBreed> recipes() {
        return List.of(BeeBreed.values());
    }

    @Override
    public ResourceLocation getRegistryName(BeeBreed breed) {
        return RTTC.id("bees/" + breed.id);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, BeeBreed breed, IFocusGroup focuses) {
        if (breed.mother != null && breed.father != null) {
            builder.addInputSlot(5, 5).setStandardSlotBackground().addItemStack(ModItems.SWARMS.get(breed.mother).toStack());
            builder.addInputSlot(25, 5).setStandardSlotBackground().addItemStack(ModItems.SWARMS.get(breed.father).toStack());
        }
        builder.addSlot(RecipeIngredientRole.CATALYST, 72, 5).setStandardSlotBackground().addItemStack(ModItems.SWARMS.get(breed).toStack());
        builder.addInvisibleIngredients(RecipeIngredientRole.OUTPUT).addItemStack(ModItems.SWARMS.get(breed).toStack());
        builder.addOutputSlot(119, 5).setStandardSlotBackground().addItemStack(breed.combs());
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, BeeBreed breed, IFocusGroup focuses) {
        if (breed.mother != null) {
            builder.addAnimatedRecipeArrowWidget(ARROW_TICKS).setPosition(45, 5);
        }
        builder.addAnimatedRecipeArrowWidget(ARROW_TICKS).setPosition(92, 5);
        String how = breed.isPicky() ? "picky" : breed.mother == null ? "wild" : "bred";
        builder.addText(Component.translatable("jei.rttc.bees." + how).withStyle(ChatFormatting.DARK_GRAY), WIDTH, 24).setPosition(0, 28);
    }
}
