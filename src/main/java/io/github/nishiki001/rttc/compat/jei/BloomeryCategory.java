package io.github.nishiki001.rttc.compat.jei;

import io.github.nishiki001.rttc.content.steam.SteamBloomeryBlockEntity;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.client.HearthScreen;
import io.github.nishiki001.rttc.content.stoneage.BloomeryBlockEntity;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModTags;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

/** What the bloomery does: ore and charcoal become iron. */
final class BloomeryCategory extends AbstractRecipeCategory<BloomeryCategory.Smelting> {
    static final RecipeType<Smelting> TYPE = RecipeType.create(RTTC.MODID, "bloomery", Smelting.class);
    private static final int WIDTH = 130, HEIGHT = 68;
    private static final int ARROW_X = 32, ARROW_Y = 2;
    private static final int MILLIS = BloomeryBlockEntity.TICKS_PER_ORE * 50;

    /** The bloomery's only job, see {@link BloomeryBlockEntity}. */
    enum Smelting { INSTANCE }

    BloomeryCategory(IGuiHelper gui) {
        super(TYPE, Component.translatable("block.rttc.bloomery"), gui.createDrawableItemLike(ModBlocks.BLOOMERY.get()), WIDTH, HEIGHT);
    }

    @Override
    public ResourceLocation getRegistryName(Smelting recipe) {
        return RTTC.id("bloomery/iron_ingot"); // lets players bookmark it
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, Smelting recipe, IFocusGroup focuses) {
        builder.addInputSlot(7, 7).setStandardSlotBackground().addIngredients(Ingredient.of(ModTags.BLOOMERY_ORES));
        builder.addInputSlot(7, 35).setStandardSlotBackground().addIngredients(Ingredient.of(ModTags.HEARTH_FUEL));
        builder.addSlot(RecipeIngredientRole.CATALYST, 50, 35).setStandardSlotBackground().addIngredients(Ingredient.of(ModTags.FIRE_LIGHTERS))
                .addRichTooltipCallback((slot, tooltip) -> tooltip.add(Component.translatable("jei.rttc.bloomery.lighter")));
        builder.addOutputSlot(100, 7).setOutputSlotBackground().addItemStack(new ItemStack(Items.IRON_INGOT));
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, Smelting recipe, IFocusGroup focuses) {
        builder.addText(Component.translatable("jei.rttc.bloomery.time", BloomeryBlockEntity.TICKS_PER_ORE / 20), 40, 10)
                .setPosition(88, 39).setColor(0xFF808080);
        builder.addText(Component.translatable("jei.rttc.bloomery.steam", SteamBloomeryBlockEntity.TICKS_WITH_STEAM / 20), WIDTH, 10)
                .setPosition(0, 57).setColor(0xFF808080);
    }

    @Override
    public void draw(Smelting recipe, IRecipeSlotsView slots, GuiGraphics g, double mouseX, double mouseY) {
        HearthScreen.drawArrow(g, ARROW_X, ARROW_Y, Util.getMillis() % MILLIS / (float) MILLIS);
    }
}
