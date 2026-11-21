package io.github.nishiki001.rttc.data;

import io.github.nishiki001.rttc.RTTC;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/** Item models (tools handheld, block items point at their block model). */
public class ModItemModelProvider extends ItemModelProvider {
    public ModItemModelProvider(PackOutput output, ExistingFileHelper files) {
        super(output, RTTC.MODID, files);
    }

    @Override
    protected void registerModels() {
        // ENTRIES
    }
}
