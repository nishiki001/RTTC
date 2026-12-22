package io.github.nishiki001.rttc.data;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.client.BrightenedTextures;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;
import net.minecraft.client.renderer.texture.atlas.sources.PalettedPermutations;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.common.data.SpriteSourceProvider;

/**
 * Vanilla textures recoloured at load time: darkened stone tools become flint tools (new sprites, palettes from
 * scripts/art/palettes.py), and grass and leaves are brightened in place so the biome tints can reach Alpha's greens.
 */
public class ModSpriteSourceProvider extends SpriteSourceProvider {
    static final List<String> TOOLS = List.of("pickaxe", "axe", "shovel", "hoe", "sword");

    public ModSpriteSourceProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup, ExistingFileHelper files) {
        super(output, lookup, RTTC.MODID, files);
    }

    private static ResourceLocation stoneTool(String tool) {
        return ResourceLocation.withDefaultNamespace("item/stone_" + tool);
    }

    static ResourceLocation flintTool(String tool) {
        return stoneTool(tool).withSuffix("_rttc_flint");
    }

    private static BrightenedTextures brighten(float gain, String... blocks) {
        return new BrightenedTextures(Stream.of(blocks).map(b -> ResourceLocation.withDefaultNamespace("block/" + b)).toList(), gain);
    }

    @Override
    protected void gather() {
        atlas(BLOCKS_ATLAS)
                .addSource(new PalettedPermutations(TOOLS.stream().map(ModSpriteSourceProvider::stoneTool).toList(),
                        RTTC.id("palette/grey"), Map.of("rttc_flint", RTTC.id("palette/flint"))))
                // grass: vanilla's mean of 147 becomes the 204 that the grass tints are calibrated for
                .addSource(brighten(1.384F, "grass_block_top", "grass_block_side_overlay", "short_grass", "tall_grass_top",
                        "tall_grass_bottom", "fern", "large_fern_top", "large_fern_bottom"))
                // leaves: the brightest pixel (187, spruce 154) becomes white
                .addSource(brighten(1.364F, "oak_leaves", "birch_leaves", "jungle_leaves", "acacia_leaves", "dark_oak_leaves", "vine"))
                .addSource(brighten(1.656F, "spruce_leaves"));
    }
}
