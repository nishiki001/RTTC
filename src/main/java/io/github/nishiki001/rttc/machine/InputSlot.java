package io.github.nishiki001.rttc.machine;

import java.util.function.Predicate;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.items.ItemStackHandler;

/** One stack of what a machine uses up. Pipes and hoppers can only put something in. */
public class InputSlot extends ItemStackHandler {
    private final BlockEntity owner;
    private final Predicate<ItemStack> takes;

    public InputSlot(BlockEntity owner, Predicate<ItemStack> takes) {
        super(1);
        this.owner = owner;
        this.takes = takes;
    }

    public ItemStack stack() {
        return getStackInSlot(0);
    }

    /** For the machine itself. */
    public void use(int items) {
        setStackInSlot(0, stack().copyWithCount(stack().getCount() - items));
    }

    /** All of it, for players and when the block breaks. */
    public ItemStack takeAll() {
        ItemStack stack = stack();
        setStackInSlot(0, ItemStack.EMPTY);
        return stack;
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return this.takes.test(stack);
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        return ItemStack.EMPTY;
    }

    @Override
    protected void onContentsChanged(int slot) {
        this.owner.setChanged();
    }
}
