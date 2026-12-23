package io.github.nishiki001.rttc.content.rail;

import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;

/** What is in a minecart of any kind. */
final class Cargo {
    private Cargo() {}

    /** Whether it carries anything. A locomotive's coal and water don't count. */
    static boolean isLoaded(AbstractMinecart cart) {
        if (cart instanceof Locomotive) {
            return false;
        }
        IItemHandler items = cart.getCapability(Capabilities.ItemHandler.ENTITY_AUTOMATION, null);
        for (int slot = 0; items != null && slot < items.getSlots(); slot++) {
            if (!items.getStackInSlot(slot).isEmpty()) {
                return true;
            }
        }
        IFluidHandler fluids = cart.getCapability(Capabilities.FluidHandler.ENTITY, null);
        for (int tank = 0; fluids != null && tank < fluids.getTanks(); tank++) {
            if (!fluids.getFluidInTank(tank).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    /** Whether nothing more fits into its slots and tanks. */
    static boolean isFull(AbstractMinecart cart) {
        IItemHandler items = cart.getCapability(Capabilities.ItemHandler.ENTITY_AUTOMATION, null);
        for (int slot = 0; items != null && slot < items.getSlots(); slot++) {
            ItemStack stack = items.getStackInSlot(slot);
            if (stack.isEmpty() || stack.getCount() < Math.min(items.getSlotLimit(slot), stack.getMaxStackSize())) {
                return false;
            }
        }
        IFluidHandler fluids = cart.getCapability(Capabilities.FluidHandler.ENTITY, null);
        for (int tank = 0; fluids != null && tank < fluids.getTanks(); tank++) {
            if (fluids.getFluidInTank(tank).getAmount() < fluids.getTankCapacity(tank)) {
                return false;
            }
        }
        return true;
    }

    /** Changes when anything in it does. */
    static int hash(AbstractMinecart cart) {
        int hash = 0;
        IItemHandler items = cart.getCapability(Capabilities.ItemHandler.ENTITY_AUTOMATION, null);
        for (int slot = 0; items != null && slot < items.getSlots(); slot++) {
            ItemStack stack = items.getStackInSlot(slot);
            hash = 31 * hash + (stack.isEmpty() ? 0 : stack.getItem().hashCode() + stack.getCount());
        }
        IFluidHandler fluids = cart.getCapability(Capabilities.FluidHandler.ENTITY, null);
        for (int tank = 0; fluids != null && tank < fluids.getTanks(); tank++) {
            hash = 31 * hash + fluids.getFluidInTank(tank).getAmount();
        }
        return hash;
    }
}
