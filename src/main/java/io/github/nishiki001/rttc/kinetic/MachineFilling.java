package io.github.nishiki001.rttc.kinetic;

import javax.annotation.Nullable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/** Filling a machine without a screen by clicking it with a bucket or with what it takes. */
public final class MachineFilling {
    private MachineFilling() {}

    /** For useItemOn. */
    public static ItemInteractionResult use(ItemStack stack, Level level, Player player, InteractionHand hand, @Nullable IFluidHandler tank, IItemHandler items) {
        if (tank != null && FluidUtil.getFluidHandler(stack.copyWithCount(1)).isPresent()) {
            if (!level.isClientSide) {
                FluidUtil.interactWithFluidHandler(player, hand, tank);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide); // even when full, or the water would be poured over it
        }
        if (insert(items, stack, true).getCount() == stack.getCount()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide) {
            ItemStack rest = insert(items, stack, false);
            if (!player.hasInfiniteMaterials()) {
                player.setItemInHand(hand, rest);
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    /** Puts in what fits and returns the rest. The handler may keep the stack it is given, so it gets a copy. */
    public static ItemStack insert(IItemHandler items, ItemStack stack, boolean simulate) {
        return ItemHandlerHelper.insertItem(items, stack.copy(), simulate);
    }
}
