package io.github.nishiki001.rttc.registry;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.pipe.ItemPipeBlock;
import io.github.nishiki001.rttc.content.pocket.PocketRoomBlock;
import io.github.nishiki001.rttc.content.storage.CrateBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/** What pipes, hoppers and other mods see of every block of ours, also of ones added later: a dry run promises what then happens, nothing appears or gets lost, and each change will be saved. */
@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class AutomationTests {
    private static final BlockPos AT = new BlockPos(3, 2, 3);

    private AutomationTests() {}

    private static List<Direction> sides() {
        List<Direction> sides = new ArrayList<>(List.of(Direction.values()));
        sides.add(null);
        return sides;
    }

    /** Things that machines want, and one that hardly any does. */
    private static List<Item> things() {
        List<Item> things = new ArrayList<>(List.of(Items.COAL, Items.RAW_IRON, Items.IRON_INGOT, Items.BREAD, Items.WHEAT_SEEDS, Items.WHEAT, Items.OAK_LOG, Items.OAK_PLANKS, Items.COBBLESTONE, Items.ENDER_PEARL, Items.BUCKET,
                Items.LEATHER, Items.REDSTONE, Items.SAND, Items.STICK, Items.SADDLE));
        ModRegistries.ITEMS.getEntries().forEach(item -> things.add(item.get()));
        return things;
    }

    private static int count(IItemHandler items) {
        int count = 0;
        for (int slot = 0; slot < items.getSlots(); slot++) {
            count += items.getStackInSlot(slot).getCount();
        }
        return count;
    }

    /** A pocket room saves for itself, and its own test looks at that. */
    private static boolean saved(LevelChunk chunk, Block block) {
        boolean marked = chunk.isUnsaved();
        chunk.setUnsaved(false);
        return marked || block instanceof PocketRoomBlock;
    }

    @GameTest(template = "empty", batch = "automation_items", timeoutTicks = 400)
    public static void everyInventoryKeepsItsWord(GameTestHelper h) {
        Set<String> wrong = new TreeSet<>();
        List<Item> things = things();
        int found = 0;
        BlockPos pos = h.absolutePos(AT);
        LevelChunk chunk = h.getLevel().getChunkAt(pos);
        for (var entry : ModRegistries.BLOCKS.getEntries()) {
            Block block = entry.get();
            if (!(block instanceof EntityBlock)) {
                continue;
            }
            for (Direction side : sides()) {
                h.setBlock(AT, block);
                IItemHandler items = h.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, pos, side);
                if (items == null) {
                    continue;
                }
                found++;
                String name = entry.getId().getPath() + " " + side + " ";
                boolean tells = !(block instanceof CrateBlock || block instanceof ItemPipeBlock); // one shows a stack at most, and the other nothing: their own tests count
                try {
                    for (Item thing : things) {
                        for (int slot = 0; slot < Math.min(items.getSlots(), 12); slot++) {
                            ItemStack stack = new ItemStack(thing, Math.min(3, thing.getDefaultMaxStackSize()));
                            int given = stack.getCount(), before = count(items);
                            chunk.setUnsaved(false);
                            int promised = items.insertItem(slot, stack, true).getCount();
                            if (count(items) != before) {
                                wrong.add(name + "changes in a dry run");
                            }
                            int left = items.insertItem(slot, stack, false).getCount();
                            if (left != promised) {
                                wrong.add(name + "promises to leave " + promised + " and leaves " + left + " of " + thing);
                            }
                            if (stack.getCount() != given) {
                                wrong.add(name + "changes the stack it is given, " + thing);
                            }
                            if (tells && count(items) != before + given - left) {
                                wrong.add(name + "has " + count(items) + " after " + before + " and " + (given - left) + " of " + thing);
                            }
                            if (left < given && !saved(chunk, block)) {
                                wrong.add(name + "isn't saved after something went in");
                            }
                        }
                        for (int slot = 0; slot < Math.min(items.getSlots(), 12); slot++) {
                            int before = count(items);
                            chunk.setUnsaved(false);
                            ItemStack promised = items.extractItem(slot, 2, true).copy();
                            if (count(items) != before) {
                                wrong.add(name + "changes in a dry run of taking");
                            }
                            ItemStack taken = items.extractItem(slot, 2, false);
                            if (!ItemStack.matches(promised, taken)) {
                                wrong.add(name + "promises " + promised + " and gives " + taken);
                            }
                            if (tells && count(items) != before - taken.getCount()) {
                                wrong.add(name + "has " + count(items) + " after " + before + " without " + taken);
                            }
                            if (!taken.isEmpty() && !saved(chunk, block)) {
                                wrong.add(name + "isn't saved after something was taken");
                            }
                        }
                    }
                } catch (RuntimeException problem) {
                    wrong.add(name + problem + " at " + problem.getStackTrace()[0]);
                }
                h.setBlock(AT, Blocks.AIR);
                h.killAllEntities();
            }
        }
        h.assertTrue(wrong.isEmpty(), found + " inventories\n" + String.join("\n", wrong));
        h.assertTrue(found > 200, "found only " + found + " inventories");
        h.succeed();
    }

    private static int amount(IFluidHandler tanks) {
        int amount = 0;
        for (int tank = 0; tank < tanks.getTanks(); tank++) {
            amount += tanks.getFluidInTank(tank).getAmount();
        }
        return amount;
    }

    @GameTest(template = "empty", batch = "automation_fluids", timeoutTicks = 400)
    public static void everyTankKeepsItsWord(GameTestHelper h) {
        Set<String> wrong = new TreeSet<>();
        List<Fluid> fluids = BuiltInRegistries.FLUID.stream().filter(fluid -> fluid.defaultFluidState().isSource()).map(Fluid::defaultFluidState).map(FluidState::getType).toList();
        int found = 0;
        BlockPos pos = h.absolutePos(AT);
        LevelChunk chunk = h.getLevel().getChunkAt(pos);
        for (var entry : ModRegistries.BLOCKS.getEntries()) {
            Block block = entry.get();
            if (!(block instanceof EntityBlock)) {
                continue;
            }
            for (Direction side : sides()) {
                h.setBlock(AT, block);
                IFluidHandler tanks = h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, pos, side);
                if (tanks == null) {
                    continue;
                }
                found++;
                String name = entry.getId().getPath() + " " + side + " ";
                try {
                    for (Fluid fluid : fluids) {
                        for (int given : new int[] {1, 250, 1000}) {
                            FluidStack stack = new FluidStack(fluid, given);
                            int before = amount(tanks);
                            chunk.setUnsaved(false);
                            int promised = tanks.fill(stack, FluidAction.SIMULATE);
                            if (amount(tanks) != before) {
                                wrong.add(name + "changes in a dry run");
                            }
                            int went = tanks.fill(stack, FluidAction.EXECUTE);
                            if (went != promised || stack.getAmount() != given || amount(tanks) != before + went) {
                                wrong.add(name + "promises " + promised + ", takes " + went + ", has " + amount(tanks) + " after " + before + " of " + stack);
                            }
                            if (went > 0 && !saved(chunk, block)) {
                                wrong.add(name + "isn't saved after something went in");
                            }
                        }
                        int before = amount(tanks);
                        chunk.setUnsaved(false);
                        FluidStack promised = tanks.drain(300, FluidAction.SIMULATE).copy();
                        if (amount(tanks) != before) {
                            wrong.add(name + "changes in a dry run of taking");
                        }
                        FluidStack taken = tanks.drain(300, FluidAction.EXECUTE);
                        if (!FluidStack.matches(promised, taken) || amount(tanks) != before - taken.getAmount()) {
                            wrong.add(name + "promises " + promised + ", gives " + taken + ", has " + amount(tanks) + " after " + before);
                        }
                        if (!taken.isEmpty() && !saved(chunk, block)) {
                            wrong.add(name + "isn't saved after something was taken");
                        }
                        tanks.drain(Integer.MAX_VALUE, FluidAction.EXECUTE);
                    }
                } catch (RuntimeException problem) {
                    wrong.add(name + problem + " at " + problem.getStackTrace()[0]);
                }
                h.setBlock(AT, Blocks.AIR);
            }
        }
        h.assertTrue(wrong.isEmpty(), found + " tanks\n" + String.join("\n", wrong));
        h.assertTrue(found > 100, "found only " + found + " tanks");
        h.succeed();
    }
}
