package io.github.nishiki001.rttc.hearth;

import io.github.nishiki001.rttc.registry.ModItems;
import io.github.nishiki001.rttc.registry.ModTags;
import java.util.function.Supplier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/** What a hearth burns. All of them burn equally long. */
public enum HearthFuel {
    CHARCOAL(ModTags.HEARTH_FUEL, () -> Items.CHARCOAL),
    COKE(ModTags.COKE, () -> ModItems.COKE.get());

    public final TagKey<Item> tag;
    private final Supplier<Item> item;

    HearthFuel(TagKey<Item> tag, Supplier<Item> item) {
        this.tag = tag;
        this.item = item;
    }

    /** What it is called, and what is left in the bar when the hearth is taken down. */
    public Item item() {
        return this.item.get();
    }
}
