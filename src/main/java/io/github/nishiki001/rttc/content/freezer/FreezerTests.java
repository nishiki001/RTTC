package io.github.nishiki001.rttc.content.freezer;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.electric.Cooling;
import io.github.nishiki001.rttc.electric.ElectricNetwork;
import io.github.nishiki001.rttc.electric.ElectricNetworks;
import io.github.nishiki001.rttc.electric.SuperconductingCableBlock;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class FreezerTests {
    private static final BlockPos PLACE = new BlockPos(3, 2, 3), FRONT = PLACE.north();

    private FreezerTests() {}

    private static void work(GameTestHelper h, FreezerBlockEntity freezer, Fluid fluid) {
        freezer.fluids.fill(new FluidStack(fluid, 1000), IFluidHandler.FluidAction.EXECUTE);
        for (int i = 0; i <= FreezerBlockEntity.SECONDS; i++) {
            freezer.energy.set(2 * FreezerBlockEntity.WATTS);
            freezer.second(h.getLevel());
        }
    }

    /** One stack stays inside for pipes and hoppers, and what doesn't stack with it waits. */
    @GameTest(template = "empty")
    public static void freezesWaterAndLava(GameTestHelper h) {
        h.setBlock(FRONT, Blocks.CHEST);
        h.setBlock(PLACE, ModBlocks.FREEZER.get());
        FreezerBlockEntity freezer = h.getBlockEntity(PLACE);
        freezer.fluids.fill(new FluidStack(Fluids.WATER, 1000), IFluidHandler.FluidAction.EXECUTE);
        freezer.second(h.getLevel());
        h.assertTrue(freezer.fluids.fill(new FluidStack(Fluids.LAVA, 1000), IFluidHandler.FluidAction.SIMULATE) == 0, "one at a time");
        freezer.fluids.fill(new FluidStack(Fluids.WATER, 1000), IFluidHandler.FluidAction.EXECUTE);
        work(h, freezer, Fluids.EMPTY);
        work(h, freezer, Fluids.EMPTY);
        IItemHandler outlet = h.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, h.absolutePos(PLACE), Direction.DOWN);
        h.assertTrue(outlet.getStackInSlot(0).is(Items.ICE) && outlet.getStackInSlot(0).getCount() == 2, "should be ice, there is " + outlet.getStackInSlot(0));
        h.assertTrue(h.<ChestBlockEntity>getBlockEntity(FRONT).isEmpty(), "and stay inside");
        h.assertTrue(outlet.insertItem(0, new ItemStack(Items.ICE), true).getCount() == 1, "nobody puts ice in");
        h.assertTrue(freezer.fluids.getFluidInTank(0).isEmpty(), "a bucket each");
        work(h, freezer, Fluids.LAVA);
        h.assertTrue(freezer.fluids.getFluidInTank(0).getAmount() == 1000 && outlet.getStackInSlot(0).is(Items.ICE), "obsidian should wait for the ice");
        outlet.extractItem(0, 64, false);
        work(h, freezer, Fluids.EMPTY);
        h.assertTrue(outlet.getStackInSlot(0).is(Items.OBSIDIAN), "and come then");
        h.succeed();
    }

    /** From the compressor through the freezer into the cryostat, with somebody who carries it: nothing goes anywhere by itself. */
    @GameTest(template = "empty", timeoutTicks = 150)
    public static void airBecomesNitrogen(GameTestHelper h) {
        BlockPos air = PLACE.south();
        h.setBlock(air, ModBlocks.AIR_COMPRESSOR.get());
        h.setBlock(PLACE, ModBlocks.FREEZER.get());
        h.setBlock(FRONT, ModBlocks.CRYOSTAT.get());
        AirCompressorBlockEntity compressor = h.getBlockEntity(air);
        FreezerBlockEntity freezer = h.getBlockEntity(PLACE);
        CryostatBlockEntity cryostat = h.getBlockEntity(FRONT);
        compressor.second();
        h.assertTrue(compressor.outlet.getFluidInTank(0).isEmpty(), "no power");
        for (int i = 0; i < 30; i++) {
            compressor.energy.set(2 * AirCompressorBlockEntity.WATTS);
            compressor.second();
        }
        h.assertTrue(compressor.energy.energy() == 2 * AirCompressorBlockEntity.WATTS && compressor.outlet.getFluidInTank(0).getAmount() == 4000, "the compressor waits when it is full");
        h.assertTrue(freezer.fluids.getFluidInTank(0).isEmpty(), "and sends nothing next door");
        for (int i = 0; i < 130; i++) {
            compressor.energy.set(2 * AirCompressorBlockEntity.WATTS);
            freezer.energy.set(2 * FreezerBlockEntity.WATTS);
            compressor.second();
            TankAccess.move(compressor.outlet, freezer.fluids, 1000, false);
            freezer.second(h.getLevel());
            TankAccess.move(freezer.fluids, cryostat.inlet, 1000, false);
        }
        h.assertTrue(cryostat.inlet.getFluidInTank(0).is(ModFluids.LIQUID_NITROGEN) && cryostat.inlet.getFluidInTank(0).getAmount() == 4000, "should be full");
        h.assertTrue(freezer.energy.energy() == 2 * FreezerBlockEntity.WATTS, "and the freezer waits");
        h.succeed();
    }

    /** The cable goes through it, not past it. It cools down within half a minute, stays cold, and gets warm without nitrogen. */
    @GameTest(template = "empty", timeoutTicks = 450)
    public static void cryostatCoolsItsCable(GameTestHelper h) {
        BlockPos beside = PLACE.south(), left = PLACE.west(), right = PLACE.east();
        h.setBlock(PLACE, ModBlocks.CRYOSTAT.get());
        for (BlockPos pos : new BlockPos[] {beside, left, right}) {
            h.setBlock(pos, Block.updateFromNeighbourShapes(ModBlocks.SUPERCONDUCTING_CABLE.get().defaultBlockState(), h.getLevel(), h.absolutePos(pos)));
        }
        ElectricNetwork cable = ElectricNetworks.at(h.getLevel(), h.absolutePos(left));
        h.assertTrue(cable.size() == 3 && ElectricNetworks.at(h.getLevel(), h.absolutePos(right)) == cable, "through it: " + cable.size());
        h.assertTrue(ElectricNetworks.at(h.getLevel(), h.absolutePos(beside)) != cable, "but not at its side");
        CryostatBlockEntity cryostat = h.getBlockEntity(PLACE);
        h.assertTrue(CryostatBlockEntity.cost(100, Cooling.COLDEST + 1.12) == 100 && CryostatBlockEntity.cost(100, Cooling.ROOM) == 400, "1 mB for each block, four while it is warm");
        cryostat.inlet.fill(new FluidStack(ModFluids.LIQUID_NITROGEN, 1000), IFluidHandler.FluidAction.EXECUTE);
        h.runAfterDelay(400, () -> {
            h.assertTrue(cryostat.kelvin() < Cooling.COLDEST + 2, "should be cold, is " + cryostat.kelvin());
            h.assertTrue(h.getBlockState(left).getValue(SuperconductingCableBlock.COLD) && !h.getBlockState(beside).getValue(SuperconductingCableBlock.COLD), "one sees the nitrogen in the cold one");
            h.assertTrue(ElectricNetworks.at(h.getLevel(), h.absolutePos(left)) == cable, "and it is still the same cable");
            h.setBlock(right, Blocks.AIR);
        });
        h.runAfterDelay(425, () -> {
            h.assertTrue(cryostat.kelvin() < Cooling.COLDEST + 3, "stays cold when somebody changes the cable");
            h.succeed();
        });
        Cooling alone = new Cooling();
        alone.remember(0, Cooling.COLDEST);
        h.assertTrue(Math.abs(alone.limit(0) - Cooling.MOST) < 1 && alone.kelvin(20) > Cooling.COLDEST + 1 && alone.limit(100) < Cooling.MOST, "gets warmer and carries less");
        Cooling frosty = new Cooling();
        frosty.remember(0, Cooling.COLDEST);
        frosty.setAround(0, Cooling.FROST);
        h.assertTrue(CryostatBlockEntity.cost(90, frosty.kelvin(20)) <= 31 && frosty.kelvin(800) < Cooling.CRITICAL && frosty.kelvin(1_000_000) <= Cooling.FROST, "on the ice a third is enough");
        h.assertTrue(alone.kelvin(400) > Cooling.CRITICAL && alone.limit(400) == 0 && alone.kelvin(1_000_000) <= Cooling.ROOM, "until it carries nothing");
    }
}
