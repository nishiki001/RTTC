package io.github.nishiki001.rttc.data;

import io.github.nishiki001.rttc.content.biofuel.PlantOil;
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
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Items;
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
                .add(ModItems.RAPESEED, new Compostable(0.3F), false)
                .add(ModItems.TEA_LEAVES, new Compostable(0.3F), false)
                .add(ModItems.LEMON, new Compostable(0.65F), false)
                .add(ModItems.MANGO, new Compostable(0.65F), false)
                .add(ModItems.RICE, new Compostable(0.3F), false)
                .add(ModItems.RICE_BREAD, new Compostable(0.85F), false);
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
        builder(PlantOil.MAP)
                .add(ModItems.RAPESEED, 50, false)
                .add(ModItems.FLAX_SEEDS, 30, false)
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
                .add(ModFluids.CREOSOTE.bucket, new FurnaceFuel(4800), false)
                .add(ModFluids.TAR.bucket, new FurnaceFuel(4800), false)
                .add(ModFluids.DIESEL.bucket, new FurnaceFuel(12800), false)
                .add(ModFluids.BIODIESEL.bucket, new FurnaceFuel(12800), false)
                .add(ModFluids.ETHANOL.bucket, new FurnaceFuel(6400), false)
                .add(ModFluids.PLANT_OIL.bucket, new FurnaceFuel(6400), false)
                .add(ModFluids.KEROSENE.bucket, new FurnaceFuel(12800), false);
    }
}
