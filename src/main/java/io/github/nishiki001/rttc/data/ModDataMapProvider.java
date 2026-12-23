package io.github.nishiki001.rttc.data;

import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.DataMapProvider;
import net.neoforged.neoforge.registries.datamaps.builtin.Compostable;
import net.neoforged.neoforge.registries.datamaps.builtin.FurnaceFuel;
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;

/** NeoForge's data maps: what our crops are worth in the composter, as much as vanilla's, and how long things burn. */
public class ModDataMapProvider extends DataMapProvider {
    public ModDataMapProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup) {
        super(output, lookup);
    }

    @Override
    protected void gather(HolderLookup.Provider provider) {
        builder(NeoForgeDataMaps.COMPOSTABLES)
                .add(ModItems.COFFEE_BEANS, new Compostable(0.3F), false)
                .add(ModItems.FLAX_SEEDS, new Compostable(0.3F), false)
                .add(ModItems.RICE, new Compostable(0.3F), false)
                .add(ModItems.RICE_BREAD, new Compostable(0.85F), false);
        builder(NeoForgeDataMaps.FURNACE_FUELS)
                .add(ModItems.COKE, new FurnaceFuel(3200), false)
                .add(ModFluids.CREOSOTE.bucket, new FurnaceFuel(4800), false)
                .add(ModFluids.TAR.bucket, new FurnaceFuel(4800), false)
                .add(ModFluids.DIESEL.bucket, new FurnaceFuel(12800), false);
    }
}
