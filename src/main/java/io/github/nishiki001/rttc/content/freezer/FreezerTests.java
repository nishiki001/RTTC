package io.github.nishiki001.rttc.content.freezer;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.electric.Cooling;
import io.github.nishiki001.rttc.electric.ElectricNetwork;
import io.github.nishiki001.rttc.electric.ElectricNetworks;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class FreezerTests {
    private static final BlockPos PLACE = new BlockPos(3, 2, 3), FRONT = PLACE.north();

    private FreezerTests() {}

    private static void work(GameTestHelper h, FreezerBlockEntity freezer, Fluid fluid) {
        freezer.inlet.fill(new FluidStack(fluid, 1000), IFluidHandler.FluidAction.EXECUTE);
        for (int i = 0; i <= FreezerBlockEntity.SECONDS; i++) {
            freezer.energy.set(2 * FreezerBlockEntity.WATTS);
            freezer.second(h.getLevel());
        }
    }

    /** Into a chest, and it waits while there is a wall. */
    @GameTest(template = "empty")
    public static void freezesWaterAndLava(GameTestHelper h) {
        h.setBlock(FRONT, Blocks.CHEST);
        h.setBlock(PLACE, ModBlocks.FREEZER.get());
        FreezerBlockEntity freezer = h.getBlockEntity(PLACE);
        freezer.inlet.fill(new FluidStack(Fluids.WATER, 1000), IFluidHandler.FluidAction.EXECUTE);
        freezer.second(h.getLevel());
        h.assertTrue(freezer.inlet.fill(new FluidStack(Fluids.LAVA, 1000), IFluidHandler.FluidAction.SIMULATE) == 0, "one at a time");
        freezer.inlet.fill(new FluidStack(Fluids.WATER, 1000), IFluidHandler.FluidAction.EXECUTE);
        work(h, freezer, Fluids.EMPTY);
        work(h, freezer, Fluids.EMPTY);
        ChestBlockEntity chest = h.getBlockEntity(FRONT);
        h.assertTrue(chest.countItem(Items.ICE) == 2, "should be ice, there are " + chest.countItem(Items.ICE));
        h.assertTrue(freezer.inlet.getFluidInTank(0).isEmpty(), "a bucket each");
        work(h, freezer, Fluids.LAVA);
        h.assertContainerContains(FRONT, Items.OBSIDIAN);
        h.setBlock(FRONT, Blocks.STONE);
        work(h, freezer, Fluids.WATER);
        work(h, freezer, Fluids.WATER);
        h.assertTrue(freezer.made().is(Items.ICE) && freezer.inlet.getFluidInTank(0).getAmount() == 1000, "should wait");
        h.succeed();
    }

    /** From the compressor through the freezer into the cryostat, side by side and without pipes; and it waits when nobody takes it. */
    @GameTest(template = "empty", timeoutTicks = 150)
    public static void airBecomesNitrogen(GameTestHelper h) {
        BlockPos air = PLACE.south();
        h.setBlock(air, ModBlocks.AIR_COMPRESSOR.get());
        h.setBlock(PLACE, ModBlocks.FREEZER.get());
        h.setBlock(FRONT, ModBlocks.CRYOSTAT.get());
        AirCompressorBlockEntity compressor = h.getBlockEntity(air);
        FreezerBlockEntity freezer = h.getBlockEntity(PLACE);
        CryostatBlockEntity cryostat = h.getBlockEntity(FRONT);
        compressor.second(h.getLevel());
        h.assertTrue(freezer.inlet.getFluidInTank(0).isEmpty(), "no power");
        for (int i = 0; i < 130; i++) {
            compressor.energy.set(2 * AirCompressorBlockEntity.WATTS);
            freezer.energy.set(2 * FreezerBlockEntity.WATTS);
            compressor.second(h.getLevel());
            freezer.second(h.getLevel());
        }
        h.assertTrue(cryostat.inlet.getFluidInTank(0).is(ModFluids.LIQUID_NITROGEN) && cryostat.inlet.getFluidInTank(0).getAmount() == 4000, "should be full");
        h.assertTrue(freezer.made().isEmpty() && freezer.energy.energy() == 2 * FreezerBlockEntity.WATTS, "and the freezer waits");
        h.assertTrue(compressor.energy.energy() == 2 * AirCompressorBlockEntity.WATTS && freezer.inlet.getFluidInTank(0).getAmount() == 8000, "and so does the compressor");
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
