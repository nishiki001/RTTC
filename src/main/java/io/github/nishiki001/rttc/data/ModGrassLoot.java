package io.github.nishiki001.rttc.data;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.Arrays;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import java.util.stream.Stream;
import net.minecraft.advancements.critereon.BlockPredicate;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.LocationPredicate;
import net.minecraft.advancements.critereon.StatePropertiesPredicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.storage.loot.IntRange;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.AllOfCondition;
import net.minecraft.world.level.storage.loot.predicates.AnyOfCondition;
import net.minecraft.world.level.storage.loot.predicates.InvertedLootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LocationCheck;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.predicates.MatchTool;
import net.minecraft.world.level.storage.loot.predicates.TimeCheck;
import net.neoforged.neoforge.common.data.GlobalLootModifierProvider;
import net.neoforged.neoforge.common.loot.AddTableLootModifier;
import net.neoforged.neoforge.common.loot.LootTableIdCondition;

/** Our seeds in grass, next to vanilla's wheat seeds, and coffee, tea and fruit in leaves and ferns: a table of our own, and the loot modifiers that add it. */
final class ModGrassLoot {
    private static final ResourceKey<LootTable> SEEDS = ResourceKey.create(Registries.LOOT_TABLE, RTTC.id("seeds_from_grass"));
    private static final ResourceKey<LootTable> COFFEE = ResourceKey.create(Registries.LOOT_TABLE, RTTC.id("coffee_from_leaves"));
    private static final ResourceKey<LootTable> MANGO = ResourceKey.create(Registries.LOOT_TABLE, RTTC.id("mango_from_leaves"));
    private static final ResourceKey<LootTable> LEMON = ResourceKey.create(Registries.LOOT_TABLE, RTTC.id("lemon_from_leaves"));
    private static final ResourceKey<LootTable> TEA = ResourceKey.create(Registries.LOOT_TABLE, RTTC.id("tea_from_ferns"));
    private static final ResourceKey<LootTable> PEPPER = ResourceKey.create(Registries.LOOT_TABLE, RTTC.id("pepper_from_roots"));
    private static final int DUSK = 13000, DAWN = 23000, DAY = 24000;
    private static final float CHANCE = 0.06F, COFFEE_CHANCE = 0.04F, FRUIT_CHANCE = 0.02F, TEA_CHANCE = 0.12F; // wheat seeds: 0.125

    private ModGrassLoot() {}

    record Table(HolderLookup.Provider registries) implements LootTableSubProvider {
        @Override
        public void generate(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> output) {
            output.accept(SEEDS, LootTable.lootTable().withPool(seed(ModItems.FLAX_SEEDS, CHANCE)).withPool(seed(ModItems.RICE, CHANCE)).withPool(seed(ModItems.RAPESEED, CHANCE)).withPool(seed(ModItems.MAIZE, CHANCE))
                    .withPool(seed(ModItems.MOONBELL, CHANCE).when(TimeCheck.time(IntRange.range(DUSK, DAWN)).setPeriod(DAY)))
                    .withPool(seed(ModItems.SLIME_BULB, CHANCE).when(LocationCheck.checkLocation(LocationPredicate.Builder.location().setBiomes(
                            HolderSet.direct(Stream.of(Biomes.SWAMP, Biomes.MANGROVE_SWAMP).map(this.registries.lookupOrThrow(Registries.BIOME)::getOrThrow).toList()))))));
            output.accept(PEPPER, LootTable.lootTable().withPool(seed(ModItems.FIRE_PEPPER, CHANCE)));
            output.accept(MANGO, LootTable.lootTable().withPool(seed(ModItems.MANGO, FRUIT_CHANCE)));
            output.accept(LEMON, LootTable.lootTable().withPool(seed(ModItems.LEMON, FRUIT_CHANCE)));
            output.accept(TEA, LootTable.lootTable().withPool(seed(ModItems.TEA_LEAVES, TEA_CHANCE)));
            output.accept(COFFEE, LootTable.lootTable().withPool(seed(ModItems.COFFEE_BEANS, COFFEE_CHANCE)));
        }

        private static LootPool.Builder seed(ItemLike item, float chance) {
            return LootPool.lootPool().add(LootItem.lootTableItem(item).when(LootItemRandomChanceCondition.randomChance(chance)));
        }
    }

    static final class Modifiers extends GlobalLootModifierProvider {
        Modifiers(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
            super(output, registries, RTTC.MODID);
        }

        @Override
        protected void start() {
            seeds("coffee_from_jungle_leaves", COFFEE, Blocks.JUNGLE_LEAVES);
            seeds("mango_from_jungle_leaves", MANGO, Blocks.JUNGLE_LEAVES);
            seeds("lemon_from_birch_leaves", LEMON, Blocks.BIRCH_LEAVES);
            seeds("pepper_from_crimson_roots", PEPPER, Blocks.CRIMSON_ROOTS);
            seeds("tea_from_ferns", TEA, Blocks.FERN);
            seeds("seeds_from_short_grass", SEEDS, Blocks.SHORT_GRASS);
            seeds("seeds_from_tall_grass", SEEDS, Blocks.TALL_GRASS, AnyOfCondition.anyOf(whole(DoubleBlockHalf.LOWER, 1), whole(DoubleBlockHalf.UPPER, -1)).build());
        }

        private void seeds(String name, ResourceKey<LootTable> table, Block grass, LootItemCondition... more) {
            LootItemCondition[] conditions = Arrays.copyOf(more, more.length + 2);
            conditions[more.length] = LootTableIdCondition.builder(grass.getLootTable().location()).build();
            conditions[more.length + 1] = InvertedLootItemCondition.invert(MatchTool.toolMatches(ItemPredicate.Builder.item().of(Items.SHEARS))).build();
            add(name, new AddTableLootModifier(conditions, table));
        }

        /** Both halves of tall grass roll their loot, one after the other. Like vanilla, only the one that goes while the other still stands counts. */
        private static LootItemCondition.Builder whole(DoubleBlockHalf half, int other) {
            return AllOfCondition.allOf(LootItemBlockStatePropertyCondition.hasBlockStateProperties(Blocks.TALL_GRASS).setProperties(half(half)),
                    LocationCheck.checkLocation(LocationPredicate.Builder.location().setBlock(BlockPredicate.Builder.block().of(Blocks.TALL_GRASS)
                            .setProperties(half(half.getOtherHalf()))), new BlockPos(0, other, 0)));
        }

        private static StatePropertiesPredicate.Builder half(DoubleBlockHalf half) {
            return StatePropertiesPredicate.Builder.properties().hasProperty(DoublePlantBlock.HALF, half);
        }
    }
}
