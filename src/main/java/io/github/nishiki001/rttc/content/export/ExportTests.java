package io.github.nishiki001.rttc.content.export;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.electric.ElectricTests;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.registries.DeferredItem;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class ExportTests {
    private static final BlockPos AT = new BlockPos(3, 1, 2), ITEMS = AT.east(), FLUIDS = AT.west();

    private ExportTests() {}

    private static ExportDepotBlockEntity build(GameTestHelper h) {
        ElectricTests.build(h, AT, ModBlocks.EXPORT_DEPOT.get());
        h.setBlock(ITEMS, ModBlocks.ITEM_HATCH.get());
        h.setBlock(FLUIDS, ModBlocks.FLUID_HATCH.get());
        ExportDepotBlockEntity depot = h.getBlockEntity(AT);
        depot.look(h.getLevel());
        depot.order(List.of(new ExportLine(Items.BREAD, null, 100, 20), new ExportLine(null, ModFluids.DIESEL.source.get(), 5000, 10)));
        return depot;
    }

    private static IItemHandler items(GameTestHelper h) {
        return h.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, h.absolutePos(ITEMS), Direction.NORTH);
    }

    private static int rewards(ExportDepotBlockEntity depot, Item item) {
        int count = 0;
        for (int slot = 0; slot < ExportDepotBlockEntity.REWARDS; slot++) {
            count += depot.rewards.getStackInSlot(slot).is(item) ? depot.rewards.getStackInSlot(slot).getCount() : 0;
        }
        return count;
    }

    /** Through its hatches, no more than is wanted, and the pay comes out there. */
    @GameTest(template = "empty")
    public static void exportOrderIsPaid(GameTestHelper h) {
        ExportDepotBlockEntity depot = build(h);
        IFluidHandler fluids = h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(FLUIDS), Direction.NORTH);
        FluidStack diesel = new FluidStack(ModFluids.DIESEL.source, 8000);
        h.assertTrue(items(h).insertItem(0, new ItemStack(Items.BREAD, 64), false).isEmpty() && items(h).insertItem(0, new ItemStack(Items.DIRT), false).getCount() == 1, "bread, but no dirt");
        h.assertTrue(fluids.fill(diesel, IFluidHandler.FluidAction.SIMULATE) == 5000 && fluids.fill(diesel, IFluidHandler.FluidAction.EXECUTE) == 5000 && fluids.fill(diesel, IFluidHandler.FluidAction.EXECUTE) == 0, "five buckets");
        h.assertTrue(rewards(depot, Items.EMERALD) == 0, "not yet");
        h.assertTrue(items(h).insertItem(0, new ItemStack(Items.BREAD, 64), false).getCount() == 28 && depot.lines().isEmpty(), "36 more, and that was all");
        h.assertTrue(rewards(depot, Items.EMERALD_BLOCK) == 3 && rewards(depot, Items.EMERALD) == 3 && !depot.rewards.getStackInSlot(2).isEmpty(), "30 emeralds and a present");
        h.assertTrue(items(h).extractItem(1, 64, false).is(Items.EMERALD_BLOCK), "pipes can take it");
        h.succeed();
    }

    /** The second order brings a rank and a trophy; with no room it waits. */
    @GameTest(template = "empty")
    public static void exportRankBringsATrophy(GameTestHelper h) {
        ExportDepotBlockEntity depot = build(h);
        depot.setFinished(1);
        depot.order(List.of(new ExportLine(Items.BREAD, null, 1, 1)));
        for (int slot = 0; slot < 6; slot++) {
            depot.rewards.setStackInSlot(slot, new ItemStack(Items.DIRT, 64));
        }
        items(h).insertItem(0, new ItemStack(Items.BREAD), false);
        h.assertTrue(depot.lines().size() == 1 && depot.rank() == 1, "waits for room");
        for (int slot = 0; slot < 6; slot++) {
            depot.rewards.setStackInSlot(slot, ItemStack.EMPTY);
        }
        depot.look(h.getLevel());
        h.assertTrue(depot.lines().isEmpty() && depot.rank() == 2 && rewards(depot, ModBlocks.TROPHIES.getFirst().asItem()) == 1, "a trophy");
        h.succeed();
    }

    /** Settling pays for what is there. It remembers everything, and a ruin takes nothing. */
    @GameTest(template = "empty")
    public static void exportSettlesAndRemembers(GameTestHelper h) {
        ExportDepotBlockEntity depot = build(h);
        items(h).insertItem(0, new ItemStack(Items.BREAD, 50), false);
        CompoundTag saved = depot.saveWithoutMetadata(h.getLevel().registryAccess());
        depot.settle();
        h.assertTrue(rewards(depot, Items.EMERALD_BLOCK) == 1 && rewards(depot, Items.EMERALD) == 1 && depot.lines().isEmpty() && depot.rewards.getStackInSlot(2).isEmpty(), "10 emeralds and no present");
        depot.loadWithComponents(saved, h.getLevel().registryAccess());
        h.assertTrue(depot.lines().size() == 2 && depot.lines().getFirst().missing() == 50 && depot.lines().get(1).fluid == ModFluids.DIESEL.source.get(), "as before");
        h.setBlock(AT.above(3), Blocks.AIR);
        depot.look(h.getLevel());
        h.assertTrue(items(h).insertItem(0, new ItemStack(Items.BREAD), false).getCount() == 1, "closed without its roof");
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void exportOrdersFitTheRank(GameTestHelper h) {
        for (int rank = 1; rank <= ExportDepotBlockEntity.RANKS.length; rank++) {
            for (int i = 0; i < 200; i++) {
                List<ExportLine> order = ExportLine.order(h.getLevel().random, rank);
                Set<Object> goods = new HashSet<>();
                order.forEach(line -> goods.add(line.item != null ? line.item : line.fluid));
                h.assertTrue(order.size() == ExportLine.lines(rank) && goods.size() == order.size(), "different goods");
                h.assertTrue(order.stream().filter(line -> line.fluid != null).count() <= 1, "one fluid at most");
                h.assertTrue(order.stream().noneMatch(line -> line.icon().isEmpty()), "all of them have a picture");
            }
            LootTable presents = h.getLevel().getServer().reloadableRegistries().getLootTable(ExportDepotBlockEntity.presents(rank));
            List<Item> records = ModItems.RECORDS.stream().map(DeferredItem::get).toList();
            int last = ExportDepotBlockEntity.records(rank);
            for (int i = 0; i < 100; i++) {
                List<ItemStack> given = presents.getRandomItems(new LootParams.Builder(h.getLevel()).create(LootContextParamSets.EMPTY));
                h.assertTrue(given.size() == 2, "two presents, got " + given);
                h.assertTrue(given.stream().allMatch(stack -> stack.has(DataComponents.JUKEBOX_PLAYABLE) == records.contains(stack.getItem()) && records.indexOf(stack.getItem()) < last), "only our own records, and only those of rank " + rank + ", got " + given);
            }
        }
        h.succeed();
    }
}
