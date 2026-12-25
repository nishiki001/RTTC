package io.github.nishiki001.rttc.content.weight;

import io.github.nishiki001.rttc.RTTC;
import com.mojang.serialization.Codec;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.datamaps.DataMapType;

/** How heavy a block is as a weight; stone is 1. A data map, so that packs can add blocks. */
public record Heaviness(int value) {
    public static final Codec<Heaviness> CODEC = ExtraCodecs.POSITIVE_INT.xmap(Heaviness::new, Heaviness::value);
    public static final DataMapType<Item, Heaviness> MAP = DataMapType.builder(RTTC.id("heaviness"), Registries.ITEM, CODEC).build();

    /** 0 for what is no weight. */
    public static int of(ItemStack stack) {
        Heaviness heaviness = stack.getItem() instanceof BlockItem ? stack.getItemHolder().getData(MAP) : null;
        return heaviness == null ? 0 : heaviness.value;
    }
}
