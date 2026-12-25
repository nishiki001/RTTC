package io.github.nishiki001.rttc.content.crystal;

import io.github.nishiki001.rttc.RTTC;
import javax.annotation.Nullable;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.datamaps.DataMapType;

/** What a crystal vat makes of a seed: how many pieces a whole crystal is, what each of its {@link CrystalVatBlockEntity#STEPS steps} costs in J, and its colour. A data map, so packs can add more. */
public record CrystalGrowth(int most, int joules, int color) {
    private static final Codec<CrystalGrowth> CODEC = RecordCodecBuilder.create(i -> i.group(ExtraCodecs.POSITIVE_INT.fieldOf("most").forGetter(CrystalGrowth::most),
            ExtraCodecs.POSITIVE_INT.fieldOf("joules").forGetter(CrystalGrowth::joules), Codec.INT.fieldOf("color").forGetter(CrystalGrowth::color)).apply(i, CrystalGrowth::new));
    public static final DataMapType<Item, CrystalGrowth> MAP = DataMapType.builder(RTTC.id("crystal_growth"), Registries.ITEM, CODEC).synced(CODEC, false).build();

    @Nullable
    static CrystalGrowth of(ItemStack seed) {
        return seed.getItemHolder().getData(MAP);
    }

    /** The larger it is, the more grows in a step: halfway it is a quarter of the whole. */
    int pieces(int steps) {
        return this.most * steps * steps / (CrystalVatBlockEntity.STEPS * CrystalVatBlockEntity.STEPS);
    }
}
