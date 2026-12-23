package io.github.nishiki001.rttc.content.parcel;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.nishiki001.rttc.RTTC;
import java.util.Comparator;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.datamaps.DataMapType;

/** What somebody may order, how much of it, and what they pay. A data map on items, so packs can change it. */
public record ParcelOrder(int count, int emeralds) {
    public static final Codec<ParcelOrder> CODEC = RecordCodecBuilder.create(i -> i.group(
            ExtraCodecs.POSITIVE_INT.fieldOf("count").forGetter(ParcelOrder::count), ExtraCodecs.POSITIVE_INT.fieldOf("emeralds").forGetter(ParcelOrder::emeralds)).apply(i, ParcelOrder::new));
    public static final DataMapType<Item, ParcelOrder> MAP = DataMapType.builder(RTTC.id("parcel_orders"), Registries.ITEM, CODEC).build();

    /** Any but the last one, or null if there are no orders at all. */
    @Nullable
    static Item pick(RandomSource random, @Nullable Item last) {
        List<Item> items = BuiltInRegistries.ITEM.getDataMap(MAP).keySet().stream().sorted(Comparator.comparing(ResourceKey::location)).map(BuiltInRegistries.ITEM::get).filter(item -> item != last).toList();
        if (items.isEmpty()) {
            return last != null && of(last) != null ? last : null;
        }
        return items.get(random.nextInt(items.size()));
    }

    @Nullable
    static ParcelOrder of(Item item) {
        return item.builtInRegistryHolder().getData(MAP);
    }
}
