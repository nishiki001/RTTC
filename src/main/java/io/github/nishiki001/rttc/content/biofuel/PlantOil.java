package io.github.nishiki001.rttc.content.biofuel;

import com.mojang.serialization.Codec;
import io.github.nishiki001.rttc.RTTC;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.datamaps.DataMapType;

/** How much oil a seed press gets out of a seed, in mB. A data map, so packs can add more. */
public final class PlantOil {
    private static final Codec<Integer> CODEC = ExtraCodecs.POSITIVE_INT;
    public static final DataMapType<Item, Integer> MAP = DataMapType.builder(RTTC.id("plant_oil"), Registries.ITEM, CODEC).synced(CODEC, false).build();

    private PlantOil() {}

    /** 0 if there is none in it. */
    public static int of(ItemStack stack) {
        Integer amount = stack.getItemHolder().getData(MAP);
        return amount == null ? 0 : amount;
    }
}
