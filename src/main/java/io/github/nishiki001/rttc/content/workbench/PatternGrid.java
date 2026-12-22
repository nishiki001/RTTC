package io.github.nishiki001.rttc.content.workbench;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;

/** A crafting grid that remembers what lay where, so that more of the same finds its way back. On both sides: the client gets the memory through the menu. */
public class PatternGrid extends SimpleContainer implements IItemHandler {
    public static final int WIDTH = 3, SIZE = WIDTH * WIDTH;

    /** One of everything. Never empty where something lies. */
    final SimpleContainer memory = new SimpleContainer(SIZE);

    public PatternGrid() {
        super(SIZE);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (!stack.isEmpty() && !belongs(slot, stack)) {
            this.memory.setItem(slot, stack.copyWithCount(1));
        }
        super.setItem(slot, stack);
    }

    void forget(int slot) {
        this.memory.setItem(slot, getItem(slot).copyWithCount(1));
        setChanged();
    }

    /** Whether there is something wherever there should be, and at least one thing at all. */
    boolean isFilled() {
        for (int i = 0; i < SIZE; i++) {
            if (getItem(i).isEmpty() && !this.memory.getItem(i).isEmpty()) {
                return false;
            }
        }
        return !isEmpty();
    }

    boolean remembers(ItemStack stack) {
        return this.memory.hasAnyMatching(s -> isSame(s, stack));
    }

    private boolean belongs(int slot, ItemStack stack) {
        return isSame(stack, this.memory.getItem(slot));
    }

    /** One tool is as good as another, however much it has been used. */
    private static boolean isSame(ItemStack a, ItemStack b) {
        return ItemStack.isSameItemSameComponents(a, b) || ItemStack.isSameItem(a, b) && a.isDamageableItem() && ItemStack.isSameItemSameComponents(unused(a), unused(b));
    }

    private static ItemStack unused(ItemStack stack) {
        ItemStack unused = stack.copy();
        unused.setDamageValue(0);
        return unused;
    }

    /** Spreads it evenly over the places where it belongs. Returns what has no room; the given stack stays as it is. */
    ItemStack fill(ItemStack stack, boolean simulate) {
        int left = stack.getCount(), most = getMaxStackSize(stack);
        for (int i = 0; simulate && i < SIZE; i++) {
            left -= belongs(i, stack) ? most - getItem(i).getCount() : 0;
        }
        while (!simulate && left > 0) {
            int best = -1;
            for (int i = 0; i < SIZE; i++) {
                if (belongs(i, stack) && getItem(i).getCount() < most && (best < 0 || getItem(i).getCount() < getItem(best).getCount())) {
                    best = i;
                }
            }
            if (best < 0) {
                break;
            }
            super.setItem(best, stack.copyWithCount(getItem(best).getCount() + 1));
            left--;
        }
        return stack.copyWithCount(Math.max(0, left));
    }

    void save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.put("memory", ContainerHelper.saveAllItems(new CompoundTag(), this.memory.getItems(), registries));
        tag.put("grid", ContainerHelper.saveAllItems(new CompoundTag(), getItems(), registries));
    }

    void load(CompoundTag tag, HolderLookup.Provider registries) {
        load(this.memory.getItems(), tag.getCompound("memory"), registries);
        load(getItems(), tag.getCompound("grid"), registries);
    }

    private static void load(NonNullList<ItemStack> items, CompoundTag tag, HolderLookup.Provider registries) {
        items.clear();
        ContainerHelper.loadAllItems(tag, items, registries);
    }

    // for hoppers and pipes: whatever the slot, it goes where it belongs; and nothing comes out again

    @Override
    public int getSlots() {
        return SIZE;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return getItem(slot);
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        return stack.isEmpty() ? ItemStack.EMPTY : fill(stack, simulate);
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        return ItemStack.EMPTY;
    }

    @Override
    public int getSlotLimit(int slot) {
        return getMaxStackSize();
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return remembers(stack);
    }
}
