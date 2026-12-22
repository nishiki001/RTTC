package io.github.nishiki001.rttc.data;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.function.BiConsumer;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;

/** What advancements give. */
record ModRewards(HolderLookup.Provider registries) implements LootTableSubProvider {
    /** With the first log. */
    static final ResourceKey<LootTable> MANUAL = ResourceKey.create(Registries.LOOT_TABLE, RTTC.id("rewards/manual"));

    @Override
    public void generate(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> output) {
        output.accept(MANUAL, LootTable.lootTable().withPool(LootPool.lootPool().add(LootItem.lootTableItem(ModItems.MANUAL))));
    }
}
