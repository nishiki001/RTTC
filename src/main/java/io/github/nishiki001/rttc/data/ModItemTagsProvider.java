package io.github.nishiki001.rttc.data;

import io.github.nishiki001.rttc.RTTC;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/** Item tags (tool tags, rttc:bloomery_ores, rttc:bloomery_fuel). */
public class ModItemTagsProvider extends ItemTagsProvider {
    public ModItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup,
                               CompletableFuture<TagsProvider.TagLookup<Block>> blockTags, ExistingFileHelper files) {
        super(output, lookup, blockTags, RTTC.MODID, files);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        // ENTRIES
    }
}
