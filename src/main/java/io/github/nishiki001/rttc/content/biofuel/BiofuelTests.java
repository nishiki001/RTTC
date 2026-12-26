package io.github.nishiki001.rttc.content.biofuel;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.electric.ElectricTests;
import io.github.nishiki001.rttc.content.oil.DieselTank;
import io.github.nishiki001.rttc.content.oil.FluidGeneratorBlockEntity;
import io.github.nishiki001.rttc.registry.Liquid;
import io.github.nishiki001.rttc.content.oil.RefineryBlockEntity;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class BiofuelTests {
    private static final IFluidHandler.FluidAction DO = IFluidHandler.FluidAction.EXECUTE;
    private static final BlockPos AT = new BlockPos(3, 1, 2);

    private BiofuelTests() {}

    private static IFluidHandler tank(GameTestHelper h, BlockPos pos) {
        return h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(pos), Direction.UP);
    }

    /** Each seed gives what the data map says, nothing without oil goes in, and a full press keeps its seeds. */
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void seedPressMakesOil(GameTestHelper h) {
        h.setBlock(AT, ModBlocks.SEED_PRESS.get());
        SeedPressBlockEntity press = h.getBlockEntity(AT);
        IItemHandler items = h.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, h.absolutePos(AT), Direction.UP);
        h.assertTrue(items.insertItem(0, new ItemStack(Items.WHEAT), false).getCount() == 1, "no oil in wheat");
        h.assertTrue(items.insertItem(0, new ItemStack(ModItems.RAPESEED.get(), 4), false).isEmpty(), "but in rapeseed");
        int[] ticks = {0};
        h.onEachTick(() -> {
            press.port.give(SeedPressBlockEntity.WATTS / 20.0, 0);
            if (++ticks[0] == 60) {
                h.assertTrue(press.oil.getFluidAmount() == 200 && press.getItem(0).isEmpty(), "four make 200 mB, not " + press.oil.getFluidAmount());
                press.oil.setFluid(new FluidStack(ModFluids.PLANT_OIL.source, press.oil.getCapacity() - 49));
                press.setItem(0, new ItemStack(ModItems.RAPESEED.get(), 2));
            } else if (ticks[0] == 120) {
                h.assertTrue(press.getItem(0).getCount() == 2, "should keep the seeds while it is full");
                h.assertTrue(tank(h, AT).drain(1000, DO).is(ModFluids.PLANT_OIL.source), "pipes take the oil");
            } else if (ticks[0] == 180) {
                h.assertTrue(press.getItem(0).isEmpty(), "and go on when there is room");
                h.succeed();
            }
        });
    }

    /** 65 mB from a wheat, and a fertilizer from every 2 buckets that comes out of the item hatch. */
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void fermenterMakesEthanol(GameTestHelper h) {
        ElectricTests.build(h, AT, ModBlocks.FERMENTER.get());
        FermenterBlockEntity fermenter = h.getBlockEntity(AT);
        IItemHandler items = h.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, h.absolutePos(AT.south().above(3)), Direction.UP);
        h.assertTrue(items.insertItem(0, new ItemStack(Items.COBBLESTONE), false).getCount() == 1, "stones don't rot");
        h.assertTrue(items.insertItem(0, new ItemStack(Items.WHEAT, 2), false).isEmpty(), "wheat does");
        h.assertTrue(tank(h, AT.south().east()).fill(new FluidStack(Fluids.WATER, 1000), DO) == 1000, "water goes in");
        h.onEachTick(() -> fermenter.energy.set(fermenter.energy.capacity()));
        h.runAfterDelay(85, () -> {
            h.assertTrue(fermenter.product.getFluidAmount() == 100 && fermenter.input.stack().isEmpty(), "two wheat are enough for 100 mB, not " + fermenter.product.getFluidAmount());
            h.assertTrue(fermenter.product.getFluid().is(ModFluids.ETHANOL.source), "of ethanol");
            for (int made = 100; made < FermenterBlockEntity.REST; made += FermenterBlockEntity.AMOUNT) {
                fermenter.made(FermenterBlockEntity.AMOUNT);
            }
            h.assertTrue(items.insertItem(1, new ItemStack(ModItems.FERTILIZER.get()), true).getCount() == 1, "nobody puts fertilizer in");
            h.assertTrue(items.extractItem(1, 64, false).is(ModItems.FERTILIZER), "a fertilizer for 2 buckets");
            h.succeed();
        });
    }

    /** A single seed isn't enough for 50 mB, but it must not keep the wheat out that waits in the pipe. */
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void lastSeedDoesntBlockTheFermenter(GameTestHelper h) {
        ElectricTests.build(h, AT, ModBlocks.FERMENTER.get());
        FermenterBlockEntity fermenter = h.getBlockEntity(AT);
        fermenter.water.setFluid(new FluidStack(Fluids.WATER, 1000));
        fermenter.energy.set(fermenter.energy.capacity());
        h.assertTrue(fermenter.input.insertItem(0, new ItemStack(Items.WHEAT_SEEDS), false).isEmpty(), "a seed goes in");
        h.assertTrue(fermenter.input.insertItem(0, new ItemStack(Items.WHEAT), false).getCount() == 1, "and there is one slot");
        h.startSequence().thenWaitUntil(() -> h.assertTrue(fermenter.input.insertItem(0, new ItemStack(Items.WHEAT), true).isEmpty(), "now the wheat can go in"))
                .thenExecute(() -> h.assertTrue(fermenter.product.isEmpty(), "30 mB are not enough yet"))
                .thenExecute(() -> fermenter.input.insertItem(0, new ItemStack(Items.WHEAT), false))
                .thenWaitUntil(() -> h.assertTrue(fermenter.product.getFluidAmount() == 50, "both together are"))
                .thenSucceed();
    }

    /** Four parts oil and one part ethanol, through either side. */
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void refineryMakesBiodiesel(GameTestHelper h) {
        ElectricTests.build(h, AT, ModBlocks.REFINERY.get());
        RefineryBlockEntity refinery = h.getBlockEntity(AT);
        refinery.raw.setFluid(new FluidStack(ModFluids.KEROSENE.source, 40));
        refinery.change();
        h.assertTrue(refinery.raw.isEmpty(), "no kerosene in the way");
        refinery.energy.set(refinery.energy.capacity());
        IFluidHandler left = tank(h, AT.west()), right = tank(h, AT.east()), back = tank(h, AT.south());
        h.assertTrue(left.fill(new FluidStack(ModFluids.PLANT_OIL.source, 100), DO) == 100 && right.fill(new FluidStack(ModFluids.PLANT_OIL.source, 20), DO) == 20, "oil on both sides");
        h.assertTrue(left.fill(new FluidStack(ModFluids.ETHANOL.source, 100), DO) == 100 && left.fill(new FluidStack(Fluids.WATER, 100), DO) == 0, "ethanol too, but no water");
        h.assertTrue(back.fill(new FluidStack(ModFluids.ETHANOL.source, 100), DO) == 0, "nothing goes in at the back");
        h.onEachTick(() -> refinery.energy.set(refinery.energy.capacity()));
        h.runAfterDelay(100, () -> {
            FluidStack made = back.drain(1000, DO);
            h.assertTrue(made.is(ModFluids.BIODIESEL.source) && made.getAmount() == 150, "120 mB of oil are enough for 150 mB, got " + made);
            h.assertTrue(refinery.raw.isEmpty() && refinery.ethanol.getFluidAmount() == 70, "with 30 mB of ethanol");
            h.succeed();
        });
    }

    /** Whatever is in a tank for diesel, more of either goes in, and nothing else. */
    @GameTest(template = "empty")
    public static void dieselAndBiodieselMix(GameTestHelper h) {
        DieselTank tank = new DieselTank(1);
        h.assertTrue(tank.fill(new FluidStack(ModFluids.BIODIESEL.source, 300), DO) == 300 && tank.fill(new FluidStack(ModFluids.DIESEL.source, 900), DO) == 700, "should take both");
        h.assertTrue(tank.getFluid().is(ModFluids.BIODIESEL.source) && tank.getFluidAmount() == 1000, "as one");
        tank.drain(500, DO);
        h.assertTrue(tank.fill(new FluidStack(ModFluids.KEROSENE.source, 100), DO) == 0, "but no kerosene");
        h.succeed();
    }

    /** 6 ticks for 1 mB of biodiesel, 3 for ethanol, and no lava. */
    @GameTest(template = "empty")
    public static void combustionGeneratorBurnsBiofuel(GameTestHelper h) {
        h.setBlock(AT, ModBlocks.COMBUSTION_GENERATOR.get());
        FluidGeneratorBlockEntity generator = h.getBlockEntity(AT);
        IFluidHandler tank = tank(h, AT);
        h.assertTrue(tank.fill(new FluidStack(Fluids.LAVA, 100), DO) == 0, "no lava");
        for (var fuel : new Object[][] {{ModFluids.BIODIESEL, 10}, {ModFluids.ETHANOL, 20}}) {
            var liquid = (Liquid) fuel[0];
            h.assertTrue(tank.fill(new FluidStack(liquid.source, 100), DO) == 100, "takes " + liquid);
            for (int tick = 0; tick < 60; tick++) {
                generator.energy.set(0);
                generator.serverTick();
            }
            h.assertTrue(generator.fuel.getFluidAmount() == 100 - (int) fuel[1], "60 ticks should burn " + fuel[1] + " mB, left " + generator.fuel.getFluidAmount());
            generator.fuel.setFluid(FluidStack.EMPTY);
        }
        h.succeed();
    }
}
