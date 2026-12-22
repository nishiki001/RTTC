package io.github.nishiki001.rttc.data;

import io.github.nishiki001.rttc.RTTC;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/** Item models (tools handheld, block items point at their block model). */
public class ModItemModelProvider extends ItemModelProvider {
    public ModItemModelProvider(PackOutput output, ExistingFileHelper files) {
        super(output, RTTC.MODID, files);
    }

    @Override
    protected void registerModels() {
        for (String tool : ModSpriteSourceProvider.TOOLS) {
            ResourceLocation sprite = ModSpriteSourceProvider.flintTool(tool);
            existingFileHelper.trackGenerated(sprite, TEXTURE); // made at load time, so there is no file to find
            withExistingParent("flint_" + tool, mcLoc("item/handheld")).texture("layer0", sprite);
        }
        withExistingParent("minecraft:item/grass_block", modLoc("block/grass_block"));
        withExistingParent("bloomery", modLoc("block/bloomery"));
    }
}
