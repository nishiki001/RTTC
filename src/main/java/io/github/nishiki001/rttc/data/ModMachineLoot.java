package io.github.nishiki001.rttc.data;

import io.github.nishiki001.rttc.content.dredge.DredgeBlockEntity;
import io.github.nishiki001.rttc.content.export.ExportDepotBlockEntity;
import io.github.nishiki001.rttc.content.laser.CoreLaserBlockEntity;
import io.github.nishiki001.rttc.content.moon.Planet;
import io.github.nishiki001.rttc.content.raid.RaidSirenBlockEntity;
import io.github.nishiki001.rttc.content.seafloor.MineralTrapBlockEntity;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer;
import net.minecraft.world.level.storage.loot.functions.EnchantRandomlyFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

/** What the core laser finds in each dimension, where one of another mod only needs a table with the right name, what the export depot gives as a present, and the spoils of a raid. */
record ModMachineLoot(HolderLookup.Provider registries) implements LootTableSubProvider {
    @Override
    public void generate(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> output) {
        output.accept(CoreLaserBlockEntity.table(Level.OVERWORLD), table(new Ore(Items.COAL, 200, 1, 2), new Ore(Items.RAW_IRON, 220, 1, 1), new Ore(Items.RAW_COPPER, 160, 1, 2),
                new Ore(ModItems.RAW_TIN, 120, 1, 1), new Ore(Items.REDSTONE, 100, 3, 5), new Ore(Items.LAPIS_LAZULI, 50, 3, 6), new Ore(Items.RAW_GOLD, 60, 1, 1),
                new Ore(Items.DIAMOND, 20, 1, 1), new Ore(Items.EMERALD, 10, 1, 1), new Ore(ModItems.RAW_URANIUM, 20, 1, 1)));
        output.accept(MineralTrapBlockEntity.TABLE, table(new Ore(Items.RAW_COPPER, 40, 1, 1), new Ore(Items.RAW_IRON, 30, 1, 1), new Ore(ModItems.RAW_TIN, 12, 1, 1), new Ore(ModItems.SULPHUR, 12, 1, 2), new Ore(Items.RAW_GOLD, 6, 1, 1)));
        output.accept(DredgeBlockEntity.RIVER, table(new Ore(Items.CLAY_BALL, 350, 2, 4), new Ore(Items.GRAVEL, 250, 1, 2), new Ore(Items.SAND, 250, 1, 2), new Ore(Items.GOLD_NUGGET, 50, 1, 3),
                new Ore(Items.IRON_NUGGET, 40, 1, 3), new Ore(Items.BONE, 40, 1, 1), new Ore(ModBlocks.PEAT, 20, 1, 2)));
        output.accept(DredgeBlockEntity.SEA, table(new Ore(Items.SAND, 400, 1, 2), new Ore(Items.GRAVEL, 250, 1, 2), new Ore(Items.CLAY_BALL, 170, 2, 4), new Ore(Items.PRISMARINE_SHARD, 100, 1, 3),
                new Ore(Items.PRISMARINE_CRYSTALS, 55, 1, 2), new Ore(Items.NAUTILUS_SHELL, 15, 1, 1), new Ore(Items.WET_SPONGE, 9, 1, 1), new Ore(Items.HEART_OF_THE_SEA, 1, 1, 1)));
        for (int rank = 1; rank <= 5; rank++) {
            output.accept(ExportDepotBlockEntity.presents(rank), presents(rank));
        }
        for (int tier = 1; tier <= 3; tier++) {
            output.accept(RaidSirenBlockEntity.table(tier), spoils(tier));
        }
        output.accept(CoreLaserBlockEntity.table(Level.NETHER), table(new Ore(Items.QUARTZ, 200, 2, 4), new Ore(Items.RAW_GOLD, 60, 1, 1), new Ore(Items.GLOWSTONE_DUST, 80, 2, 4),
                new Ore(Items.MAGMA_CREAM, 30, 1, 1), new Ore(Items.BLAZE_POWDER, 20, 1, 1), new Ore(Items.ANCIENT_DEBRIS, 1, 1, 1)));
        output.accept(CoreLaserBlockEntity.table(Level.END), table(new Ore(Items.END_STONE, 200, 1, 4), new Ore(Items.OBSIDIAN, 100, 1, 1), new Ore(Items.ENDER_PEARL, 40, 1, 1),
                new Ore(Items.SHULKER_SHELL, 2, 1, 1)));
        output.accept(CoreLaserBlockEntity.table(Planet.MOON.level), table(new Ore(Items.RAW_IRON, 100, 1, 1), new Ore(ModItems.MOON_CHEESE, 60, 1, 2), new Ore(ModItems.TITANIUM_DUST, 60, 1, 1),
                new Ore(ModItems.LITHIUM, 30, 1, 1), new Ore(ModItems.MOON_CRYSTAL, 10, 1, 1)));
        output.accept(CoreLaserBlockEntity.table(Planet.MARS.level), table(new Ore(Items.RAW_IRON, 200, 1, 2), new Ore(ModItems.RAW_NIOBIUM, 60, 1, 1), new Ore(Items.RAW_GOLD, 40, 1, 1),
                new Ore(Items.REDSTONE, 60, 3, 5), new Ore(Items.DIAMOND, 10, 1, 1)));
    }

    /** Only what one can't make, or hardly: goods of this rank, and about every third time one of our records, up to those of this rank. */
    private static LootTable.Builder presents(int rank) {
        List<LootPoolSingletonContainer.Builder<?>> goods = switch (rank) {
            case 1 -> List.of(item(Items.EXPERIENCE_BOTTLE, 16, 32), item(Items.NAME_TAG, 2, 3), item(Items.SADDLE, 1, 1), item(Items.GOLDEN_APPLE, 2, 4));
            case 2 -> List.of(item(Items.EXPERIENCE_BOTTLE, 16, 32), item(Items.NAME_TAG, 2, 3), item(Items.GOLDEN_APPLE, 2, 4), item(Items.NAUTILUS_SHELL, 2, 5), item(Items.SPONGE, 4, 8), item(Items.TRIDENT, 1, 1));
            case 3 -> List.of(item(Items.HEART_OF_THE_SEA, 1, 1), item(Items.ECHO_SHARD, 3, 6), item(Items.TRIDENT, 1, 1));
            case 4 -> List.of(item(Items.ENCHANTED_GOLDEN_APPLE, 1, 1), item(Items.WITHER_SKELETON_SKULL, 1, 1), item(Items.SHULKER_SHELL, 2, 4));
            default -> List.of(item(Items.NETHER_STAR, 1, 1), item(Items.ELYTRA, 1, 1), item(Items.DRAGON_HEAD, 1, 1), item(Items.ENCHANTED_GOLDEN_APPLE, 2, 4), item(Items.HEAVY_CORE, 1, 1));
        };
        int records = ExportDepotBlockEntity.records(rank);
        LootPool.Builder pool = LootPool.lootPool().setRolls(ConstantValue.exactly(2));
        goods.forEach(entry -> pool.add(entry.setWeight(2 * records)));
        ModItems.RECORDS.subList(0, records).forEach(record -> pool.add(item(record, 1, 1).setWeight(goods.size())));
        return LootTable.lootTable().withPool(pool);
    }

    /** Something to shoot with, something to fight with, and what one can't make. */
    private LootTable.Builder spoils(int tier) {
        LootPool.Builder pool = LootPool.lootPool().setRolls(ConstantValue.exactly(1 + tier)).add(LootItem.lootTableItem(Items.BOOK).setWeight(3).apply(EnchantRandomlyFunction.randomApplicableEnchantment(this.registries)));
        switch (tier) {
            case 1 -> pool.add(item(Items.GOLDEN_APPLE, 1, 2)).add(item(Items.NAME_TAG, 1, 2)).add(item(Items.SADDLE, 1, 1)).add(item(Items.IRON_INGOT, 6, 14)).add(item(Items.ENDER_PEARL, 1, 3));
            case 2 -> pool.add(item(Items.DIAMOND, 1, 3)).add(item(Items.GOLDEN_APPLE, 2, 4)).add(item(Items.BLAZE_ROD, 2, 5)).add(item(Items.ENDER_PEARL, 3, 6)).add(item(Items.CROSSBOW, 1, 1)).add(item(Items.EMERALD, 4, 9));
            default -> pool.add(item(Items.DIAMOND, 3, 7)).add(item(Items.ENCHANTED_GOLDEN_APPLE, 1, 1)).add(item(Items.WITHER_SKELETON_SKULL, 1, 1)).add(item(Items.TRIDENT, 1, 1));
        }
        return LootTable.lootTable().withPool(pool).withPool(LootPool.lootPool().add(item(ModItems.BULLET, 8 * tier, 16 * tier))).withPool(LootPool.lootPool().add(item(Items.EXPERIENCE_BOTTLE, 4 * tier, 8 * tier)));
    }

    private static LootPoolSingletonContainer.Builder<?> item(ItemLike item, int least, int most) {
        LootPoolSingletonContainer.Builder<?> entry = LootItem.lootTableItem(item);
        return most == 1 ? entry : entry.apply(SetItemCountFunction.setCount(UniformGenerator.between(least, most)));
    }

    private record Ore(ItemLike item, int weight, int least, int most) {}

    private static LootTable.Builder table(Ore... ores) {
        LootPool.Builder pool = LootPool.lootPool();
        for (Ore ore : ores) {
            pool.add(item(ore.item, ore.least, ore.most).setWeight(ore.weight));
        }
        return LootTable.lootTable().withPool(pool);
    }
}
