package io.github.nishiki001.rttc.content.pipe;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.fluid.TankBlockEntity;
import io.github.nishiki001.rttc.content.fluid.TankMaterial;
import io.github.nishiki001.rttc.content.steam.BoilerBlockEntity;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class FluidPipeTests {
    private static final String EMPTY = "empty";
    /** A row of pipes along x. */
    private static final BlockPos FIRST = new BlockPos(1, 2, 2);

    private FluidPipeTests() {}

    /** Placed as a player does: it connects to what is there, and what is there to it. */
    private static void place(GameTestHelper h, BlockPos pos, Block block) {
        BlockPos at = h.absolutePos(pos);
        ServerLevel level = h.getLevel();
        level.setBlockAndUpdate(at, Block.updateFromNeighbourShapes(block.defaultBlockState(), level, at));
    }

    private static void row(GameTestHelper h, int length) {
        for (int i = 0; i < length; i++) {
            place(h, FIRST.east(i), ModBlocks.FLUID_PIPE.get());
        }
    }

    private static TankBlockEntity tank(GameTestHelper h, BlockPos pos) {
        place(h, pos, ModBlocks.TANKS.get(TankMaterial.GLASS).get());
        return h.getBlockEntity(pos);
    }

    /** From below the first pipe. */
    private static int push(GameTestHelper h, Fluid fluid, int amount, FluidAction action) {
        IFluidHandler pipe = h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(FIRST), Direction.DOWN);
        return pipe.fill(new FluidStack(fluid, amount), action);
    }

    @GameTest(template = EMPTY)
    public static void fluidPipesShareEvenly(GameTestHelper h) {
        row(h, 4);
        TankBlockEntity a = tank(h, FIRST.above()), b = tank(h, FIRST.east(4)), c = tank(h, FIRST.east(2).north());
        h.assertTrue(push(h, Fluids.WATER, 900, FluidAction.SIMULATE) == 900 && a.tank.isEmpty(), "only asking must not move anything");
        h.assertTrue(push(h, Fluids.WATER, 900, FluidAction.EXECUTE) == 900, "should take it all");
        h.assertTrue(a.tank.getFluidAmount() == 300 && b.tank.getFluidAmount() == 300 && c.tank.getFluidAmount() == 300, "should share evenly");
        a.tank.fill(new FluidStack(Fluids.WATER, 1_000_000), FluidAction.EXECUTE);
        c.tank.setFluid(new FluidStack(Fluids.LAVA, 1000));
        h.assertTrue(push(h, Fluids.WATER, 900, FluidAction.EXECUTE) == 900 && b.tank.getFluidAmount() == 1200, "all of it should go where there is room");
        h.assertTrue(push(h, Fluids.WATER, 1_000_000, FluidAction.EXECUTE) == 14800, "should tell how much really fitted");
        h.assertTrue(push(h, Fluids.WATER, 1000, FluidAction.EXECUTE) == 0, "should take nothing when all are full");
        h.succeed();
    }

    /** One tank at two pipes is still one tank, and the pipes notice what is built and broken. */
    @GameTest(template = EMPTY)
    public static void fluidPipesNoticeChanges(GameTestHelper h) {
        row(h, 3);
        place(h, FIRST.above(), ModBlocks.FLUID_PIPE.get());
        TankBlockEntity tank = tank(h, FIRST.above().east());
        h.assertTrue(push(h, Fluids.WATER, 1_000_000, FluidAction.SIMULATE) == 16000, "should count the tank once");
        push(h, Fluids.WATER, 1000, FluidAction.EXECUTE);
        h.assertTrue(tank.tank.getFluidAmount() == 1000, "should arrive");
        h.destroyBlock(FIRST.above().east());
        h.assertTrue(push(h, Fluids.WATER, 1000, FluidAction.EXECUTE) == 0, "the tank is gone");
        tank = tank(h, FIRST.east(3));
        h.destroyBlock(FIRST.east());
        h.assertTrue(push(h, Fluids.WATER, 1000, FluidAction.EXECUTE) == 0, "the row is broken");
        place(h, FIRST.east(), ModBlocks.FLUID_PIPE.get());
        h.assertTrue(push(h, Fluids.WATER, 1000, FluidAction.EXECUTE) == 1000 && tank.tank.getFluidAmount() == 1000, "the row is whole again");
        BlockState lonely = h.getBlockState(FIRST.east());
        h.assertTrue(lonely.getValue(FluidPipeBlock.EAST) && !lonely.getValue(FluidPipeBlock.NORTH), "arms only where something is");
        h.succeed();
    }

    /** From tank to tank, never back, and not with a redstone signal. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void fluidExtractorEmptiesTanks(GameTestHelper h) {
        TankBlockEntity from = tank(h, FIRST), to = tank(h, FIRST.east(3));
        from.tank.setFluid(new FluidStack(Fluids.WATER, 1700));
        h.setBlock(FIRST.east().above(), Blocks.REDSTONE_BLOCK);
        place(h, FIRST.east(), ModBlocks.FLUID_EXTRACTOR_PIPE.get());
        place(h, FIRST.east(2), ModBlocks.FLUID_PIPE.get());
        h.onEachTick(() -> h.assertTrue(from.tank.getFluidAmount() + to.tank.getFluidAmount() == 1700, "nothing may be lost or doubled"));
        h.runAfterDelay(30, () -> {
            h.assertTrue(to.tank.isEmpty(), "the signal should stop it");
            h.setBlock(FIRST.east().above(), Blocks.AIR);
        });
        h.runAfterDelay(100, () -> {
            h.assertTrue(to.tank.getFluidAmount() == 1700, "should move everything, got " + to.tank.getFluidAmount());
            h.succeed();
        });
    }

    @GameTest(template = EMPTY)
    public static void machinesComeBeforeTanks(GameTestHelper h) {
        row(h, 3);
        TankBlockEntity tank = tank(h, FIRST.above());
        place(h, FIRST.east(3), ModBlocks.BOILER.get());
        BoilerBlockEntity boiler = h.getBlockEntity(FIRST.east(3));
        push(h, Fluids.WATER, 3000, FluidAction.EXECUTE);
        h.assertTrue(boiler.tank.getFluidAmount() == 3000 && tank.tank.isEmpty(), "the boiler should be served first");
        h.assertTrue(push(h, Fluids.WATER, 3000, FluidAction.EXECUTE) == 3000 && tank.tank.getFluidAmount() == 2000, "the tank should get the rest");
        h.succeed();
    }
}
