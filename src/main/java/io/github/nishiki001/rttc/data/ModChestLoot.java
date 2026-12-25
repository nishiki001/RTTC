package io.github.nishiki001.rttc.data;

import io.github.nishiki001.rttc.content.asteroid.Rock;
import io.github.nishiki001.rttc.content.scrap.ScrapBoxItem;
import io.github.nishiki001.rttc.content.worldgen.Ruins;
import io.github.nishiki001.rttc.kinetic.KineticMaterial;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.function.BiConsumer;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.EmptyLootItem;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

/** Helps with the first machines, and gives a taste of later ones. No step can be skipped with it. */
record ModChestLoot(HolderLookup.Provider registries) implements LootTableSubProvider {
    @Override
    public void generate(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> output) {
        output.accept(Ruins.LOOT, LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(UniformGenerator.between(3, 6))
                        .add(some(Items.COAL, 10, 2, 8)).add(some(Items.IRON_INGOT, 8, 1, 5)).add(some(Items.COPPER_INGOT, 8, 2, 8)).add(some(ModItems.TIN_INGOT, 6, 1, 5))
                        .add(some(Items.BREAD, 8, 1, 3)).add(some(ModBlocks.SHAFTS.get(KineticMaterial.WOOD), 8, 2, 6)).add(some(ModBlocks.GEARBOXES.get(KineticMaterial.WOOD), 4, 1, 2))
                        .add(some(Items.RAIL, 6, 4, 12)).add(some(ModItems.ADOBE_BRICKS, 5, 4, 12)))
                .withPool(LootPool.lootPool()
                        .add(EmptyLootItem.emptyItem().setWeight(4)).add(some(ModItems.DYNAMITE, 3, 1, 3)).add(some(ModItems.BRONZE_INGOT, 3, 1, 4)).add(some(ModItems.GAUGE, 2, 1, 1))
                        .add(some(ModBlocks.SHAFTS.get(KineticMaterial.IRON), 2, 1, 3)).add(some(Items.DIAMOND, 1, 1, 1))));
        output.accept(ScrapBoxItem.LOOT, scrapBox());
        output.accept(Ruins.MOON_LOOT, LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(UniformGenerator.between(4, 7))
                        .add(some(ModItems.CANNED_FOOD, 8, 2, 6)).add(some(ModItems.COFFEE, 4, 1, 2)).add(some(ModItems.MOON_CHEESE, 6, 2, 6)).add(some(ModItems.CIRCUIT, 6, 2, 5)).add(some(ModItems.STEEL_PLATE, 6, 3, 8))
                        .add(some(ModItems.BATTERY, 4, 1, 2)).add(some(ModItems.URANIUM_INGOT, 2, 1, 2)))
                .withPool(LootPool.lootPool()
                        .add(some(ModItems.MOON_CRYSTAL, 10, 1, 3)).add(some(Items.DIAMOND, 4, 2, 5)).add(some(ModItems.DIVING_HELMET, 3, 1, 1)).add(some(ModItems.MOON_BOOTS, 2, 1, 1)).add(some(ModItems.MAGNET, 2, 1, 1))
                        .add(some(Items.MUSIC_DISC_FAR, 1, 1, 1))));
        output.accept(Ruins.MARS_LOOT, LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(UniformGenerator.between(4, 7))
                        .add(some(ModItems.CANNED_FOOD, 8, 3, 8)).add(some(ModItems.COFFEE, 4, 1, 3)).add(some(ModItems.CIRCUIT, 6, 3, 8)).add(some(ModItems.TITANIUM_PLATE, 6, 2, 6)).add(some(ModItems.BATTERY, 4, 1, 3))
                        .add(some(Items.BONE_MEAL, 4, 4, 12)).add(some(ModItems.MARS_POTATO, 8, 1, 3)))
                .withPool(LootPool.lootPool()
                        .add(some(ModItems.NIOBIUM_INGOT, 8, 1, 2)).add(some(ModItems.MOON_CRYSTAL, 8, 2, 5)).add(some(Items.DIAMOND, 4, 3, 7)).add(some(ModItems.ECLIPSE_HELMET, 1, 1, 1)).add(some(ModItems.ECLIPSE_BOOTS, 1, 1, 1))));
        output.accept(Ruins.BELT_LOOT, LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(UniformGenerator.between(4, 7))
                        .add(some(ModItems.CANNED_FOOD, 8, 3, 8)).add(some(ModItems.COFFEE, 4, 1, 3)).add(some(ModItems.CIRCUIT, 6, 4, 10)).add(some(ModItems.TITANIUM_PLATE, 6, 3, 8)).add(some(ModItems.BATTERY, 4, 1, 3))
                        .add(some(Items.ENDER_PEARL, 4, 2, 5)).add(some(ModItems.DYNAMITE, 4, 3, 8)))
                .withPool(LootPool.lootPool()
                        .add(some(ModItems.STAR_CRYSTAL, 12, 3, 7)).add(some(ModItems.NIOBIUM_INGOT, 6, 2, 4)).add(some(Items.DIAMOND, 4, 4, 9)).add(some(Items.GOLDEN_APPLE, 3, 2, 4)).add(some(ModItems.ECLIPSE_HELMET, 1, 1, 1)).add(some(ModItems.ECLIPSE_BOOTS, 1, 1, 1))));
        // no more stacks than the asteroid catcher has room for
        output.accept(Rock.METAL.loot, LootTable.lootTable()
                .withPool(LootPool.lootPool().add(some(Items.RAW_IRON_BLOCK, 5, 6, 10)).add(some(Items.RAW_COPPER_BLOCK, 3, 6, 10)).add(some(Items.RAW_GOLD_BLOCK, 2, 4, 7)))
                .withPool(LootPool.lootPool().add(some(ModItems.COBALT_DUST, 1, 1, 3)))
                .withPool(LootPool.lootPool().add(some(ModItems.ASTEROID_STONE, 1, 8, 16))));
        output.accept(Rock.ICE.loot, LootTable.lootTable()
                .withPool(LootPool.lootPool().add(some(Items.PACKED_ICE, 1, 24, 40)))
                .withPool(LootPool.lootPool().add(some(Items.BLUE_ICE, 1, 6, 12))));
        output.accept(Rock.CRYSTAL.loot, LootTable.lootTable()
                .withPool(LootPool.lootPool().add(some(ModItems.STAR_CRYSTAL, 1, 3, 6)))
                .withPool(LootPool.lootPool().add(some(ModItems.ASTEROID_STONE, 1, 16, 32))));
        output.accept(Ruins.BUNKER_LOOT, LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(UniformGenerator.between(4, 7))
                        .add(some(ModItems.STEEL_INGOT, 8, 2, 6)).add(some(ModItems.STEEL_PLATE, 6, 1, 4)).add(some(ModItems.COPPER_COIL, 6, 1, 3)).add(some(ModItems.INSULATED_COPPER_CABLE, 6, 4, 12))
                        .add(some(ModItems.CIRCUIT, 4, 1, 2)).add(some(ModItems.DYNAMITE, 5, 2, 5)).add(some(Items.BREAD, 6, 2, 5)).add(some(Items.REDSTONE, 6, 4, 12)))
                .withPool(LootPool.lootPool()
                        .add(some(ModItems.BATTERY, 4, 1, 1)).add(some(ModItems.STORM_ROCKET, 3, 1, 2)).add(some(ModItems.SUNSHINE_ROCKET, 3, 1, 2)).add(some(ModItems.CHARGES.getFirst(), 2, 1, 2))
                        .add(some(Items.DIAMOND, 3, 1, 3)).add(some(ModItems.MAGNET, 1, 1, 1))));
    }

    /** Mostly junk. All together it is worth less than what a macerator makes with the same electricity. */
    private static LootTable.Builder scrapBox() {
        return LootTable.lootTable().withPool(LootPool.lootPool()
                .add(some(Items.STICK, 40, 1, 4)).add(some(Items.DIRT, 40, 1, 4)).add(some(Items.ROTTEN_FLESH, 30, 1, 2)).add(some(Items.WOODEN_HOE, 30, 1, 1)).add(some(Items.GRAVEL, 30, 1, 3))
                .add(some(Items.BONE, 25, 1, 3)).add(some(Items.FLINT, 25, 1, 3)).add(some(Items.PAPER, 25, 1, 4)).add(some(Items.LEATHER, 20, 1, 2)).add(some(Items.BREAD, 20, 1, 1)).add(some(Items.PUMPKIN, 15, 1, 1))
                .add(some(Items.COAL, 20, 1, 2)).add(some(Items.REDSTONE, 20, 1, 3)).add(some(Items.GLOWSTONE_DUST, 12, 1, 2)).add(some(Items.GUNPOWDER, 12, 1, 2)).add(some(Items.SLIME_BALL, 12, 1, 2))
                .add(some(Items.RAW_COPPER, 15, 1, 3)).add(some(ModItems.RAW_TIN, 12, 1, 2)).add(some(Items.RAW_IRON, 12, 1, 2)).add(some(Items.RAW_GOLD, 6, 1, 2)).add(some(Items.CAKE, 6, 1, 1))
                .add(some(Items.ENDER_PEARL, 4, 1, 1)).add(some(Items.NAME_TAG, 3, 1, 1)).add(some(Items.SADDLE, 3, 1, 1)).add(some(ModItems.DYNAMITE, 3, 1, 1)).add(some(Items.DIAMOND, 2, 1, 1))
                .add(some(Items.MUSIC_DISC_CAT, 1, 1, 1)).add(some(Items.MUSIC_DISC_13, 1, 1, 1)));
    }

    private static LootPoolEntryContainer.Builder<?> some(ItemLike item, int weight, int min, int max) {
        return LootItem.lootTableItem(item).setWeight(weight).apply(SetItemCountFunction.setCount(UniformGenerator.between(min, max)));
    }
}
