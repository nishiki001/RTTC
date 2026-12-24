package io.github.nishiki001.rttc.content.electric;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class ArcFurnaceTests {
    /** It is taller than a test's room, so it stands above it. */
    private static final BlockPos AT = new BlockPos(3, 60, 0), MIDDLE = AT.south(ArcFurnaceBlock.TO_MIDDLE), HATCH = MIDDLE.east(3);

    private ArcFurnaceTests() {}

    private static ArcFurnaceBlockEntity build(GameTestHelper h) {
        ElectricTests.build(h, AT, ModBlocks.ARC_FURNACE.get());
        h.setBlock(AT.east(), ModBlocks.BANK_TERMINAL.get());
        h.setBlock(HATCH, ModBlocks.ITEM_HATCH.get());
        return h.getBlockEntity(AT);
    }

    private static void clear(GameTestHelper h) {
        ArcFurnaceBlock.PATTERN.forEach(AT, Direction.NORTH, (pos, part) -> h.setBlock(pos, Blocks.AIR));
        h.setBlock(AT, Blocks.AIR);
    }

    /** As much as it takes, once it stands. Returns how much that was. */
    private static double[] power(GameTestHelper h, ArcFurnaceBlockEntity furnace) {
        double[] given = new double[1];
        h.onEachTick(() -> {
            if (!furnace.isRemoved() && furnace.terminalStore() != null) {
                double joules = Math.min(furnace.energy.wanted(), ArcFurnaceBlockEntity.WATTS / 20.0);
                furnace.energy.add(joules);
                given[0] += joules;
            }
        });
        return given;
    }

    /** Two stacks, one after the other, for what an electric furnace would use. */
    @GameTest(template = "empty", batch = "tall", timeoutTicks = 500)
    public static void arcFurnaceSmeltsStacks(GameTestHelper h) {
        ArcFurnaceBlockEntity furnace = build(h);
        IItemHandler hatch = furnace.itemsBehind(h.absolutePos(HATCH));
        h.assertTrue(hatch.insertItem(0, new ItemStack(Items.DIRT), false).getCount() == 1, "takes no dirt");
        h.assertTrue(hatch.insertItem(0, new ItemStack(ModItems.CRUSHED_IRON.get(), 64), false).isEmpty(), "takes crushed iron");
        h.assertTrue(hatch.insertItem(1, new ItemStack(Items.SAND, 32), false).isEmpty(), "takes sand");
        h.assertTrue(hatch.extractItem(0, 64, false).isEmpty(), "gives nothing back");
        double[] given = power(h, furnace);
        h.succeedWhen(() -> {
            h.assertTrue(hatch.getStackInSlot(0).isEmpty() && hatch.getStackInSlot(1).isEmpty(), "still at it");
            int first = ArcFurnaceBlockEntity.INPUTS;
            ItemStack iron = hatch.getStackInSlot(first), glass = hatch.getStackInSlot(first + 1);
            h.assertTrue(iron.is(Items.IRON_INGOT) && iron.getCount() == 64, "64 iron, got " + iron);
            h.assertTrue(glass.is(Items.GLASS) && glass.getCount() == 32, "32 glass, got " + glass);
            double cost = 96 * ArcFurnaceBlockEntity.EACH;
            h.assertTrue(given[0] >= cost && given[0] <= cost + ArcFurnaceBlockEntity.WATTS / 10.0, "cost " + given[0]);
            h.assertBlockProperty(AT, ArcFurnaceBlock.LIT, false);
            clear(h);
        });
    }

    /** What has no room waits while the next slot goes on, another item starts from nothing, and it stops when a part is missing. */
    @GameTest(template = "empty", batch = "tall", timeoutTicks = 500)
    public static void arcFurnaceHasItsLimits(GameTestHelper h) {
        ArcFurnaceBlockEntity furnace = build(h);
        int first = ArcFurnaceBlockEntity.INPUTS, last = first + ArcFurnaceBlockEntity.OUTPUTS;
        for (int slot = first; slot < last; slot++) {
            furnace.items.setStackInSlot(slot, new ItemStack(Items.GLASS, slot == first ? 60 : 64));
        }
        furnace.items.setStackInSlot(0, new ItemStack(ModItems.CRUSHED_IRON.get(), 1));
        h.startSequence().thenExecuteAfter(2, () -> {
            h.assertTrue(furnace.energy.wanted() == 0, "no room for iron");
            furnace.items.setStackInSlot(1, new ItemStack(Items.SAND, 5));
        }).thenExecuteAfter(2, () -> {
            h.assertTrue(furnace.energy.wanted() == 0, "no room for five glass");
            furnace.items.setStackInSlot(1, new ItemStack(Items.SAND, 4));
        }).thenWaitUntil(() -> h.assertTrue(furnace.terminalStore() != null && furnace.energy.wanted() > 0, "should want power for four"))
                .thenExecute(() -> furnace.energy.add(ArcFurnaceBlockEntity.EACH)).thenExecuteAfter(3, () -> {
                    h.assertTrue(furnace.done() == ArcFurnaceBlockEntity.EACH, "a quarter done, but " + furnace.done());
                    furnace.items.setStackInSlot(first, ItemStack.EMPTY);
                    furnace.items.setStackInSlot(1, new ItemStack(Items.COBBLESTONE, 4));
                }).thenExecuteAfter(2, () -> {
                    h.assertTrue(furnace.done() == 0, "another item starts from nothing");
                    furnace.energy.add(100);
                    h.setBlock(MIDDLE.above(3).north(), Blocks.AIR);
                }).thenWaitUntil(() -> h.assertTrue(furnace.terminalStore() == null, "an electrode is missing")).thenExecute(() -> clear(h)).thenSucceed();
    }

    /** Whoever climbs into it while it works gets burnt. */
    @GameTest(template = "empty", batch = "tall", timeoutTicks = 300)
    public static void arcFurnaceBurnsWhoeverIsInIt(GameTestHelper h) {
        ArcFurnaceBlockEntity furnace = build(h);
        Pig pig = h.spawnWithNoFreeWill(EntityType.PIG, MIDDLE.above());
        furnace.items.setStackInSlot(0, new ItemStack(Items.SAND, 64));
        h.startSequence().thenExecuteAfter(15, () -> {
            h.assertTrue(pig.getHealth() == pig.getMaxHealth(), "cold, nothing happens");
            power(h, furnace);
        }).thenWaitUntil(() -> h.assertTrue(pig.getHealth() < pig.getMaxHealth(), "should be hurt")).thenExecute(() -> {
            pig.discard();
            clear(h);
        }).thenSucceed();
    }
}
