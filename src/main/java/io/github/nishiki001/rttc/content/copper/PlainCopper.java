package io.github.nishiki001.rttc.content.copper;

import com.google.common.base.Suppliers;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Iterables;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.HoneycombItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WeatheringCopper;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

/**
 * Copper like in the old tech mods: one plain metal block made of 9 ingots. Vanilla's copper never weathers, can't be waxed
 * (mixin.DataMapHooksMixin), and its other forms have no recipes (data.ModDisabledRecipeProvider) and aren't in the creative
 * menu. They stay registered, because trial chambers in normal worlds are built from them.
 */
public final class PlainCopper {
    /** Every vanilla copper block that weathers or is waxed, except the plain copper block. */
    @SuppressWarnings("deprecation") // the data maps that replace these aren't loaded yet when we need the list
    public static final Supplier<Set<Item>> HIDDEN = Suppliers.memoize(() -> {
        ImmutableSet.Builder<Item> items = ImmutableSet.builder();
        var next = WeatheringCopper.NEXT_BY_BLOCK.get();
        var waxed = HoneycombItem.WAXABLES.get();
        for (Block block : Iterables.concat(next.keySet(), next.values(), waxed.keySet(), waxed.values())) {
            if (block.asItem() != Items.COPPER_BLOCK) {
                items.add(block.asItem());
            }
        }
        return items.build();
    });

    private PlainCopper() {}

    /** Other mods' weathering blocks are left alone. */
    public static boolean isVanilla(Block block) {
        return BuiltInRegistries.BLOCK.getKey(block).getNamespace().equals(ResourceLocation.DEFAULT_NAMESPACE);
    }

    public static void hideFromCreative(BuildCreativeModeTabContentsEvent event) {
        for (ItemStack stack : List.copyOf(event.getParentEntries())) {
            if (HIDDEN.get().contains(stack.getItem())) {
                event.remove(stack, CreativeModeTab.TabVisibility.PARENT_TAB_ONLY);
            }
        }
        for (ItemStack stack : List.copyOf(event.getSearchEntries())) {
            if (HIDDEN.get().contains(stack.getItem())) {
                event.remove(stack, CreativeModeTab.TabVisibility.SEARCH_TAB_ONLY);
            }
        }
    }
}
