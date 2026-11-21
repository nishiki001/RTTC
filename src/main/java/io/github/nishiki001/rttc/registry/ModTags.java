package io.github.nishiki001.rttc.registry;

import io.github.nishiki001.rttc.RTTC;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

/** RTTC's own tags. Contents come from datagen. */
public final class ModTags {
    /** Blocks that may cover a charcoal pit (dirt-like, sand, gravel, clay, stone). */
    public static final TagKey<Block> CHARCOAL_PIT_COVER = TagKey.create(Registries.BLOCK, RTTC.id("charcoal_pit_cover"));
    /** What the bloomery smelts into iron ingots (raw iron, iron ores). */
    public static final TagKey<Item> BLOOMERY_ORES = TagKey.create(Registries.ITEM, RTTC.id("bloomery_ores"));
    /** What the bloomery burns (coal and charcoal). */
    public static final TagKey<Item> BLOOMERY_FUEL = TagKey.create(Registries.ITEM, RTTC.id("bloomery_fuel"));

    private ModTags() {}
}
