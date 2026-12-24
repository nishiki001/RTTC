package io.github.nishiki001.rttc.content.geothermal;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.electric.ElectricTests;
import io.github.nishiki001.rttc.content.electric.PowerTerminalBlockEntity;
import io.github.nishiki001.rttc.content.nuclear.SteamTurbineBlock;
import io.github.nishiki001.rttc.content.nuclear.SteamTurbineBlockEntity;
import io.github.nishiki001.rttc.content.nuclear.TurbineRotor;
import io.github.nishiki001.rttc.content.steam.BoilerBlockEntity;
import io.github.nishiki001.rttc.electric.EnergyHatchBlockEntity;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class GeothermalTests {
    private static final IFluidHandler.FluidAction DO = IFluidHandler.FluidAction.EXECUTE;
    /** The exchanger's top, in the middle of the room, and the derrick four blocks above it, which is already out of the room. */
    private static final BlockPos EXCHANGER = new BlockPos(3, 4, 4), PIPE = EXCHANGER.above(4), WELL = PIPE.north(GeothermalWellBlock.RADIUS);

    private GeothermalTests() {}

    private static GeothermalWellBlockEntity build(GameTestHelper h) {
        for (BlockPos pos : BlockPos.betweenClosed(PIPE.offset(-2, -1, -2), PIPE.offset(2, 9, 2))) {
            h.setBlock(pos, Blocks.AIR);
        }
        ElectricTests.build(h, WELL, ModBlocks.GEOTHERMAL_WELL.get());
        return h.getBlockEntity(WELL);
    }

    private static void remove(GameTestHelper h) {
        for (BlockPos pos : BlockPos.betweenClosed(PIPE.offset(-2, 0, -2), PIPE.offset(2, 9, 2))) {
            h.setBlock(pos, Blocks.AIR);
        }
    }

    /** The test world is flat and its ground is at its bottom, so it is hot here. */
    @GameTest(template = "empty", batch = "geothermal", timeoutTicks = 400)
    public static void wellLowersItsPipesAndMakesSteam(GameTestHelper h) {
        ElectricTests.build(h, EXCHANGER, ModBlocks.HEAT_EXCHANGER.get());
        GeothermalWellBlockEntity well = build(h);
        h.setBlock(PIPE.below(2), Blocks.STONE);
        well.pipes.setStackInSlot(0, new ItemStack(ModItems.WELL_PIPE.get(), 2));
        EnergyHatchBlockEntity hatch = h.getBlockEntity(WELL.south(2 * GeothermalWellBlock.RADIUS));
        h.startSequence().thenIdle(50).thenExecute(() -> {
            h.assertTrue(well.depth() == 1 && !well.isConnected(), "should stop at a stone, is at " + well.depth());
            h.setBlock(PIPE.below(2), Blocks.WATER);
        }).thenIdle(40).thenExecute(() -> {
            h.assertTrue(well.depth() == 2 && well.pipes.stack().isEmpty() && !well.isConnected(), "should have gone through the water and run out of pipes");
            well.pipes.setStackInSlot(0, new ItemStack(ModItems.WELL_PIPE.get(), 9));
        }).thenIdle(40).thenExecute(() -> {
            h.assertTrue(well.isConnected() && well.depth() == 3 && well.pipes.stack().getCount() == 8, "should have reached it: " + well.describe().getString());
            h.assertTrue(well.heat() == 100, "hot rock, and no lava: " + well.heat());
            well.water.fill(new FluidStack(Fluids.WATER, 1000), DO);
        }).thenIdle(25).thenExecute(() -> {
            h.assertTrue(well.steam.isEmpty(), "the pump needs power");
            hatch.energy.set(hatch.energy.capacity());
        }).thenWaitUntil(() -> h.assertTrue(!well.steam.isEmpty(), "should make steam")).thenExecute(() -> {
            int made = well.steam.getFluidAmount();
            h.assertTrue(made == 100 * GeothermalWellBlockEntity.STEAM / 30 * 30 && well.water.getFluidAmount() == 1000 - made / 30, "a second's worth out of water, made " + made);
            h.assertTrue(well.tankBehind(h.absolutePos(PIPE.east(2))).fill(new FluidStack(Fluids.WATER, 10), DO) == 10
                    && well.tankBehind(h.absolutePos(PIPE.west(2))).drain(new FluidStack(ModFluids.STEAM, 10), DO).getAmount() == 10, "water in at the left, steam out at the right");
            h.setBlock(PIPE.below(2), Blocks.AIR);
        }).thenWaitUntil(() -> h.assertTrue(well.pipes.stack().getCount() == 7 && well.isConnected(), "should mend its pipe")).thenExecute(well::lowerOrRaise)
                .thenWaitUntil(() -> h.assertTrue(well.depth() == 0, "should take them up again")).thenExecute(() -> {
            h.assertTrue(well.pipes.stack().getCount() == 10 && !well.isConnected() && h.getBlockState(PIPE.below(1)).isAir() && h.getBlockState(PIPE).is(ModBlocks.WELL_PIPE.get()), "all of them, but not the derrick's own");
            remove(h);
        }).thenSucceed();
    }

    /** Lava on all sides makes twice as much, exactly what a turbine takes. */
    @GameTest(template = "empty")
    public static void lavaHeatsTheExchanger(GameTestHelper h) {
        ElectricTests.build(h, EXCHANGER, ModBlocks.HEAT_EXCHANGER.get());
        BlockPos middle = EXCHANGER.below(), pos = h.absolutePos(EXCHANGER);
        h.assertTrue(HeatExchangerBlock.heat(h.getLevel(), pos) == 100, "without lava");
        for (BlockPos at : BlockPos.betweenClosed(middle.offset(-2, -2, -2), middle.offset(2, 2, 2))) {
            int x = Math.abs(at.getX() - middle.getX()), y = Math.abs(at.getY() - middle.getY()), z = Math.abs(at.getZ() - middle.getZ());
            if (Math.max(x, Math.max(y, z)) == 2) {
                Block block = at.equals(EXCHANGER.above()) ? ModBlocks.WELL_PIPE.get() : (x == 2 ? 1 : 0) + (y == 2 ? 1 : 0) + (z == 2 ? 1 : 0) > 1 ? Blocks.STONE : Blocks.LAVA;
                h.setBlock(at, block);
            }
        }
        h.assertTrue(HeatExchangerBlock.heat(h.getLevel(), pos) == 200, "with lava on all sides: " + HeatExchangerBlock.heat(h.getLevel(), pos));
        h.assertTrue(200 * GeothermalWellBlockEntity.STEAM == SteamTurbineBlockEntity.USERS * BoilerBlockEntity.MB * 20, "should be what a turbine takes");
        for (BlockPos at : BlockPos.betweenClosed(middle.offset(-2, -2, -2), middle.offset(2, 2, 2))) {
            h.setBlock(at, Blocks.STONE);
        }
        h.assertTrue(HeatExchangerBlock.heat(h.getLevel(), pos.atY(h.getLevel().getMinBuildHeight() + 41)) == 50, "half as much 25 blocks further up");
        h.assertTrue(HeatExchangerBlock.heat(h.getLevel(), pos.atY(200)) == 0, "nothing high above");
        h.succeed();
    }

    /** The whole way: water down, steam up, through a common pipe into a turbine, and far more power comes out than the pump takes. */
    @GameTest(template = "empty", batch = "geothermal_power", timeoutTicks = 1200)
    public static void wellDrivesATurbine(GameTestHelper h) {
        ElectricTests.build(h, EXCHANGER, ModBlocks.HEAT_EXCHANGER.get());
        GeothermalWellBlockEntity well = build(h);
        well.pipes.setStackInSlot(0, new ItemStack(ModItems.WELL_PIPE.get(), 5));
        well.water.fill(new FluidStack(Fluids.WATER, 4000), DO);
        EnergyHatchBlockEntity hatch = h.getBlockEntity(WELL.south(2 * GeothermalWellBlock.RADIUS));
        BlockPos turbine = new BlockPos(-2, PIPE.getY() - 2, 3);
        ElectricTests.build(h, turbine, ModBlocks.STEAM_TURBINE.get());
        h.setBlock(turbine, h.getBlockState(turbine).setValue(SteamTurbineBlock.ROTOR, TurbineRotor.BRONZE));
        PowerTerminalBlockEntity terminal = h.getBlockEntity(turbine.south(SteamTurbineBlock.TERMINAL));
        for (int x = -2; x <= 0; x++) {
            BlockPos pos = h.absolutePos(new BlockPos(x, PIPE.getY(), PIPE.getZ()));
            h.getLevel().setBlockAndUpdate(pos, Block.updateFromNeighbourShapes(ModBlocks.FLUID_PIPE.get().defaultBlockState(), h.getLevel(), pos));
        }
        ChunkPos chunk = new ChunkPos(h.absolutePos(turbine)); // it stands outside of the arena, where nothing would run
        h.getLevel().setChunkForced(chunk.x, chunk.z, true);
        double[] made = {0};
        h.onEachTick(() -> {
            hatch.energy.set(hatch.energy.capacity());
            made[0] += terminal.energy.energy();
            terminal.energy.set(0);
        });
        int seconds = 40; // it gathers steam and then runs for a while, so it takes some time to see the average
        h.startSequence().thenWaitUntil(() -> h.assertTrue(made[0] > 0, "the turbine should turn: " + well.describe().getString())).thenIdle(40).thenExecute(() -> made[0] = 0).thenIdle(20 * seconds).thenExecute(() -> {
            // hot rock without lava makes half of what a turbine takes
            double watts = made[0] / seconds, expected = TurbineRotor.BRONZE.watts / 2.0;
            h.assertTrue(Math.abs(watts - expected) < expected / 10, "should make " + expected + " W, makes " + watts + ", " + well.steam.getFluidAmount() + " mB of steam wait in the well");
            h.assertTrue(watts > 5 * GeothermalWellBlockEntity.WATTS, "and much more than the pump takes");
            remove(h);
            for (BlockPos pos : BlockPos.betweenClosed(new BlockPos(-3, turbine.getY() - 1, 3), new BlockPos(0, PIPE.getY(), 6))) {
                h.setBlock(pos, Blocks.AIR);
            }
            h.getLevel().setChunkForced(chunk.x, chunk.z, false);
        }).thenSucceed();
    }
}
