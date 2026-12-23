package io.github.nishiki001.rttc.content.export;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.nishiki001.rttc.RTTC;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.registries.datamaps.DataMapType;

/** How much of something is ordered at once, in pieces or buckets, what all of it pays, and from which rank on. Data maps on items and fluids, so packs can change them. */
public record ExportGoods(int count, int emeralds, int rank) {
    public static final Codec<ExportGoods> CODEC = RecordCodecBuilder.create(i -> i.group(ExtraCodecs.POSITIVE_INT.fieldOf("count").forGetter(ExportGoods::count),
            ExtraCodecs.POSITIVE_INT.fieldOf("emeralds").forGetter(ExportGoods::emeralds), ExtraCodecs.POSITIVE_INT.fieldOf("rank").forGetter(ExportGoods::rank)).apply(i, ExportGoods::new));
    public static final DataMapType<Item, ExportGoods> ITEMS = DataMapType.builder(RTTC.id("export_goods"), Registries.ITEM, CODEC).build();
    public static final DataMapType<Fluid, ExportGoods> FLUIDS = DataMapType.builder(RTTC.id("export_goods"), Registries.FLUID, CODEC).build();
}
