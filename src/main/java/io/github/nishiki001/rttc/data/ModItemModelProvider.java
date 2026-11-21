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
        withExistingParent("flint_pickaxe", mcLoc("item/handheld")).texture("layer0", modLoc("item/flint_pickaxe"));
        withExistingParent("flint_axe", mcLoc("item/handheld")).texture("layer0", modLoc("item/flint_axe"));
        withExistingParent("flint_shovel", mcLoc("item/handheld")).texture("layer0", modLoc("item/flint_shovel"));
        withExistingParent("flint_hoe", mcLoc("item/handheld")).texture("layer0", modLoc("item/flint_hoe"));
        withExistingParent("flint_sword", mcLoc("item/handheld")).texture("layer0", modLoc("item/flint_sword"));
        withExistingParent("work_stump", modLoc("block/work_stump"));
        withExistingParent("bloomery", modLoc("block/bloomery"));
    }
}
