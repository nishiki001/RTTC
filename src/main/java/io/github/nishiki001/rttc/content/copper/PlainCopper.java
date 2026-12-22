package io.github.nishiki001.rttc.content.copper;

import com.google.common.base.Suppliers;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Iterables;
import io.github.nishiki001.rttc.world.classic.ClassicWorld;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.HoneycombItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WeatheringCopper;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;

/**
 * Copper like in the old tech mods, only in Classic worlds: one plain metal block made of 9 ingots. Vanilla's copper never
 * weathers and can't be waxed (mixin.DataMapHooksMixin), and its other forms have no recipes and aren't in the creative menu.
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

    /** Runs before the recipes are sent to a joining player, and to everyone after /reload. */
    public static void onDatapackSync(OnDatapackSyncEvent event) {
        if (ClassicWorld.active()) {
            MinecraftServer server = event.getPlayerList().getServer();
            RecipeManager recipes = server.getRecipeManager();
            List<RecipeHolder<?>> kept = withoutHidden(recipes.getRecipes(), server.registryAccess());
            if (kept.size() != recipes.getRecipes().size()) {
                recipes.replaceRecipes(kept);
            }
        }
    }

    static List<RecipeHolder<?>> withoutHidden(Collection<RecipeHolder<?>> recipes, HolderLookup.Provider registries) {
        return recipes.stream().filter(r -> !HIDDEN.get().contains(r.value().getResultItem(registries).getItem())).toList();
    }

    public static void hideFromCreative(BuildCreativeModeTabContentsEvent event) {
        if (!ClassicWorld.active()) {
            return;
        }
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
