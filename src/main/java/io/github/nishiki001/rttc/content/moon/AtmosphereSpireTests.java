package io.github.nishiki001.rttc.content.moon;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.electric.ElectricTests;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public class AtmosphereSpireTests {
    /** It faces north. It is taller than the usual place for a test. */
    private static final BlockPos AT = new BlockPos(0, 2, 17_000);

    private static void load(GameTestHelper h, boolean on) {
        ChunkPos.rangeClosed(new ChunkPos(h.absolutePos(AT)), 1).forEach(chunk -> h.getLevel().setChunkForced(chunk.x, chunk.z, on));
    }

    /** The dome goes up when there is something in reserve, reaches as far as it says, outlasts the oxygen for a while, and goes with the tower. */
    @GameTest(template = "empty", batch = "atmosphere_spire", timeoutTicks = 1200)
    public static void domeHoldsAir(GameTestHelper h) {
        load(h, true);
        ServerLevel level = h.getLevel();
        ElectricTests.build(h, AT, ModBlocks.ATMOSPHERE_SPIRE.get());
        h.setBlock(AT.east(), ModBlocks.BANK_TERMINAL.get());
        h.setBlock(AT.west(), ModBlocks.FLUID_HATCH.get());
        AtmosphereSpireBlockEntity spire = h.getBlockEntity(AT);
        double[] given = {0};
        h.onEachTick(() -> {
            double joules = Math.min(spire.energy.wanted(), AtmosphereSpireBlockEntity.HOLDS / 10.0);
            spire.energy.add(joules);
            given[0] += joules;
        });
        BlockPos middle = AT.south(AtmosphereSpireBlock.TO_MIDDLE);
        int seconds = AtmosphereSpireBlockEntity.START + 5;
        h.startSequence().thenWaitUntil(() -> h.assertTrue(spire.terminalStore() != null, "should stand")).thenExecute(() -> {
            h.assertTrue(spire.reserve() == 0 && !spire.isUp() && given[0] < AtmosphereSpireBlockEntity.HOLDS, "nothing without oxygen");
            IFluidHandler hatch = spire.tankBehind(h.absolutePos(AT.west()));
            h.assertTrue(hatch.fill(new FluidStack(Fluids.WATER, 1000), IFluidHandler.FluidAction.EXECUTE) == 0, "no water");
            hatch.fill(new FluidStack(ModFluids.OXYGEN, seconds * AtmosphereSpireBlockEntity.OXYGEN), IFluidHandler.FluidAction.EXECUTE);
        }).thenWaitUntil(() -> h.assertTrue(spire.isUp(), "should be up")).thenExecute(() -> {
            h.assertTrue(air(h, middle.above(AtmosphereSpireBlockEntity.RADIUS - 1)) && air(h, middle.east(AtmosphereSpireBlockEntity.RADIUS - 1)), "air below the dome");
            h.assertFalse(air(h, middle.east(AtmosphereSpireBlockEntity.RADIUS + 1)), "but not outside");
        }).thenWaitUntil(() -> h.assertTrue(spire.tank.isEmpty(), "uses oxygen")).thenExecute(() -> h.assertTrue(spire.isUp() && spire.reserve() > 0, "has some left"))
                .thenWaitUntil(() -> h.assertFalse(spire.isUp(), "runs out")).thenExecute(() -> {
            h.assertFalse(air(h, middle.above(2)), "no air");
            h.assertTrue(Math.abs(given[0] - seconds * AtmosphereSpireBlockEntity.HOLDS) <= AtmosphereSpireBlockEntity.HOLDS, "paid for every second: " + given[0]);
            spire.tankBehind(h.absolutePos(AT.west())).fill(new FluidStack(ModFluids.OXYGEN, 4000), IFluidHandler.FluidAction.EXECUTE);
        }).thenWaitUntil(() -> h.assertTrue(spire.isUp() && air(h, middle.above(2)), "up again")).thenExecute(() -> h.setBlock(AT.above(), Blocks.REDSTONE_BLOCK))
                .thenWaitUntil(() -> h.assertFalse(spire.isUp() || air(h, middle.above(2)), "a signal stops it")).thenExecute(() -> {
            AirSupplies.of(level).supply(h.absolutePos(middle), AtmosphereSpireBlockEntity.RADIUS, level.getGameTime());
            AtmosphereSpireBlock.PATTERN.forEach(AT, Direction.NORTH, (pos, part) -> h.setBlock(pos, Blocks.AIR));
            h.setBlock(AT, Blocks.AIR);
            h.setBlock(AT.above(), Blocks.AIR);
            h.assertFalse(air(h, middle.above(2)), "gone with the tower");
            load(h, false);
        }).thenSucceed();
    }

    private static boolean air(GameTestHelper h, BlockPos at) {
        return AirSupplies.of(h.getLevel()).reach(Vec3.atCenterOf(h.absolutePos(at)), h.getLevel().getGameTime());
    }
}
