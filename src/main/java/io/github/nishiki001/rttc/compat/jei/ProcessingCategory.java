package io.github.nishiki001.rttc.compat.jei;

import io.github.nishiki001.rttc.kinetic.ProcessingRecipe;
import java.util.function.Supplier;
import java.util.stream.Stream;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.Block;

/** What a machine without a screen does, how long it takes and how much power it needs. The same page for all of them. */
final class ProcessingCategory<R extends ProcessingRecipe> extends AbstractRecipeCategory<RecipeHolder<R>> {
    /** Everything that differs between machines. */
    record Machine<R extends ProcessingRecipe>(Supplier<net.minecraft.world.item.crafting.RecipeType<R>> recipes, Supplier<? extends Block> block,
            int ticks, int power, int speed) {
        RecipeType<RecipeHolder<R>> type() {
            return RecipeType.createFromVanilla(this.recipes.get());
        }

        ProcessingCategory<R> category(IGuiHelper gui) {
            return new ProcessingCategory<>(gui, this);
        }

        void addRecipes(IRecipeRegistration registration) {
            registration.addRecipes(type(), Minecraft.getInstance().level.getRecipeManager().getAllRecipesFor(this.recipes.get()));
        }

        void addCatalyst(IRecipeCatalystRegistration registration) {
            registration.addRecipeCatalysts(type(), this.block.get());
        }
    }

    private static final int WIDTH = 130;

    private final Machine<R> machine;

    private ProcessingCategory(IGuiHelper gui, Machine<R> machine) {
        super(machine.type(), machine.block.get().getName(), gui.createDrawableItemLike(machine.block.get()), WIDTH, 40);
        this.machine = machine;
    }

    @Override
    public ResourceLocation getRegistryName(RecipeHolder<R> recipe) {
        return recipe.id();
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<R> recipe, IFocusGroup focuses) {
        builder.addInputSlot(23, 5).setStandardSlotBackground().addItemStacks(
                Stream.of(recipe.value().getIngredients().getFirst().getItems()).map(s -> s.copyWithCount(recipe.value().inputCount())).toList());
        builder.addOutputSlot(89, 5).setOutputSlotBackground()
                .addItemStack(recipe.value().getResultItem(Minecraft.getInstance().level.registryAccess()));
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, RecipeHolder<R> recipe, IFocusGroup focuses) {
        builder.addAnimatedRecipeArrowWidget(this.machine.ticks / this.machine.speed).setPosition(51, 5);
        builder.addText(Component.translatable("jei.rttc.kinetic", this.machine.ticks / 20 / this.machine.speed, this.machine.power, this.machine.speed), WIDTH, 10)
                .setPosition(0, 30).setColor(0xFF808080);
    }
}
