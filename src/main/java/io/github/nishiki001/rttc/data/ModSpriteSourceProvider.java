package io.github.nishiki001.rttc.data;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.client.BrightenedTextures;
import io.github.nishiki001.rttc.client.ClassicLook;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.renderer.texture.atlas.sources.PalettedPermutations;
import net.minecraft.client.renderer.texture.atlas.sources.SingleFile;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.common.data.SpriteSourceProvider;

/**
 * Vanilla textures recoloured at load time: darkened stone tools become flint tools (palettes from
 * scripts/art/palettes.py), and Classic worlds get brighter copies of grass and leaves ({@link ClassicLook}).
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

    @Override
    protected void gather() {
        SourceList atlas = atlas(BLOCKS_ATLAS)
                .addSource(new PalettedPermutations(TOOLS.stream().map(ModSpriteSourceProvider::stoneTool).toList(),
                        RTTC.id("palette/grey"), Map.of("rttc_flint", RTTC.id("palette/flint"))));
        ClassicLook.BRIGHTENED.forEach(atlas::addSource);
        atlas.addSource(new SingleFile(BrightenedTextures.brightId(ClassicLook.GRAVEL), Optional.empty()));
    }
}
