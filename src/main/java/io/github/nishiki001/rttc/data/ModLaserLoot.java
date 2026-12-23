package io.github.nishiki001.rttc.data;

import io.github.nishiki001.rttc.content.laser.CoreLaserBlockEntity;
import io.github.nishiki001.rttc.content.moon.Planet;
import io.github.nishiki001.rttc.registry.ModItems;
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
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

/** What the core laser finds in each dimension. A dimension of another mod only needs a table with the right name. */
record ModLaserLoot(HolderLookup.Provider registries) implements LootTableSubProvider {
    @Override
    public void generate(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> output) {
        output.accept(CoreLaserBlockEntity.table(Level.OVERWORLD), table(new Ore(Items.COAL, 200, 1, 2), new Ore(Items.RAW_IRON, 220, 1, 1), new Ore(Items.RAW_COPPER, 160, 1, 2),
                new Ore(ModItems.RAW_TIN, 120, 1, 1), new Ore(Items.REDSTONE, 100, 3, 5), new Ore(Items.LAPIS_LAZULI, 50, 3, 6), new Ore(Items.RAW_GOLD, 60, 1, 1),
                new Ore(Items.DIAMOND, 20, 1, 1), new Ore(Items.EMERALD, 10, 1, 1), new Ore(ModItems.RAW_URANIUM, 20, 1, 1)));
        output.accept(CoreLaserBlockEntity.table(Level.NETHER), table(new Ore(Items.QUARTZ, 200, 2, 4), new Ore(Items.RAW_GOLD, 60, 1, 1), new Ore(Items.GLOWSTONE_DUST, 80, 2, 4),
                new Ore(Items.MAGMA_CREAM, 30, 1, 1), new Ore(Items.BLAZE_POWDER, 20, 1, 1), new Ore(Items.ANCIENT_DEBRIS, 1, 1, 1)));
        output.accept(CoreLaserBlockEntity.table(Level.END), table(new Ore(Items.END_STONE, 200, 1, 4), new Ore(Items.OBSIDIAN, 100, 1, 1), new Ore(Items.ENDER_PEARL, 40, 1, 1),
                new Ore(Items.SHULKER_SHELL, 2, 1, 1)));
        output.accept(CoreLaserBlockEntity.table(Planet.MOON.level), table(new Ore(Items.RAW_IRON, 100, 1, 1), new Ore(ModItems.MOON_CHEESE, 60, 1, 2), new Ore(ModItems.TITANIUM_DUST, 60, 1, 1),
                new Ore(ModItems.LITHIUM, 30, 1, 1), new Ore(ModItems.MOON_CRYSTAL, 10, 1, 1)));
        output.accept(CoreLaserBlockEntity.table(Planet.MARS.level), table(new Ore(Items.RAW_IRON, 200, 1, 2), new Ore(ModItems.RAW_NIOBIUM, 60, 1, 1), new Ore(Items.RAW_GOLD, 40, 1, 1),
                new Ore(Items.REDSTONE, 60, 3, 5), new Ore(Items.DIAMOND, 10, 1, 1)));
    }

    private record Ore(ItemLike item, int weight, int least, int most) {}

    private static LootTable.Builder table(Ore... ores) {
        LootPool.Builder pool = LootPool.lootPool();
        for (Ore ore : ores) {
            var entry = LootItem.lootTableItem(ore.item).setWeight(ore.weight);
            pool.add(ore.most == 1 ? entry : entry.apply(SetItemCountFunction.setCount(UniformGenerator.between(ore.least, ore.most))));
        }
        return LootTable.lootTable().withPool(pool);
    }
}
