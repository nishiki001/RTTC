package io.github.nishiki001.rttc.content.pipe;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenCustomHashMap;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackLinkedSet;

/** How many of each kind of item. A kind has a count of 1; the number can be larger than a stack. */
final class ItemCounts {
    private ItemCounts() {}

    static Object2IntMap<ItemStack> create() {
        return new Object2IntOpenCustomHashMap<>(ItemStackLinkedSet.TYPE_AND_TAG);
    }

    /** Also less than nothing. A kind of which there are none left is gone. */
    static void add(Object2IntMap<ItemStack> counts, ItemStack kind, int count) {
        if (count == 0 || kind.isEmpty()) {
            return;
        }
        int now = counts.getInt(kind) + count;
        if (now == 0) {
            counts.removeInt(kind);
        } else {
            counts.put(counts.containsKey(kind) ? kind : kind.copyWithCount(1), now);
        }
    }

    static int total(Object2IntMap<ItemStack> counts) {
        return counts.values().intStream().sum();
    }

    static ListTag save(Object2IntMap<ItemStack> counts, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        counts.object2IntEntrySet().forEach(entry -> {
            CompoundTag item = new CompoundTag();
            item.put("item", entry.getKey().save(registries));
            item.putInt("count", entry.getIntValue());
            list.add(item);
        });
        return list;
    }

    /** Leaves out what doesn't exist any more. */
    static void load(ListTag list, HolderLookup.Provider registries, Object2IntMap<ItemStack> to) {
        to.clear();
        for (Tag entry : list) {
            CompoundTag item = (CompoundTag) entry;
            ItemStack.parse(registries, item.getCompound("item")).ifPresent(kind -> add(to, kind, item.getInt("count")));
        }
    }
}
