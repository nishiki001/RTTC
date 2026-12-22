package io.github.nishiki001.rttc.data;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.stoneage.BloomeryBlock;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.client.model.generators.ModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/** Blockstates and block models. */
public class ModBlockStateProvider extends BlockStateProvider {
    public ModBlockStateProvider(PackOutput output, ExistingFileHelper files) {
        super(output, RTTC.MODID, files);
    }

    /** Vanilla's grass block with the brightened copies of its own textures, so the biome tint can reach lime. */
    private void grassBlock() {
        ResourceLocation top = ModSpriteSourceProvider.bright(ModSpriteSourceProvider.GRASS_TOP);
        ResourceLocation overlay = ModSpriteSourceProvider.bright(ModSpriteSourceProvider.GRASS_OVERLAY);
        // made at load time, so there are no files to find
        models().existingFileHelper.trackGenerated(top, ModelProvider.TEXTURE);
        models().existingFileHelper.trackGenerated(overlay, ModelProvider.TEXTURE);
        ModelFile grass = models().withExistingParent("grass_block", mcLoc("block/grass_block"))
                .texture("top", top).texture("overlay", overlay);
        ModelFile snowy = models().getExistingFile(mcLoc("block/grass_block_snow"));
        getVariantBuilder(Blocks.GRASS_BLOCK)
                .partialState().with(BlockStateProperties.SNOWY, false).addModels(ConfiguredModel.allYRotations(grass, 0, false))
                .partialState().with(BlockStateProperties.SNOWY, true).addModels(new ConfiguredModel(snowy));
    }

    @Override
    protected void registerStatesAndModels() {
        grassBlock();
        simpleBlock(ModBlocks.SMOULDERING_LOG_PILE.get());
        simpleBlock(ModBlocks.CHARCOAL_PILE.get());
        ModelFile bloomeryOff = models().orientable("bloomery", modLoc("block/bloomery_side"), modLoc("block/bloomery_front"), modLoc("block/bloomery_top"));
        ModelFile bloomeryOn = models().orientable("bloomery_on", modLoc("block/bloomery_side"), modLoc("block/bloomery_front_on"), modLoc("block/bloomery_top"));
        horizontalBlock(ModBlocks.BLOOMERY.get(), state -> state.getValue(BloomeryBlock.LIT) ? bloomeryOn : bloomeryOff);
    }
}
