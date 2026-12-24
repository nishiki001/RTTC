package io.github.nishiki001.rttc.content.qsd;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntMaps;
import it.unimi.dsi.fastutil.objects.Object2IntOpenCustomHashMap;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackLinkedSet;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * What is in one quantum storage device, in a file of its own like vanilla's maps. The terminal only knows its number, also as an item, so that however much is
 * in it, nothing has to be dropped and nothing can be there twice.
 */
final class QuantumStore extends SavedData {
    private static final Factory<QuantumStore> FACTORY = new Factory<>(QuantumStore::new, QuantumStore::load);

    private final Object2IntMap<ItemStack> counts = new Object2IntOpenCustomHashMap<>(ItemStackLinkedSet.TYPE_AND_TAG);
    private int total;
    /** The one terminal that may open it, or null while that is an item. */
    @Nullable
    private GlobalPos owner;

    private QuantumStore() {}

    static QuantumStore of(MinecraftServer server, UUID id) {
        return server.overworld().getDataStorage().computeIfAbsent(FACTORY, "rttc_quantum_store_" + id);
    }

    @Nullable
    GlobalPos owner() {
        return this.owner;
    }

    void setOwner(@Nullable GlobalPos owner) {
        this.owner = owner;
        setDirty();
    }

    Object2IntMap<ItemStack> counts() {
        return Object2IntMaps.unmodifiable(this.counts);
    }

    int total() {
        return this.total;
    }

    int kinds() {
        return this.counts.size();
    }

    int count(ItemStack kind) {
        return this.counts.getInt(kind);
    }

    /** Returns how many it has taken, with room for so many items of so many kinds. There may be more already, if units have been taken out. */
    int put(ItemStack stack, int items, int kinds) {
        int taken = room(stack, items, kinds);
        if (taken > 0) {
            add(this.counts.containsKey(stack) ? stack : stack.copyWithCount(1), taken);
        }
        return taken;
    }

    int room(ItemStack stack, int items, int kinds) {
        return this.counts.containsKey(stack) || this.counts.size() < kinds ? Math.clamp(items - (long) this.total, 0, stack.getCount()) : 0;
    }

    private void add(ItemStack kind, int count) {
        this.counts.mergeInt(kind, count, Integer::sum);
        this.total += count;
        setDirty();
    }

    /** Returns how many it has given, at most as many as there are. */
    int take(ItemStack kind, int most) {
        int there = this.counts.getInt(kind), taken = Math.min(there, most);
        if (taken > 0) {
            this.total -= taken;
            if (taken == there) {
                this.counts.removeInt(kind);
            } else {
                this.counts.put(kind, there - taken);
            }
            setDirty();
        }
        return taken;
    }

    static QuantumStore load(CompoundTag tag, HolderLookup.Provider registries) {
        QuantumStore store = new QuantumStore();
        for (Tag entry : tag.getList("items", Tag.TAG_COMPOUND)) {
            CompoundTag item = (CompoundTag) entry;
            ItemStack.parse(registries, item.getCompound("item")).ifPresent(kind -> store.add(kind.copyWithCount(1), item.getInt("count")));
        }
        store.owner = GlobalPos.CODEC.parse(NbtOps.INSTANCE, tag.get("owner") == null ? new CompoundTag() : tag.get("owner")).result().orElse(null);
        store.setDirty(false);
        return store;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        this.counts.object2IntEntrySet().forEach(entry -> {
            CompoundTag item = new CompoundTag();
            item.put("item", entry.getKey().save(registries));
            item.putInt("count", entry.getIntValue());
            list.add(item);
        });
        tag.put("items", list);
        if (this.owner != null) {
            tag.put("owner", GlobalPos.CODEC.encodeStart(NbtOps.INSTANCE, this.owner).getOrThrow());
        }
        return tag;
    }
}
