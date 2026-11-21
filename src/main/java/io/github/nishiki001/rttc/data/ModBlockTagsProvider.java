package io.github.nishiki001.rttc.data;

import io.github.nishiki001.rttc.RTTC;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/** Block tags (mineable, rttc:charcoal_pit_cover). */
public class ModBlockTagsProvider extends BlockTagsProvider {
    public ModBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup, ExistingFileHelper files) {
        super(output, lookup, RTTC.MODID, files);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        // ENTRIES
    }
}
