package io.github.nishiki001.rttc.data;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.InvertedLootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.predicates.MatchTool;
import net.neoforged.neoforge.common.data.GlobalLootModifierProvider;
import net.neoforged.neoforge.common.loot.AddTableLootModifier;
import net.neoforged.neoforge.common.loot.LootTableIdCondition;

/** Our seeds in grass, next to vanilla's wheat seeds: a table of our own, and the loot modifiers that add it. */
final class ModGrassLoot {
    private static final ResourceKey<LootTable> SEEDS = ResourceKey.create(Registries.LOOT_TABLE, RTTC.id("seeds_from_grass"));
    private static final float CHANCE = 0.06F; // wheat seeds: 0.125

    private ModGrassLoot() {}

    record Table(HolderLookup.Provider registries) implements LootTableSubProvider {
        @Override
        public void generate(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> output) {
            output.accept(SEEDS, LootTable.lootTable().withPool(seed(ModItems.FLAX_SEEDS)).withPool(seed(ModItems.RICE)));
        }

        private static LootPool.Builder seed(ItemLike item) {
            return LootPool.lootPool().add(LootItem.lootTableItem(item).when(LootItemRandomChanceCondition.randomChance(CHANCE)));
        }
    }

    static final class Modifiers extends GlobalLootModifierProvider {
        Modifiers(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
            super(output, registries, RTTC.MODID);
        }

        @Override
        protected void start() {
            for (Block grass : new Block[] {Blocks.SHORT_GRASS, Blocks.TALL_GRASS}) {
                add("seeds_from_" + BuiltInRegistries.BLOCK.getKey(grass).getPath(),
                        new AddTableLootModifier(new LootItemCondition[] {
                                LootTableIdCondition.builder(grass.getLootTable().location()).build(),
                                InvertedLootItemCondition.invert(MatchTool.toolMatches(ItemPredicate.Builder.item().of(Items.SHEARS))).build()}, SEEDS));
            }
        }
    }
}
