package io.github.nishiki001.rttc.content.bees;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/** Swarms, then frames, then combs. The same on both sides of the screen. */
public class HiveInventory extends ItemStackHandler {
    private final HiveTier tier;

    public HiveInventory(HiveTier tier) {
        super(tier.inputs() + tier.outputs);
        this.tier = tier;
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return slot < this.tier.swarms ? stack.getItem() instanceof SwarmItem : slot < this.tier.inputs() && stack.getItem() instanceof FrameItem;
    }

    @Override
    public int getSlotLimit(int slot) {
        return slot < this.tier.inputs() ? 1 : super.getSlotLimit(slot);
    }

    /** What comes out of the hive itself; all of it or nothing. */
    boolean store(ItemStack stack) {
        for (int pass = 0; pass < 2; pass++) { // to the same first
            for (int slot = this.tier.inputs(); slot < getSlots(); slot++) {
                ItemStack there = getStackInSlot(slot);
                if (pass == 1 ? there.isEmpty() : ItemStack.isSameItemSameComponents(there, stack) && there.getCount() + stack.getCount() <= there.getMaxStackSize()) {
                    setStackInSlot(slot, stack.copyWithCount(there.getCount() + stack.getCount()));
                    return true;
                }
            }
        }
        return false;
    }

    /** For pipes and hoppers: swarms and frames in, everything else out. */
    public record Outside(HiveInventory items) implements IItemHandler {
        @Override
        public int getSlots() {
            return this.items.getSlots();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return this.items.getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return this.items.insertItem(slot, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot < this.items.tier.inputs() ? ItemStack.EMPTY : this.items.extractItem(slot, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return this.items.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return this.items.isItemValid(slot, stack);
        }
    }
}
