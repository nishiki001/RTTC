package io.github.nishiki001.rttc.content.cultivator;

import io.github.nishiki001.rttc.registry.ModItems;
import java.util.Arrays;
import javax.annotation.Nullable;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/** What to plant in each quarter, then fertilizer, then the harvest. A quarter remembers what grows there when there is no more of it. */
public class CultivatorInventory extends ItemStackHandler {
    static final int FERTILIZER = Field.QUARTERS, OUTPUT = FERTILIZER + 1, OUTPUTS = 9, SLOTS = OUTPUT + OUTPUTS;
    /** Of one kind of thing, so that seeds don't fill all of it. */
    private static final int MOST_SLOTS = 3;

    private final Item[] plans = new Item[Field.QUARTERS];
    /** Fruit trees that are cut for their wood instead of picked. */
    private final boolean[] forWood = new boolean[Field.QUARTERS];
    private final Runnable changed;

    CultivatorInventory(Runnable changed) {
        super(SLOTS);
        this.changed = changed;
        Arrays.fill(this.plans, Items.AIR);
    }

    /** Air if there is none. */
    Item plan(int quarter) {
        return this.plans[quarter];
    }

    /** What a quarter becomes; null if there is no plan. */
    @Nullable
    Plan kind(int quarter) {
        return isForWood(quarter) ? Plan.FOREST : Plan.of(this.plans[quarter]);
    }

    boolean isForWood(int quarter) {
        return this.forWood[quarter] && Plan.canChoose(this.plans[quarter]);
    }

    /** Whether there was something to choose. */
    boolean switchWood(int quarter) {
        if (!Plan.canChoose(this.plans[quarter])) {
            return false;
        }
        this.forWood[quarter] = !this.forWood[quarter];
        this.changed.run();
        return true;
    }

    /** Only a player does that. */
    void forget(int quarter) {
        this.plans[quarter] = Items.AIR;
        this.forWood[quarter] = false;
        this.changed.run();
    }

    @Override
    protected void onContentsChanged(int slot) {
        if (slot < Field.QUARTERS && !getStackInSlot(slot).isEmpty()) {
            Item item = getStackInSlot(slot).getItem();
            this.forWood[slot] &= item == this.plans[slot];
            this.plans[slot] = item;
        }
        this.changed.run();
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return slot < Field.QUARTERS ? Plan.of(stack.getItem()) != null : slot == FERTILIZER && stack.is(ModItems.FERTILIZER);
    }

    /** What the machine has got: first to where it is planted, then to the rest. Returns what has no room. */
    ItemStack store(int quarter, ItemStack stack) {
        ItemStack rest = stack.is(this.plans[quarter]) ? insertItem(quarter, stack, false) : stack.copy();
        int slots = 0;
        for (int slot = OUTPUT; slot < SLOTS && !rest.isEmpty(); slot++) { // to the same first
            ItemStack there = getStackInSlot(slot);
            if (ItemStack.isSameItemSameComponents(there, rest)) {
                slots++;
                int moved = Math.min(rest.getCount(), there.getMaxStackSize() - there.getCount());
                if (moved > 0) {
                    rest.shrink(moved);
                    setStackInSlot(slot, there.copyWithCount(there.getCount() + moved));
                }
            }
        }
        for (int slot = OUTPUT; slot < SLOTS && slots < MOST_SLOTS && !rest.isEmpty(); slot++) {
            if (getStackInSlot(slot).isEmpty()) {
                slots++;
                setStackInSlot(slot, rest.split(rest.getMaxStackSize()));
            }
        }
        return rest;
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider registries) {
        CompoundTag tag = super.serializeNBT(registries);
        for (int i = 0; i < Field.QUARTERS; i++) {
            tag.putString("plan" + i, BuiltInRegistries.ITEM.getKey(this.plans[i]).toString());
            tag.putBoolean("wood" + i, this.forWood[i]);
        }
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider registries, CompoundTag tag) {
        super.deserializeNBT(registries, tag);
        for (int i = 0; i < Field.QUARTERS; i++) {
            this.plans[i] = BuiltInRegistries.ITEM.get(ResourceLocation.parse(tag.getString("plan" + i)));
            this.forWood[i] = tag.getBoolean("wood" + i);
        }
    }

    /** For pipes and hoppers: more of what is planted already and fertilizer in, the harvest out. */
    record Outside(CultivatorInventory items) implements IItemHandler {
        @Override
        public int getSlots() {
            return SLOTS;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return this.items.getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return isItemValid(slot, stack) ? this.items.insertItem(slot, stack, simulate) : stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot < OUTPUT ? ItemStack.EMPTY : this.items.extractItem(slot, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return this.items.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return this.items.isItemValid(slot, stack) && (slot >= Field.QUARTERS || stack.is(this.items.plan(slot)));
        }
    }
}
