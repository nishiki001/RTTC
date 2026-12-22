package io.github.nishiki001.rttc.data;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.stoneage.BloomeryBlock;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/** Blockstates and block models. */
public class ModBlockStateProvider extends BlockStateProvider {
    public ModBlockStateProvider(PackOutput output, ExistingFileHelper files) {
        super(output, RTTC.MODID, files);
    }

    @Override
    protected void registerStatesAndModels() {
        simpleBlock(ModBlocks.SMOULDERING_LOG_PILE.get());
        simpleBlock(ModBlocks.CHARCOAL_PILE.get());
        ModelFile bloomeryOff = models().orientable("bloomery", modLoc("block/bloomery_side"), modLoc("block/bloomery_front"), modLoc("block/bloomery_top"));
        ModelFile bloomeryOn = models().orientable("bloomery_on", modLoc("block/bloomery_side"), modLoc("block/bloomery_front_on"), modLoc("block/bloomery_top"));
        horizontalBlock(ModBlocks.BLOOMERY.get(), state -> state.getValue(BloomeryBlock.LIT) ? bloomeryOn : bloomeryOff);
    }
}
