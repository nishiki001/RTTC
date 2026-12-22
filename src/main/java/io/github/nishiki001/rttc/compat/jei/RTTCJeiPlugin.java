package io.github.nishiki001.rttc.compat.jei;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.client.BloomeryScreen;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModRecipes;
import java.util.List;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;

/** Only loaded by JEI, on the client. Nothing else may refer to this package: JEI is optional. */
@JeiPlugin
public final class RTTCJeiPlugin implements IModPlugin {
    @Override
    public ResourceLocation getPluginUid() {
        return RTTC.id("jei");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper gui = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(new MultiblockCategory(gui), new BloomeryCategory(gui), new SawingCategory(gui));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(MultiblockCategory.TYPE, MultiblockCategory.pages());
        registration.addRecipes(BloomeryCategory.TYPE, List.of(BloomeryCategory.Smelting.INSTANCE));
        registration.addRecipes(SawingCategory.TYPE, Minecraft.getInstance().level.getRecipeManager().getAllRecipesFor(ModRecipes.SAWING.get()));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalysts(BloomeryCategory.TYPE, ModBlocks.BLOOMERY.get());
        registration.addRecipeCatalysts(SawingCategory.TYPE, ModBlocks.SAW.get());
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addRecipeClickArea(BloomeryScreen.class, BloomeryScreen.ARROW_X, BloomeryScreen.ARROW_Y,
                BloomeryScreen.ARROW_W, BloomeryScreen.ARROW_H, BloomeryCategory.TYPE);
    }
}
