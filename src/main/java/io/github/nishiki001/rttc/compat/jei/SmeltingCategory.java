package io.github.nishiki001.rttc.compat.jei;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.client.HearthScreen;
import io.github.nishiki001.rttc.content.steam.SteamBloomeryBlockEntity;
import io.github.nishiki001.rttc.content.steel.BlastFurnaceBlockEntity;
import io.github.nishiki001.rttc.content.stoneage.BloomeryBlockEntity;
import io.github.nishiki001.rttc.hearth.HearthFuel;
import io.github.nishiki001.rttc.registry.ModItems;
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
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.Tags;

/** A hearth with one input: ore or metal and fuel become metal. */
final class SmeltingCategory extends AbstractRecipeCategory<SmeltingCategory.Smelting> {
    /** What a hearth does. {@code steam} says what steam changes. */
    record Smelting(ResourceLocation id, Ingredient input, HearthFuel fuel, ItemStack result, int ticks, Component steam) {}

    static final RecipeType<Smelting> BLOOMERY = RecipeType.create(RTTC.MODID, "bloomery", Smelting.class);
    static final RecipeType<Smelting> BLAST_FURNACE = RecipeType.create(RTTC.MODID, "blast_furnace", Smelting.class);
    private static final int WIDTH = 130, HEIGHT = 68;
    private static final int ARROW_X = 32, ARROW_Y = 2;

    static Smelting iron() {
        return new Smelting(RTTC.id("bloomery/iron_ingot"), Ingredient.of(ModTags.BLOOMERY_ORES), HearthFuel.CHARCOAL, new ItemStack(Items.IRON_INGOT),
                BloomeryBlockEntity.TICKS_PER_ORE, Component.translatable("jei.rttc.bloomery.steam", SteamBloomeryBlockEntity.TICKS_WITH_STEAM / 20));
    }

    static Smelting steel() {
        return new Smelting(RTTC.id("blast_furnace/steel_ingot"), Ingredient.of(Tags.Items.INGOTS_IRON), HearthFuel.COKE, new ItemStack(ModItems.STEEL_INGOT.get()),
                BlastFurnaceBlockEntity.TICKS_PER_INGOT, Component.translatable("jei.rttc.blast_furnace.steam", BlastFurnaceBlockEntity.TICKS_WITH_STEAM / 20));
    }

    SmeltingCategory(IGuiHelper gui, RecipeType<Smelting> type, Block hearth) {
        super(type, hearth.getName(), gui.createDrawableItemLike(hearth), WIDTH, HEIGHT);
    }

    @Override
    public ResourceLocation getRegistryName(Smelting recipe) {
        return recipe.id; // lets players bookmark it
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, Smelting recipe, IFocusGroup focuses) {
        builder.addInputSlot(7, 7).setStandardSlotBackground().addIngredients(recipe.input);
        builder.addInputSlot(7, 35).setStandardSlotBackground().addIngredients(Ingredient.of(recipe.fuel.tag));
        builder.addSlot(RecipeIngredientRole.CATALYST, 50, 35).setStandardSlotBackground().addIngredients(Ingredient.of(ModTags.FIRE_LIGHTERS))
                .addRichTooltipCallback((slot, tooltip) -> tooltip.add(Component.translatable("jei.rttc.bloomery.lighter")));
        builder.addOutputSlot(100, 7).setOutputSlotBackground().addItemStack(recipe.result);
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, Smelting recipe, IFocusGroup focuses) {
        builder.addText(Component.translatable("jei.rttc.bloomery.time", recipe.ticks / 20), 40, 10).setPosition(88, 39).setColor(0xFF808080);
        builder.addText(recipe.steam, WIDTH, 10).setPosition(0, 57).setColor(0xFF808080);
    }

    @Override
    public void draw(Smelting recipe, IRecipeSlotsView slots, GuiGraphics g, double mouseX, double mouseY) {
        int millis = recipe.ticks * 50;
        HearthScreen.drawArrow(g, ARROW_X, ARROW_Y, Util.getMillis() % millis / (float) millis);
    }
}
