package io.github.nishiki001.rttc.data;

import io.github.nishiki001.rttc.RTTC;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.renderer.texture.atlas.sources.PalettedPermutations;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.common.data.SpriteSourceProvider;

/**
 * Sprites made by recolouring vanilla textures at load time (palettes from scripts/art/palettes.py): darkened stone
 * tools become flint tools, brightened grass can reach the lime tint. The new sprite is the original's id plus a suffix.
 */
public class ModSpriteSourceProvider extends SpriteSourceProvider {
    static final List<String> TOOLS = List.of("pickaxe", "axe", "shovel", "hoe", "sword");
    static final ResourceLocation GRASS_TOP = ResourceLocation.withDefaultNamespace("block/grass_block_top");
    static final ResourceLocation GRASS_OVERLAY = ResourceLocation.withDefaultNamespace("block/grass_block_side_overlay");

    public ModSpriteSourceProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup, ExistingFileHelper files) {
        super(output, lookup, RTTC.MODID, files);
    }

    static ResourceLocation stoneTool(String tool) {
        return ResourceLocation.withDefaultNamespace("item/stone_" + tool);
    }

    static ResourceLocation flintTool(String tool) {
        return stoneTool(tool).withSuffix("_rttc_flint");
    }

    static ResourceLocation bright(ResourceLocation grass) {
        return grass.withSuffix("_rttc_bright");
    }

    @Override
    protected void gather() {
        ResourceLocation key = RTTC.id("palette/grey");
        atlas(BLOCKS_ATLAS)
                .addSource(new PalettedPermutations(TOOLS.stream().map(ModSpriteSourceProvider::stoneTool).toList(), key,
                        Map.of("rttc_flint", RTTC.id("palette/flint"))))
                .addSource(new PalettedPermutations(List.of(GRASS_TOP, GRASS_OVERLAY), key,
                        Map.of("rttc_bright", RTTC.id("palette/bright"))));
    }
}
