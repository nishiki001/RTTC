package io.github.nishiki001.rttc.content.qsd;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.function.ObjIntConsumer;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

/** Kinds of items with a number each, as data. The number can be larger than a stack. */
final class ItemCounts {
    private ItemCounts() {}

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
    static void load(ListTag list, HolderLookup.Provider registries, ObjIntConsumer<ItemStack> to) {
        for (Tag entry : list) {
            CompoundTag item = (CompoundTag) entry;
            ItemStack.parse(registries, item.getCompound("item")).ifPresent(kind -> to.accept(kind.copyWithCount(1), item.getInt("count")));
        }
    }
}
