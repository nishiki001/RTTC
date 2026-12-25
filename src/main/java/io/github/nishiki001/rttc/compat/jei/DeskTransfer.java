package io.github.nishiki001.rttc.compat.jei;

import io.github.nishiki001.rttc.content.desk.DeskMenu;
import io.github.nishiki001.rttc.content.desk.DeskPayloads;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.gui.ingredient.IRecipeSlotView;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.transfer.IRecipeTransferError;
import mezz.jei.api.recipe.transfer.IRecipeTransferHandler;
import mezz.jei.api.recipe.transfer.IRecipeTransferHandlerHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.network.PacketDistributor;

/** Lets the server lay out the recipe from the stores, which JEI knows nothing of. */
final class DeskTransfer implements IRecipeTransferHandler<DeskMenu, RecipeHolder<CraftingRecipe>> {
    private final IRecipeTransferHandlerHelper helper;
    private final MenuType<DeskMenu> type;

    DeskTransfer(IRecipeTransferHandlerHelper helper, MenuType<DeskMenu> type) {
        this.helper = helper;
        this.type = type;
    }

    @Override
    public Class<? extends DeskMenu> getContainerClass() {
        return DeskMenu.class;
    }

    @Override
    public Optional<MenuType<DeskMenu>> getMenuType() {
        return Optional.of(this.type);
    }

    @Override
    public RecipeType<RecipeHolder<CraftingRecipe>> getRecipeType() {
        return RecipeTypes.CRAFTING;
    }

    /** The server looks for itself; this only shows what is missing. */
    @SuppressWarnings("removal")
    @Nullable
    @Override
    public IRecipeTransferError transferRecipe(DeskMenu menu, RecipeHolder<CraftingRecipe> recipe, IRecipeSlotsView slots, Player player, boolean max, boolean doTransfer) {
        List<ItemStack> there = new ArrayList<>();
        for (int id = 0; id < menu.kinds(); id++) {
            there.add(menu.kind(id).copyWithCount(menu.count(id)));
        }
        player.getInventory().items.forEach(stack -> there.add(stack.copy()));
        for (int i = 0; i < DeskMenu.GRID; i++) {
            there.add(menu.getSlot(i).getItem().copy());
        }
        List<IRecipeSlotView> missing = new ArrayList<>();
        for (IRecipeSlotView slot : slots.getSlotViews(RecipeIngredientRole.INPUT)) {
            if (!slot.isEmpty()) {
                List<ItemStack> fits = slot.getItemStacks().toList();
                there.stream().filter(stack -> !stack.isEmpty() && fits.stream().anyMatch(fit -> ItemStack.isSameItem(fit, stack))).findFirst()
                        .ifPresentOrElse(stack -> stack.shrink(1), () -> missing.add(slot));
            }
        }
        if (!missing.isEmpty()) {
            return this.helper.createUserErrorForMissingSlots(Component.translatable("gui.rttc.store_desk.missing"), missing);
        }
        if (doTransfer) {
            PacketDistributor.sendToServer(new DeskPayloads.Fill(menu.containerId, recipe.id()));
        }
        return null;
    }
}
