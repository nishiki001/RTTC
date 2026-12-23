package io.github.nishiki001.rttc.data;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.neoforge.common.data.AdvancementProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;

/** Wires every data provider; run with {@code ./gradlew runData} (output in src/generated/resources). */
public final class RTTCDataGen {
    private RTTCDataGen() {}

    public static void gather(GatherDataEvent event) {
        DataGenerator gen = event.getGenerator();
        PackOutput out = gen.getPackOutput();
        CompletableFuture<HolderLookup.Provider> lookup = event.getLookupProvider();
        ExistingFileHelper files = event.getExistingFileHelper();

        gen.addProvider(event.includeClient(), new ModSpriteSourceProvider(out, lookup, files));
        gen.addProvider(event.includeClient(), new ModBlockStateProvider(out, files));
        gen.addProvider(event.includeClient(), new ModItemModelProvider(out, files));
        gen.addProvider(event.includeClient(), new ModLanguageProvider(out));
        gen.addProvider(event.includeClient(), new ModSoundProvider(out, files));

        gen.addProvider(event.includeServer(), new ModRecipeProvider(out, lookup));
        gen.addProvider(event.includeServer(), new LootTableProvider(out, Set.of(),
                List.of(new LootTableProvider.SubProviderEntry(ModBlockLootProvider::new, LootContextParamSets.BLOCK),
                        new LootTableProvider.SubProviderEntry(ModGrassLoot.Table::new, LootContextParamSets.BLOCK),
                        new LootTableProvider.SubProviderEntry(ModChestLoot::new, LootContextParamSets.CHEST),
                        new LootTableProvider.SubProviderEntry(ModMachineLoot::new, LootContextParamSets.EMPTY),
                        new LootTableProvider.SubProviderEntry(ModRewards::new, LootContextParamSets.ADVANCEMENT_REWARD)), lookup));
        gen.addProvider(event.includeServer(), new RuinProvider(out));
        gen.addProvider(event.includeServer(), new ModGrassLoot.Modifiers(out, lookup));
        gen.addProvider(event.includeServer(), new AdvancementProvider(out, lookup, files, List.of(new ModAdvancements())));
        gen.addProvider(event.includeServer(), new ModPoiTagsProvider(out, lookup, files));
        gen.addProvider(event.includeServer(), new ModDataMapProvider(out, lookup));
        ModBlockTagsProvider blockTags = gen.addProvider(event.includeServer(), new ModBlockTagsProvider(out, lookup, files));
        gen.addProvider(event.includeServer(), new ModItemTagsProvider(out, lookup, blockTags.contentsGetter(), files));
    }
}
