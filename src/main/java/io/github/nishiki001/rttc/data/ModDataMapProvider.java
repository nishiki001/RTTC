package io.github.nishiki001.rttc.data;

import io.github.nishiki001.rttc.content.biofuel.PlantOil;
import io.github.nishiki001.rttc.content.crystal.CrystalGrowth;
import io.github.nishiki001.rttc.content.export.ExportGoods;
import io.github.nishiki001.rttc.content.freezer.MelterBlockEntity;
import io.github.nishiki001.rttc.content.freezer.Melting;
import io.github.nishiki001.rttc.content.parcel.ParcelOrder;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.DataMapProvider;
import net.neoforged.neoforge.registries.datamaps.builtin.Compostable;
import net.neoforged.neoforge.registries.datamaps.builtin.FurnaceFuel;
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;
import io.github.nishiki001.rttc.content.monster.MonsterBait;
import io.github.nishiki001.rttc.content.thermal.Warmth;
import io.github.nishiki001.rttc.content.weight.Heaviness;
import java.util.Map;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.datamaps.builtin.Strippable;

/** NeoForge's data maps: what our crops are worth in the composter, as much as vanilla's, and how long things burn. */
public class ModDataMapProvider extends DataMapProvider {
    public ModDataMapProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup) {
        super(output, lookup);
    }

    @Override
    protected void gather(HolderLookup.Provider provider) {
        ModBlocks.TIMBER.values().forEach(parts -> builder(NeoForgeDataMaps.STRIPPABLES)
                .add(parts.log(), new Strippable(parts.strippedLog().get()), false)
                .add(parts.wood(), new Strippable(parts.strippedWood().get()), false));
        builder(NeoForgeDataMaps.COMPOSTABLES)
                .add(ModItems.WALNUT, new Compostable(0.65F), false)
                .add(ModItems.MAPLE_LEAVES, new Compostable(0.3F), false)
                .add(ModItems.MAPLE_SAPLING, new Compostable(0.3F), false)
                .add(ModItems.WALNUT_COOKIE, new Compostable(0.85F), false)
                .add(ModItems.COFFEE_BEANS, new Compostable(0.3F), false)
                .add(ModItems.FLAX_SEEDS, new Compostable(0.3F), false)
                .add(ModItems.MAIZE, new Compostable(0.65F), false)
                .add(ModItems.RAPESEED, new Compostable(0.3F), false)
                .add(ModItems.TEA_LEAVES, new Compostable(0.3F), false)
                .add(ModItems.LEMON, new Compostable(0.65F), false)
                .add(ModItems.MANGO, new Compostable(0.65F), false)
                .add(ModItems.RICE, new Compostable(0.3F), false)
                .add(ModItems.RICE_BREAD, new Compostable(0.85F), false);
        ModItems.ODD_CROPS.forEach(crop -> builder(NeoForgeDataMaps.COMPOSTABLES).add(crop, new Compostable(0.65F), false));
        var goods = builder(ExportGoods.ITEMS);
        goods.add(ModItems.IRON_PLATE, new ExportGoods(256, 48, 1), false);
        goods.add(ModItems.BRONZE_INGOT, new ExportGoods(256, 44, 1), false);
        goods.add(ModItems.TREATED_PLANKS, new ExportGoods(512, 44, 1), false);
        goods.add(ModItems.COKE, new ExportGoods(512, 48, 1), false);
        goods.add(Items.BRICKS.builtInRegistryHolder(), new ExportGoods(512, 52, 1), false);
        goods.add(Items.GLASS.builtInRegistryHolder(), new ExportGoods(512, 40, 1), false);
        goods.add(Items.PAPER.builtInRegistryHolder(), new ExportGoods(512, 32, 1), false);
        goods.add(Items.WHITE_WOOL.builtInRegistryHolder(), new ExportGoods(256, 40, 1), false);
        goods.add(ModItems.CANNED_FOOD, new ExportGoods(128, 36, 1), false);
        goods.add(ModItems.STEEL_INGOT, new ExportGoods(256, 96, 2), false);
        goods.add(ModItems.STEEL_PLATE, new ExportGoods(192, 90, 2), false);
        goods.add(Items.RAIL.builtInRegistryHolder(), new ExportGoods(512, 56, 2), false);
        goods.add(ModItems.ASPHALT, new ExportGoods(1024, 100, 2), false);
        goods.add(ModItems.COPPER_CABLE, new ExportGoods(512, 48, 2), false);
        goods.add(ModItems.BEESWAX, new ExportGoods(256, 64, 2), false);
        goods.add(ModItems.KILN_BRICKS, new ExportGoods(256, 80, 2), false);
        goods.add(ModItems.CIRCUIT, new ExportGoods(128, 150, 3), false);
        goods.add(ModItems.MACHINE_CASING, new ExportGoods(64, 110, 3), false);
        goods.add(ModItems.DYNAMITE, new ExportGoods(256, 110, 3), false);
        goods.add(ModBlocks.HARDENED_GLASS.asItem().builtInRegistryHolder(), new ExportGoods(256, 100, 3), false);
        goods.add(ModItems.TITANIUM_INGOT, new ExportGoods(128, 240, 4), false);
        goods.add(ModItems.URANIUM_INGOT, new ExportGoods(64, 180, 4), false);
        goods.add(ModItems.MOON_CHEESE, new ExportGoods(128, 160, 4), false);
        goods.add(ModItems.ROYAL_JELLY, new ExportGoods(64, 140, 4), false);
        goods.add(ModItems.NIOBIUM_PLATE, new ExportGoods(64, 260, 5), false);
        goods.add(ModItems.MOON_CRYSTAL, new ExportGoods(16, 260, 5), false);
        goods.add(ModItems.LITHIUM, new ExportGoods(128, 220, 5), false);
        var liquids = builder(ExportGoods.FLUIDS); // in buckets
        liquids.add(ModFluids.CREOSOTE.source, new ExportGoods(128, 50, 1), false);
        liquids.add(ModFluids.OIL.source, new ExportGoods(256, 80, 2), false);
        liquids.add(ModFluids.PLANT_OIL.source, new ExportGoods(128, 80, 2), false);
        liquids.add(ModFluids.DIESEL.source, new ExportGoods(256, 140, 3), false);
        liquids.add(ModFluids.ETHANOL.source, new ExportGoods(256, 130, 3), false);
        liquids.add(ModFluids.KEROSENE.source, new ExportGoods(256, 190, 4), false);
        liquids.add(ModFluids.BIODIESEL.source, new ExportGoods(256, 190, 4), false);
        liquids.add(ModFluids.ROCKET_FUEL.source, new ExportGoods(256, 240, 5), false);
        builder(ParcelOrder.MAP)
                .add(ModItems.BRONZE_INGOT, new ParcelOrder(32, 6), false)
                .add(ModItems.STEEL_INGOT, new ParcelOrder(16, 6), false)
                .add(ModItems.TIN_INGOT, new ParcelOrder(32, 4), false)
                .add(ModItems.IRON_PLATE, new ParcelOrder(24, 6), false)
                .add(ModItems.COKE, new ParcelOrder(48, 5), false)
                .add(ModItems.TREATED_PLANKS, new ParcelOrder(64, 6), false)
                .add(ModItems.CIRCUIT, new ParcelOrder(8, 10), false)
                .add(ModItems.COPPER_CABLE, new ParcelOrder(32, 2), false)
                .add(ModItems.CANNED_FOOD, new ParcelOrder(24, 7), false)
                .add(ModItems.COFFEE, new ParcelOrder(8, 6), false)
                .add(ModItems.TEA, new ParcelOrder(8, 6), false)
                .add(ModItems.MANGO, new ParcelOrder(32, 6), false)
                .add(ModItems.ASPHALT, new ParcelOrder(64, 7), false)
                .add(ModItems.FLOUR, new ParcelOrder(32, 3), false)
                .add(ModItems.KILN_BRICKS, new ParcelOrder(16, 6), false)
                .add(ModItems.DYNAMITE, new ParcelOrder(16, 7), false)
                .add(ModItems.BATTERY, new ParcelOrder(4, 10), false)
                .add(Items.GLASS.builtInRegistryHolder(), new ParcelOrder(64, 5), false)
                .add(Items.BRICKS.builtInRegistryHolder(), new ParcelOrder(32, 5), false)
                .add(Items.ICE.builtInRegistryHolder(), new ParcelOrder(32, 5), false)
                .add(Items.BREAD.builtInRegistryHolder(), new ParcelOrder(32, 2), false)
                .add(Items.WHITE_WOOL.builtInRegistryHolder(), new ParcelOrder(32, 5), false)
                .add(Items.RAIL.builtInRegistryHolder(), new ParcelOrder(64, 6), false)
                .add(Items.PAPER.builtInRegistryHolder(), new ParcelOrder(64, 4), false)
                .add(Items.LEATHER.builtInRegistryHolder(), new ParcelOrder(16, 4), false)
                .add(Items.REDSTONE_LAMP.builtInRegistryHolder(), new ParcelOrder(8, 5), false);
        Builder<Warmth, Block> warmth = builder(Warmth.MAP);
        Map.of(Blocks.LAVA, 4, ModBlocks.SMOKER_VENT.get(), 4, ModBlocks.STEAM_VENT.get(), 3, Blocks.SOUL_FIRE, 3, Blocks.SOUL_CAMPFIRE, 3, Blocks.MAGMA_BLOCK, 2, Blocks.FIRE, 2, Blocks.CAMPFIRE, 2)
                .forEach((block, value) -> warmth.add(block.builtInRegistryHolder(), new Warmth(value), false));
        Map.of(Blocks.WATER, -1, Blocks.ICE, -2, Blocks.SNOW_BLOCK, -2, Blocks.POWDER_SNOW, -2, Blocks.PACKED_ICE, -3, Blocks.BLUE_ICE, -4)
                .forEach((block, value) -> warmth.add(block.builtInRegistryHolder(), new Warmth(value), false));
        Melting lava = new Melting(Fluids.LAVA, FluidType.BUCKET_VOLUME, MelterBlockEntity.LAVA_SECONDS);
        builder(Melting.MAP)
                .add(Items.ICE.builtInRegistryHolder(), new Melting(Fluids.WATER, FluidType.BUCKET_VOLUME, MelterBlockEntity.ICE_SECONDS), false)
                .add(Items.SNOW_BLOCK.builtInRegistryHolder(), new Melting(Fluids.WATER, FluidType.BUCKET_VOLUME / 2, 1), false)
                .add(Items.PACKED_ICE.builtInRegistryHolder(), new Melting(Fluids.WATER, 9 * FluidType.BUCKET_VOLUME, 9 * MelterBlockEntity.ICE_SECONDS), false)
                .add(Tags.Items.STONES, lava, false).add(Tags.Items.COBBLESTONES, lava, false).add(Items.OBSIDIAN.builtInRegistryHolder(), lava, false)
                .add(Items.NETHERRACK.builtInRegistryHolder(), lava, false).add(ModItems.MOON_ROCK, lava, false);
        builder(Heaviness.MAP)
                .add(Tags.Items.STONES, new Heaviness(1), false).add(Tags.Items.COBBLESTONES, new Heaviness(1), false).add(Items.STONE_BRICKS.builtInRegistryHolder(), new Heaviness(1), false)
                .add(Tags.Items.END_STONES, new Heaviness(1), false).add(Tags.Items.NETHERRACKS, new Heaviness(1), false).add(Tags.Items.OBSIDIANS, new Heaviness(2), false)
                .add(Tags.Items.STORAGE_BLOCKS_IRON, new Heaviness(3), false).add(Tags.Items.STORAGE_BLOCKS_COPPER, new Heaviness(3), false).add(ModBlocks.STEEL_BLOCK.asItem().builtInRegistryHolder(), new Heaviness(3), false)
                .add(Tags.Items.STORAGE_BLOCKS_GOLD, new Heaviness(7), false);
        builder(CrystalGrowth.MAP)
                .add(Tags.Items.GEMS_QUARTZ, new CrystalGrowth(128, 1_000_000, 0xF0E8DE), false).add(Tags.Items.GEMS_AMETHYST, new CrystalGrowth(64, 1_000_000, 0xB07AE0), false)
                .add(ModItems.MOON_CRYSTAL, new CrystalGrowth(12, 4_000_000, 0x8CD0F0), false);
        builder(PlantOil.MAP)
                .add(ModItems.RAPESEED, 50, false)
                .add(ModItems.FLAX_SEEDS, 30, false)
                .add(ModItems.MAIZE, 30, false)
                .add(ModItems.WALNUT, 80, false)
                .add(Items.SUNFLOWER.builtInRegistryHolder(), 100, false)
                .add(Items.PUMPKIN_SEEDS.builtInRegistryHolder(), 40, false)
                .add(Items.COCOA_BEANS.builtInRegistryHolder(), 40, false)
                .add(Items.TORCHFLOWER_SEEDS.builtInRegistryHolder(), 40, false)
                .add(Items.WHEAT_SEEDS.builtInRegistryHolder(), 20, false)
                .add(Items.BEETROOT_SEEDS.builtInRegistryHolder(), 20, false)
                .add(Items.MELON_SEEDS.builtInRegistryHolder(), 20, false);
        builder(MonsterBait.MAP)
                .add(Items.ROTTEN_FLESH.builtInRegistryHolder(), EntityType.ZOMBIE, false)
                .add(Items.BONE.builtInRegistryHolder(), EntityType.SKELETON, false)
                .add(Items.STRING.builtInRegistryHolder(), EntityType.SPIDER, false)
                .add(Items.GUNPOWDER.builtInRegistryHolder(), EntityType.CREEPER, false)
                .add(Items.SLIME_BALL.builtInRegistryHolder(), EntityType.SLIME, false)
                .add(Items.ENDER_PEARL.builtInRegistryHolder(), EntityType.ENDERMAN, false)
                .add(Items.MAGMA_CREAM.builtInRegistryHolder(), EntityType.MAGMA_CUBE, false)
                .add(Items.BLAZE_ROD.builtInRegistryHolder(), EntityType.BLAZE, false)
                .add(Items.BREEZE_ROD.builtInRegistryHolder(), EntityType.BREEZE, false)
                .add(Items.WITHER_SKELETON_SKULL.builtInRegistryHolder(), EntityType.WITHER_SKELETON, false);
        builder(NeoForgeDataMaps.FURNACE_FUELS)
                .add(ModItems.COKE, new FurnaceFuel(3200), false)
                .add(ModBlocks.DRIED_PEAT.asItem().builtInRegistryHolder(), new FurnaceFuel(1600), false)
                .add(ModFluids.CREOSOTE.bucket, new FurnaceFuel(4800), false)
                .add(ModFluids.TAR.bucket, new FurnaceFuel(4800), false)
                .add(ModFluids.DIESEL.bucket, new FurnaceFuel(12800), false)
                .add(ModFluids.BIODIESEL.bucket, new FurnaceFuel(12800), false)
                .add(ModFluids.ETHANOL.bucket, new FurnaceFuel(6400), false)
                .add(ModFluids.PLANT_OIL.bucket, new FurnaceFuel(6400), false)
                .add(ModFluids.KEROSENE.bucket, new FurnaceFuel(12800), false);
    }
}
