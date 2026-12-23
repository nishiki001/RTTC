package io.github.nishiki001.rttc.content.village;

import com.google.common.collect.ImmutableSet;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModItems;
import io.github.nishiki001.rttc.registry.ModRegistries;
import java.util.List;
import java.util.Set;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades.EmeraldForItems;
import net.minecraft.world.entity.npc.VillagerTrades.ItemListing;
import net.minecraft.world.entity.npc.VillagerTrades.ItemsForEmeralds;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/** A villager's profession: buys metal and coke, sells parts and tools. */
public final class Engineer {
    public static final DeferredHolder<PoiType, PoiType> TABLE =
            ModRegistries.POI_TYPES.register("drafting_table", () -> new PoiType(Set.copyOf(ModBlocks.DRAFTING_TABLE.get().getStateDefinition().getPossibleStates()), 1, 1));
    public static final DeferredHolder<VillagerProfession, VillagerProfession> PROFESSION = ModRegistries.PROFESSIONS.register("engineer",
            () -> new VillagerProfession("engineer", poi -> poi.is(TABLE.getKey()), poi -> poi.is(TABLE.getKey()), ImmutableSet.of(), ImmutableSet.of(), SoundEvents.VILLAGER_WORK_TOOLSMITH));

    /** As vanilla's others: how often before they have to work again, and what they learn from it. */
    private static final int OFTEN = 16, NORMAL = 12, SELDOM = 3;

    private Engineer() {}

    public static void init() {}

    public static void onTrades(VillagerTradesEvent event) {
        if (event.getType() != PROFESSION.get()) {
            return;
        }
        var trades = event.getTrades();
        trades.get(1).addAll(List.<ItemListing>of(new EmeraldForItems(ModItems.TIN_INGOT, 15, OFTEN, 2), new EmeraldForItems(ModItems.COKE, 15, OFTEN, 2), new ItemsForEmeralds(ModItems.MANUAL.get(), 1, 1, NORMAL, 1),
                new ItemsForEmeralds(ModItems.COPPER_PLATE.get(), 2, 4, NORMAL, 1)));
        trades.get(2).addAll(List.<ItemListing>of(new EmeraldForItems(ModItems.BRONZE_INGOT, 10, NORMAL, 10), new ItemsForEmeralds(ModItems.HAMMER.get(), 3, 1, NORMAL, 5), new ItemsForEmeralds(ModItems.GAUGE.get(), 4, 1, NORMAL, 5)));
        trades.get(3).addAll(List.<ItemListing>of(new EmeraldForItems(ModItems.STEEL_INGOT, 8, NORMAL, 20), new ItemsForEmeralds(ModItems.CIRCUIT.get(), 4, 1, NORMAL, 10), new ItemsForEmeralds(ModItems.STATION_CLOCK.get(), 5, 1, NORMAL, 10)));
        trades.get(4).addAll(List.<ItemListing>of(new EmeraldForItems(ModItems.CIRCUIT, 4, NORMAL, 30), new ItemsForEmeralds(ModItems.BATTERY.get(), 10, 1, SELDOM, 15), new ItemsForEmeralds(ModItems.PAINT_SPRAYER.get(), 8, 1, SELDOM, 15)));
        trades.get(5).addAll(List.<ItemListing>of(new ItemsForEmeralds(ModItems.ELECTRIC_DRILL.get(), 32, 1, SELDOM, 30), new ItemsForEmeralds(ModItems.RECORDS.getFirst().get(), 12, 1, SELDOM, 30),
                new ItemsForEmeralds(ModItems.LINKING_TOOL.get(), 16, 1, SELDOM, 30)));
    }
}
