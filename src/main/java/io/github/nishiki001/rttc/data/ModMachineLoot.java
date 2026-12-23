package io.github.nishiki001.rttc.data;

import io.github.nishiki001.rttc.content.export.ExportDepotBlockEntity;
import io.github.nishiki001.rttc.content.laser.CoreLaserBlockEntity;
import io.github.nishiki001.rttc.content.moon.Planet;
import io.github.nishiki001.rttc.content.raid.RaidSirenBlockEntity;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.function.BiConsumer;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer;
import net.minecraft.world.level.storage.loot.entries.TagEntry;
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

    /** Only what one can't make, or hardly. */
    private static LootTable.Builder presents(int rank) {
        LootPool.Builder pool = LootPool.lootPool().setRolls(ConstantValue.exactly(2));
        switch (rank) {
            case 1 -> pool.add(TagEntry.expandTag(ItemTags.CREEPER_DROP_MUSIC_DISCS));
            case 2 -> pool.add(TagEntry.expandTag(ItemTags.CREEPER_DROP_MUSIC_DISCS)).add(item(Items.NAUTILUS_SHELL, 2, 5)).add(item(Items.SPONGE, 4, 8)).add(item(Items.TRIDENT, 1, 1));
            case 3 -> pool.add(item(Items.HEART_OF_THE_SEA, 1, 1)).add(item(Items.TOTEM_OF_UNDYING, 1, 1)).add(item(Items.ECHO_SHARD, 3, 6)).add(item(Items.TRIDENT, 1, 1));
            case 4 -> pool.add(item(Items.ENCHANTED_GOLDEN_APPLE, 1, 1)).add(item(Items.WITHER_SKELETON_SKULL, 1, 1)).add(item(Items.SHULKER_SHELL, 2, 4)).add(item(Items.TOTEM_OF_UNDYING, 1, 2));
            default -> pool.add(item(Items.NETHER_STAR, 1, 1)).add(item(Items.ELYTRA, 1, 1)).add(item(Items.DRAGON_HEAD, 1, 1)).add(item(Items.ENCHANTED_GOLDEN_APPLE, 2, 4)).add(item(Items.HEAVY_CORE, 1, 1));
        }
        if (rank <= 2) {
            pool.add(item(Items.EXPERIENCE_BOTTLE, 16, 32)).add(item(Items.NAME_TAG, 2, 3)).add(item(Items.SADDLE, 1, 1)).add(item(Items.GOLDEN_APPLE, 2, 4));
        }
        return LootTable.lootTable().withPool(pool);
    }

    /** Something to shoot with, something to fight with, and what one can't make. */
    private LootTable.Builder spoils(int tier) {
        LootPool.Builder pool = LootPool.lootPool().setRolls(ConstantValue.exactly(1 + tier)).add(LootItem.lootTableItem(Items.BOOK).setWeight(3).apply(EnchantRandomlyFunction.randomApplicableEnchantment(this.registries)));
        switch (tier) {
            case 1 -> pool.add(item(Items.GOLDEN_APPLE, 1, 2)).add(item(Items.NAME_TAG, 1, 2)).add(item(Items.SADDLE, 1, 1)).add(item(Items.IRON_INGOT, 6, 14)).add(item(Items.ENDER_PEARL, 1, 3));
            case 2 -> pool.add(item(Items.DIAMOND, 1, 3)).add(item(Items.GOLDEN_APPLE, 2, 4)).add(item(Items.BLAZE_ROD, 2, 5)).add(item(Items.ENDER_PEARL, 3, 6)).add(item(Items.CROSSBOW, 1, 1)).add(item(Items.EMERALD, 4, 9));
            default -> pool.add(item(Items.TOTEM_OF_UNDYING, 1, 1)).add(item(Items.DIAMOND, 3, 7)).add(item(Items.ENCHANTED_GOLDEN_APPLE, 1, 1)).add(item(Items.WITHER_SKELETON_SKULL, 1, 1)).add(item(Items.TRIDENT, 1, 1));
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
