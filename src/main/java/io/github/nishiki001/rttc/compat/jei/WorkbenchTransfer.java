package io.github.nishiki001.rttc.compat.jei;

import io.github.nishiki001.rttc.content.workbench.PatternGrid;
import io.github.nishiki001.rttc.content.workbench.WorkbenchMenu;
import io.github.nishiki001.rttc.registry.ModMenus;
import java.util.Optional;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.transfer.IRecipeTransferContext;
import mezz.jei.api.recipe.transfer.IRecipeTransferError;
import mezz.jei.api.recipe.transfer.IRecipeTransferHandler;
import mezz.jei.api.recipe.transfer.IRecipeTransferHandlerHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.jetbrains.annotations.Nullable;

/** JEI's own, but the workbench first forgets the old pattern. */
final class WorkbenchTransfer implements IRecipeTransferHandler<WorkbenchMenu, RecipeHolder<CraftingRecipe>> {
    private final IRecipeTransferHandler<WorkbenchMenu, RecipeHolder<CraftingRecipe>> basic;

    WorkbenchTransfer(IRecipeTransferHandlerHelper helper) {
        this.basic = helper.createUnregisteredRecipeTransferHandler(helper.createBasicRecipeTransferInfo(WorkbenchMenu.class, ModMenus.WORKBENCH.get(),
                RecipeTypes.CRAFTING, 0, PatternGrid.SIZE, WorkbenchMenu.OWN_SLOTS, 36));
    }

    @Override
    public Class<? extends WorkbenchMenu> getContainerClass() {
        return WorkbenchMenu.class;
    }

    @Override
    public Optional<MenuType<WorkbenchMenu>> getMenuType() {
        return this.basic.getMenuType();
    }

    @Override
    public RecipeType<RecipeHolder<CraftingRecipe>> getRecipeType() {
        return RecipeTypes.CRAFTING;
    }

    @Nullable
    @Override
    public IRecipeTransferError transferRecipe(IRecipeTransferContext<RecipeHolder<CraftingRecipe>, WorkbenchMenu> context, boolean doTransfer) {
        if (doTransfer && this.basic.transferRecipe(context, false) == null && context.getContainer().clickMenuButton(context.getPlayer(), WorkbenchMenu.CLEAR)) {
            Minecraft.getInstance().gameMode.handleInventoryButtonClick(context.getContainer().containerId, WorkbenchMenu.CLEAR);
        }
        return this.basic.transferRecipe(context, doTransfer);
    }

    @SuppressWarnings("removal")
    @Nullable
    @Override
    public IRecipeTransferError transferRecipe(WorkbenchMenu menu, RecipeHolder<CraftingRecipe> recipe, IRecipeSlotsView slots, Player player, boolean max, boolean doTransfer) {
        return this.basic.transferRecipe(menu, recipe, slots, player, max, doTransfer);
    }
}
