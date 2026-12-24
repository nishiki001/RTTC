package io.github.nishiki001.rttc.machine;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.items.wrapper.RangedWrapper;

/** What pipes see of the slots that a machine makes something in, from the first up to but without the last: they can only take. */
public class TakeOnly extends RangedWrapper {
    public TakeOnly(IItemHandlerModifiable items, int first, int last) {
        super(items, first, last);
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        return stack;
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return false;
    }
}
