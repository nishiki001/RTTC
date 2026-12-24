package io.github.nishiki001.rttc.content.moon;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;

/** What waits in the return capsules for the next rocket. Kept here and not in the block, so that a rocket never has to load the place. */
final class FreightHolds extends SavedData {
    static final int ROWS = 3, SIZE = 9 * ROWS;
    private static final String FILE = "rttc_freight_holds";
    private static final Factory<FreightHolds> FACTORY = new Factory<>(FreightHolds::new, FreightHolds::load);

    /** There is one capsule for each launch site on each planet. */
    private record Place(GlobalPos home, Planet planet) {
        static final Codec<Place> CODEC = RecordCodecBuilder.create(i -> i.group(GlobalPos.CODEC.fieldOf("home").forGetter(Place::home),
                Codec.STRING.xmap(Planet::valueOf, Planet::name).fieldOf("planet").forGetter(Place::planet)).apply(i, Place::new));
    }

    private final Map<Place, SimpleContainer> holds = new HashMap<>();

    private FreightHolds() {}

    static FreightHolds of(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(FACTORY, FILE);
    }

    SimpleContainer hold(GlobalPos home, Planet planet) {
        return this.holds.computeIfAbsent(new Place(home, planet), place -> {
            SimpleContainer hold = new SimpleContainer(SIZE);
            hold.addListener(changed -> setDirty());
            return hold;
        });
    }

    /** The first ones of them, for a rocket that has room for so many stacks. */
    List<ItemStack> take(GlobalPos home, Planet planet, int most) {
        List<ItemStack> taken = new ArrayList<>();
        SimpleContainer hold = this.holds.get(new Place(home, planet));
        for (int slot = 0; hold != null && slot < SIZE && taken.size() < most; slot++) {
            ItemStack stack = hold.removeItemNoUpdate(slot);
            if (!stack.isEmpty()) {
                taken.add(stack);
            }
        }
        if (!taken.isEmpty()) {
            setDirty();
        }
        return taken;
    }

    static FreightHolds load(CompoundTag tag, HolderLookup.Provider registries) {
        FreightHolds holds = new FreightHolds();
        for (Tag entry : tag.getList("holds", Tag.TAG_COMPOUND)) {
            Place.CODEC.parse(NbtOps.INSTANCE, ((CompoundTag) entry).getCompound("place")).ifSuccess(place ->
                    ContainerHelper.loadAllItems((CompoundTag) entry, holds.hold(place.home, place.planet).getItems(), registries));
        }
        return holds;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        this.holds.forEach((place, hold) -> {
            if (!hold.isEmpty()) {
                CompoundTag entry = ContainerHelper.saveAllItems(new CompoundTag(), hold.getItems(), registries);
                entry.put("place", Place.CODEC.encodeStart(NbtOps.INSTANCE, place).getOrThrow());
                list.add(entry);
            }
        });
        tag.put("holds", list);
        return tag;
    }
}
