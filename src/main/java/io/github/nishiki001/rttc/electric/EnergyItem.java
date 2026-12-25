package io.github.nishiki001.rttc.electric;

import io.github.nishiki001.rttc.registry.ModDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** An item with a battery inside. Accumulators and batteries charge it. */
public interface EnergyItem {
    int BAR_COLOR = 0x58D058;

    /** In J. */
    int capacity();

    static int energy(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.ENERGY, 0);
    }

    private static void set(ItemStack stack, int joules) {
        if (joules > 0) {
            stack.set(ModDataComponents.ENERGY, joules);
        } else {
            stack.remove(ModDataComponents.ENERGY);
        }
    }

    /** Puts in up to this much, and returns how much that was; nothing for items without a battery. */
    static int charge(ItemStack stack, int joules) {
        if (!(stack.getItem() instanceof EnergyItem)) {
            return 0;
        }
        int added = Math.min(joules, room(stack));
        if (added > 0) {
            set(stack, energy(stack) + added);
        }
        return Math.max(0, added);
    }

    /** Everything that somebody carries or wears, one after the other. Returns how much went in. */
    static int chargeAll(Player player, int joules) {
        Inventory inventory = player.getInventory();
        int left = joules;
        for (int slot = 0; slot < inventory.getContainerSize() && left > 0; slot++) {
            left -= charge(inventory.getItem(slot), left);
        }
        return joules - left;
    }

    static int room(ItemStack stack) {
        return stack.getItem() instanceof EnergyItem item ? item.capacity() - energy(stack) : 0;
    }

    /** Takes out up to this much, and returns how much that was. */
    static int drain(ItemStack stack, int joules) {
        int taken = Math.min(joules, energy(stack));
        if (taken > 0) {
            set(stack, energy(stack) - taken);
        }
        return taken;
    }

    static ItemStack full(ItemStack stack) {
        charge(stack, Integer.MAX_VALUE);
        return stack;
    }

    static float filled(ItemStack stack) {
        return stack.getItem() instanceof EnergyItem item ? (float) energy(stack) / item.capacity() : 0;
    }

    static Component describe(int joules, int capacity) {
        return Component.translatable("tooltip.rttc.energy", joules / 1000, capacity / 1000).withStyle(ChatFormatting.GRAY);
    }

    static Component describe(ItemStack stack) {
        return describe(energy(stack), stack.getItem() instanceof EnergyItem item ? item.capacity() : 0);
    }
}
