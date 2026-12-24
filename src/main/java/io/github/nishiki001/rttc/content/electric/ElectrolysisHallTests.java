package io.github.nishiki001.rttc.content.electric;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.fluid.TankBlockEntity;
import io.github.nishiki001.rttc.content.fluid.TankMaterial;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class ElectrolysisHallTests {
    /** It faces north, so its left side is in the east. */
    private static final BlockPos AT = new BlockPos(3, 1, 1), MIDDLE = AT.south(ElectrolysisHallBlock.TO_MIDDLE), ROOF = MIDDLE.above(ElectrolysisHallBlock.TO_ROOF),
            LEFT = ROOF.east(3), RIGHT = ROOF.west(3), FLOOR = MIDDLE.east(3);

    private ElectrolysisHallTests() {}

    private static ElectrolysisHallBlockEntity build(GameTestHelper h) {
        ElectricTests.build(h, AT, ModBlocks.ELECTROLYSIS_HALL.get());
        h.setBlock(AT.east(), ModBlocks.BANK_TERMINAL.get());
        return h.getBlockEntity(AT);
    }

    /** As much as it takes, once it stands. Returns how much that was. */
    private static double[] power(GameTestHelper h, ElectrolysisHallBlockEntity hall) {
        double[] given = new double[1];
        h.onEachTick(() -> {
            if (hall.terminalStore() != null) {
                double joules = Math.min(hall.energy.wanted(), ElectrolysisHallBlockEntity.WATTS / 20.0);
                hall.energy.add(joules);
                given[0] += joules;
            }
        });
        return given;
    }

    /** Water becomes both gases, each on its own side, for the same energy as in the small one. */
    @GameTest(template = "empty", timeoutTicks = 500)
    public static void hallSplitsWater(GameTestHelper h) {
        ElectrolysisHallBlockEntity hall = build(h);
        for (BlockPos hatch : new BlockPos[] {LEFT, RIGHT, FLOOR}) {
            h.setBlock(hatch, ModBlocks.FLUID_HATCH.get());
        }
        h.assertBlockPresent(Blocks.GOLD_BLOCK, MIDDLE.offset(1, 3, 1));
        h.setBlock(LEFT.east(), ModBlocks.TANKS.get(TankMaterial.GLASS).get());
        TankBlockEntity oxygen = h.getBlockEntity(LEFT.east());
        int buckets = 4;
        h.assertTrue(hall.tankBehind(h.absolutePos(FLOOR)).fill(new FluidStack(Fluids.WATER, 1000 * buckets), FluidAction.EXECUTE) == 1000 * buckets, "takes water");
        double[] given = power(h, hall);
        h.succeedWhen(() -> {
            h.assertTrue(hall.bath.isEmpty(), "still has water");
            h.assertTrue(oxygen.tank.getFluid().is(ModFluids.OXYGEN) && oxygen.tank.getFluidAmount() == 1000 * buckets, "oxygen on the left: " + oxygen.tank.getFluidAmount());
            FluidStack right = hall.tankBehind(h.absolutePos(RIGHT)).drain(Integer.MAX_VALUE, FluidAction.SIMULATE);
            h.assertTrue(right.is(ModFluids.DEUTERIUM) && right.getAmount() == ElectrolyzerBlockEntity.DEUTERIUM * buckets, "deuterium on the right: " + right.getAmount());
            double cost = buckets * ElectrolysisHallBlockEntity.ROUND;
            h.assertTrue(given[0] >= cost && given[0] <= cost + ElectrolysisHallBlockEntity.WATTS / 10.0, "cost " + given[0]);
            h.assertBlockProperty(AT, ElectrolysisHallBlock.LIT, false);
        });
    }

    /** Items through a hatch, before what is in the bath, and with their gas. */
    @GameTest(template = "empty", timeoutTicks = 500)
    public static void hallSplitsItems(GameTestHelper h) {
        ElectrolysisHallBlockEntity hall = build(h);
        h.setBlock(FLOOR, ModBlocks.ITEM_HATCH.get());
        IItemHandler hatch = hall.itemsBehind(h.absolutePos(FLOOR));
        h.assertTrue(hatch.insertItem(0, new ItemStack(Items.COBBLESTONE), false).getCount() == 1, "takes no cobblestone");
        h.assertTrue(hatch.insertItem(0, new ItemStack(ModBlocks.MOON_DUST.get(), 3), false).isEmpty(), "takes moon dust");
        h.assertTrue(hatch.extractItem(0, 64, false).isEmpty() && hatch.insertItem(1, new ItemStack(Items.CLAY), false).getCount() == 1, "in at one slot, out at the others");
        hall.bath.fill(new FluidStack(ModFluids.BRINE.source, 2000), FluidAction.EXECUTE);
        power(h, hall);
        h.startSequence().thenWaitUntil(() -> h.assertTrue(hall.items.getStackInSlot(0).isEmpty(), "still has moon dust")).thenExecute(() -> {
            h.assertTrue(hall.bath.getFluidAmount() == 2000 && hall.oxygen.getFluidAmount() == 750 && hall.deuterium.isEmpty(), "the moon dust first, with its oxygen");
            h.assertTrue(hatch.extractItem(1, 64, false).is(ModItems.MOON_ROCK), "moon rock");
        }).thenWaitUntil(() -> h.assertTrue(hall.bath.isEmpty(), "still has brine")).thenExecute(() -> {
            ItemStack sodium = hatch.extractItem(1, 64, false);
            h.assertTrue(sodium.is(ModItems.SODIUM) && sodium.getCount() == 4, "4 sodium, got " + sodium);
        }).thenSucceed();
    }

    /** It takes no power without room for what it makes, nor with something in its bath, and pipes can't get at the bath. */
    @GameTest(template = "empty", timeoutTicks = 300)
    public static void hallHasItsLimits(GameTestHelper h) {
        ElectrolysisHallBlockEntity hall = build(h);
        h.setBlock(FLOOR, ModBlocks.FLUID_HATCH.get());
        h.assertTrue(hall.tankBehind(h.absolutePos(FLOOR)).fill(new FluidStack(Fluids.LAVA, 1000), FluidAction.EXECUTE) == 0, "takes no lava");
        h.assertTrue(hall.tankBehind(h.absolutePos(MIDDLE.above(2).east(3))) == null, "nothing behind the glass");
        hall.bath.fill(new FluidStack(Fluids.WATER, 16_000), FluidAction.EXECUTE);
        h.assertTrue(hall.tankBehind(h.absolutePos(FLOOR)).drain(1000, FluidAction.SIMULATE).isEmpty(), "gives nothing back");
        hall.oxygen.fill(new FluidStack(ModFluids.OXYGEN, 16_000), FluidAction.EXECUTE);
        h.startSequence().thenExecuteAfter(2, () -> {
            h.assertTrue(hall.energy.wanted() > 0, "room for deuterium is enough");
            hall.deuterium.fill(new FluidStack(ModFluids.DEUTERIUM, 16_000), FluidAction.EXECUTE);
        }).thenExecuteAfter(2, () -> {
            h.assertTrue(hall.energy.wanted() == 0, "both are full");
            hall.bath.setFluid(new FluidStack(ModFluids.BRINE.source, 16_000));
            for (int slot = 1; slot < ElectrolysisHallBlockEntity.SLOTS; slot++) {
                hall.items.setStackInSlot(slot, new ItemStack(ModItems.SODIUM.get(), slot == 1 ? 63 : 64));
            }
        }).thenExecuteAfter(2, () -> {
            h.assertTrue(hall.energy.wanted() == 0, "room for one sodium, and it makes two");
            hall.items.setStackInSlot(1, ItemStack.EMPTY);
        }).thenWaitUntil(() -> h.assertTrue(hall.terminalStore() != null && hall.energy.wanted() > 0, "should stand and want power")).thenExecute(() -> {
            hall.energy.add(100);
            h.setBlock(MIDDLE.above(), Blocks.STONE);
        }).thenWaitUntil(() -> h.assertTrue(hall.terminalStore() == null, "a stone in the bath")).thenSucceed();
    }
}
