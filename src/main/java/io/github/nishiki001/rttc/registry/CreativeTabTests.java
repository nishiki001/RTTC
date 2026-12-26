package io.github.nishiki001.rttc.registry;

import io.github.nishiki001.rttc.RTTC;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class CreativeTabTests {
    private CreativeTabTests() {}

    /** Every item of ours is in one tab, and only there. */
    @GameTest(template = "empty")
    public static void everyItemHasItsTab(GameTestHelper h) {
        Map<Item, ModCreativeTabs.Tab> found = new HashMap<>();
        var parameters = new CreativeModeTab.ItemDisplayParameters(h.getLevel().enabledFeatures(), true, h.getLevel().registryAccess());
        ModCreativeTabs.TABS.forEach((tab, holder) -> {
            CreativeModeTab shown = holder.get();
            shown.buildContents(parameters);
            h.assertTrue(shown.getDisplayItems().size() > 40, tab + " is nearly empty");
            for (ItemStack stack : shown.getDisplayItems()) {
                ModCreativeTabs.Tab other = found.put(stack.getItem(), tab);
                h.assertTrue(other == null || other == tab, stack + " is in " + other + " and " + tab);
            }
        });
        for (Item item : BuiltInRegistries.ITEM) {
            var name = BuiltInRegistries.ITEM.getKey(item);
            h.assertTrue(!name.getNamespace().equals(RTTC.MODID) || found.containsKey(item), name + " is in no tab");
        }
        h.assertTrue(found.get(ModItems.LOCOMOTIVE.get()) == ModCreativeTabs.Tab.TRAINS && found.get(ModBlocks.MACERATOR.asItem()) == ModCreativeTabs.Tab.MACHINES
                && found.get(ModBlocks.COPPER_CABLE.asItem()) == ModCreativeTabs.Tab.POWER && found.get(ModBlocks.MARBLE.asItem()) == ModCreativeTabs.Tab.BUILDING
                && found.get(ModItems.WRENCH.get()) == ModCreativeTabs.Tab.TOOLS, "sorted by kind");
        h.succeed();
    }
}
