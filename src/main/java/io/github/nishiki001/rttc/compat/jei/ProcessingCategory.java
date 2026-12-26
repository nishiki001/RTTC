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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;

/** What a machine without a screen does, how long it takes and how much power it needs. The same page for all of them. */
final class ProcessingCategory<R extends ProcessingRecipe> extends AbstractRecipeCategory<RecipeHolder<R>> {
    /** Everything that differs between machines. */
    record Machine<R extends ProcessingRecipe>(Supplier<net.minecraft.world.item.crafting.RecipeType<R>> recipes, Supplier<? extends Block> block,
            int ticks, Component needs) {
        /** On a shaft: ticks at 1 rad/s, the power in Nm and the lowest speed. */
        static <R extends ProcessingRecipe> Machine<R> onShaft(Supplier<net.minecraft.world.item.crafting.RecipeType<R>> recipes, Supplier<? extends Block> block, int ticks,
                int power, int speed) {
            return new Machine<>(recipes, block, ticks / speed, Component.translatable("jei.rttc.kinetic", ticks / 20 / speed, power, speed));
        }

        static <R extends ProcessingRecipe> Machine<R> electric(Supplier<net.minecraft.world.item.crafting.RecipeType<R>> recipes, Supplier<? extends Block> block, int ticks,
                int watts) {
            return new Machine<>(recipes, block, ticks, Component.translatable("jei.rttc.electric", ticks / 20, watts));
        }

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

    /** Of the arrow and the result, from the input; and from one result to the next. */
    private static final int WIDTH = 130, ARROW = 28, OUTPUT = 66, EXTRA = 22;

    private final Machine<R> machine;

    private ProcessingCategory(IGuiHelper gui, Machine<R> machine) {
        super(machine.type(), machine.block.get().getName(), gui.createDrawableItemLike(machine.block.get()), WIDTH, 40);
        this.machine = machine;
    }

    /** Of the input, so that all of it is in the middle. */
    private int left(RecipeHolder<R> recipe) {
        ItemStack result = recipe.value().getResultItem(Minecraft.getInstance().level.registryAccess());
        int outputs = (result.isEmpty() ? 0 : 1) + recipe.value().extras().size() + (recipe.value().fluid().isEmpty() ? 0 : 1);
        return 23 - Math.max(0, outputs - 1) * EXTRA / 2;
    }

    @Override
    public ResourceLocation getRegistryName(RecipeHolder<R> recipe) {
        return recipe.id();
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<R> recipe, IFocusGroup focuses) {
        int left = left(recipe);
        FluidStack in = recipe.value().fluidInput();
        if (!in.isEmpty()) {
            builder.addInputSlot(left, 5).setStandardSlotBackground()
                    .setFluidRenderer(Math.max(FluidType.BUCKET_VOLUME, in.getAmount()), false, 16, 16).addFluidStack(in.getFluid(), in.getAmount());
        } else {
            builder.addInputSlot(left, 5).setStandardSlotBackground().addItemStacks(
                    Stream.of(recipe.value().getIngredients().getFirst().getItems()).map(s -> s.copyWithCount(Math.max(1, recipe.value().inputCount()))).toList());
        }
        ItemStack usedUp = recipe.value().usedUp();
        if (!usedUp.isEmpty()) {
            builder.addInputSlot(left - EXTRA, 5).setStandardSlotBackground().addItemStack(usedUp);
        }
        int out = 0;
        ItemStack result = recipe.value().getResultItem(Minecraft.getInstance().level.registryAccess());
        if (!result.isEmpty()) {
            builder.addOutputSlot(left + OUTPUT + out++ * EXTRA, 5).setOutputSlotBackground().addItemStack(result);
        }
        for (ProcessingRecipe.Extra extra : recipe.value().extras()) {
            var slot = builder.addOutputSlot(left + OUTPUT + out++ * EXTRA, 5).setStandardSlotBackground().addItemStack(extra.stack());
            if (extra.chance() < 1) {
                slot.addRichTooltipCallback((view, tooltip) -> tooltip.add(Component.translatable("jei.rttc.chance", Math.round(extra.chance() * 100))));
            }
        }
        FluidStack fluid = recipe.value().fluid();
        if (!fluid.isEmpty()) {
            builder.addOutputSlot(left + OUTPUT + out * EXTRA, 5).setStandardSlotBackground()
                    .setFluidRenderer(Math.max(FluidType.BUCKET_VOLUME, fluid.getAmount()), false, 16, 16).addFluidStack(fluid.getFluid(), fluid.getAmount());
        }
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, RecipeHolder<R> recipe, IFocusGroup focuses) {
        builder.addAnimatedRecipeArrowWidget(this.machine.ticks).setPosition(left(recipe) + ARROW, 5);
        builder.addText(this.machine.needs, WIDTH, 10)
                .setPosition(0, 30).setColor(0xFF808080);
    }
}
