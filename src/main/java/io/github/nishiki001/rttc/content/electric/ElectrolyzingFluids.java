package io.github.nishiki001.rttc.content.electric;

import io.github.nishiki001.rttc.registry.ModRecipes;
import java.util.HashMap;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;

/** The {@link ElectrolyzingRecipe recipes} that split a fluid, for one machine. They are looked up again only after a reload. */
final class ElectrolyzingFluids {
    private Map<Fluid, ElectrolyzingRecipe> recipes = Map.of();
    @Nullable
    private RecipeManager foundIn;

    /** For this fluid, however little there is of it. */
    @Nullable
    ElectrolyzingRecipe get(@Nullable Level level, FluidStack fluid) {
        if (level == null || fluid.isEmpty()) {
            return null;
        }
        RecipeManager manager = level.getRecipeManager();
        if (this.foundIn != manager) {
            Map<Fluid, ElectrolyzingRecipe> byFluid = new HashMap<>();
            for (RecipeHolder<ElectrolyzingRecipe> holder : manager.getAllRecipesFor(ModRecipes.ELECTROLYZING.get())) {
                FluidStack input = holder.value().fluidInput();
                if (!input.isEmpty()) {
                    byFluid.putIfAbsent(input.getFluid(), holder.value());
                }
            }
            this.recipes = byFluid;
            this.foundIn = manager;
        }
        return this.recipes.get(fluid.getFluid());
    }
}
