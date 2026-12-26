package io.github.nishiki001.rttc.content.salt;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.electric.ElectricTests;
import io.github.nishiki001.rttc.content.electric.ElectrolyzerBlockEntity;
import io.github.nishiki001.rttc.content.fluid.TankMaterial;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public class EvaporatorTests {
    private static IFluidHandler tank(GameTestHelper h, BlockPos pos) {
        return h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(pos), Direction.UP);
    }

    /** Under a roof only the fire below works, in the open the sun, too, and at night without a fire nothing. */
    @GameTest(template = "empty", timeoutTicks = 200, skyAccess = true, batch = "evaporator")
    public static void evaporatorNeedsSunOrFire(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 2, 1), middle = at.south(EvaporatorBlock.RADIUS), roof = middle.above(3), fire = middle.below(), outside = middle.east(EvaporatorBlock.RADIUS + 1);
        long time = h.getLevel().getDayTime();
        h.getLevel().setDayTime(6000);
        ElectricTests.build(h, at, ModBlocks.EVAPORATOR.get());
        h.setBlock(outside, ModBlocks.TANKS.get(TankMaterial.GLASS).get());
        h.setBlock(roof, Blocks.STONE);
        ElectricTests.carry(h, middle.east(EvaporatorBlock.RADIUS), outside);
        IFluidHandler in = tank(h, middle.south(EvaporatorBlock.RADIUS)), side = tank(h, middle.east(EvaporatorBlock.RADIUS)), out = tank(h, outside);
        h.assertTrue(side.fill(new FluidStack(Fluids.WATER, 1000), IFluidHandler.FluidAction.EXECUTE) == 0, "no water into the side");
        int[] before = new int[1];
        // light is worked out on a thread of its own, and tests run faster than that
        h.startSequence().thenWaitUntil(() -> h.assertTrue(!h.getLevel().canSeeSky(h.absolutePos(middle.above())), "shade")).thenExecute(() -> h.assertTrue(
                in.fill(new FluidStack(Fluids.WATER, 1000), IFluidHandler.FluidAction.EXECUTE) == 1000, "water goes in at the back")).thenIdle(25).thenExecute(() -> {
            h.assertTrue(h.getBlockState(at).getValue(EvaporatorBlock.FILLED) && !h.getBlockState(at).getValue(EvaporatorBlock.LIT) && out.getFluidInTank(0).isEmpty(), "nothing warms it");
            h.setBlock(fire, Blocks.MAGMA_BLOCK);
        }).thenWaitUntil(() -> h.assertTrue(h.getBlockState(at).getValue(EvaporatorBlock.LIT), "should run")).thenExecute(() -> {
            FluidStack made = out.getFluidInTank(0);
            h.assertTrue(made.is(ModFluids.BRINE.source) && made.getAmount() == EvaporatorBlockEntity.FIRE, "a fire makes " + made.getAmount());
            before[0] = made.getAmount();
            h.setBlock(roof, Blocks.AIR);
        }).thenWaitUntil(() -> h.assertTrue(h.getLevel().canSeeSky(h.absolutePos(middle.above())), "sun")).thenExecute(() -> before[0] = out.getFluidInTank(0).getAmount()).thenExecuteAfter(20, () -> {
            int made = out.getFluidInTank(0).getAmount() - before[0];
            h.assertTrue(made == EvaporatorBlockEntity.FIRE + EvaporatorBlockEntity.SUN, "sun and fire make " + made);
            BlockPos.betweenClosed(middle.offset(-2, 2, -2), middle.offset(2, 3, 2)).forEach(pos -> {
                if (Math.max(Math.abs(pos.getX() - middle.getX()), Math.abs(pos.getZ() - middle.getZ())) == 2) {
                    h.setBlock(pos, ModBlocks.MIRROR.get());
                }
            });
            h.setBlock(middle.offset(2, 3, 2), Blocks.AIR); // so the third one doesn't count
            before[0] = out.getFluidInTank(0).getAmount();
        }).thenExecuteAfter(20, () -> {
            int made = out.getFluidInTank(0).getAmount() - before[0];
            h.assertTrue(made == EvaporatorBlockEntity.FIRE + 2 * EvaporatorBlockEntity.SUN, "two rims of mirrors make " + made);
            h.setBlock(fire, Blocks.AIR);
            h.getLevel().setDayTime(18000);
            before[0] = out.getFluidInTank(0).getAmount();
        }).thenIdle(25).thenExecute(() -> {
            boolean lit = h.getBlockState(at).getValue(EvaporatorBlock.LIT);
            h.getLevel().setDayTime(time);
            h.assertTrue(!lit && out.getFluidInTank(0).getAmount() == before[0], "nothing at night");
        }).thenSucceed();
    }

    /** From water to sodium: the brine goes through a pipe into an electrolyzer by itself. Two buckets of water make one of brine and that two of sodium. */
    @GameTest(template = "empty", timeoutTicks = 1200, skyAccess = true, batch = "evaporator_line")
    public static void waterBecomesSodium(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 2, 1), middle = at.south(EvaporatorBlock.RADIUS), pipe = middle.east(EvaporatorBlock.RADIUS + 1);
        long time = h.getLevel().getDayTime();
        h.getLevel().setDayTime(3000);
        ElectricTests.build(h, at, ModBlocks.EVAPORATOR.get());
        h.setBlock(middle.below(), Blocks.MAGMA_BLOCK);
        h.setBlock(pipe.east(), ModBlocks.ELECTROLYZER.get());
        BlockPos there = h.absolutePos(pipe);
        h.getLevel().setBlockAndUpdate(there, Block.updateFromNeighbourShapes(ModBlocks.FLUID_PIPE.get().defaultBlockState(), h.getLevel(), there));
        ElectrolyzerBlockEntity electrolyzer = h.getBlockEntity(pipe.east());
        ElectricTests.carry(h, pipe.west(), pipe);
        h.onEachTick(() -> electrolyzer.port.give(ElectrolyzerBlockEntity.WATTS / 20.0, 0));
        h.assertTrue(tank(h, middle.south(EvaporatorBlock.RADIUS)).fill(new FluidStack(Fluids.WATER, 4000), IFluidHandler.FluidAction.EXECUTE) == 4000, "room for the water");
        IItemHandler out = h.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, h.absolutePos(pipe.east()), Direction.DOWN);
        h.succeedWhen(() -> {
            int sodium = 0;
            for (int slot = 0; slot < out.getSlots(); slot++) {
                sodium += out.getStackInSlot(slot).is(ModItems.SODIUM) ? out.getStackInSlot(slot).getCount() : 0;
            }
            h.assertTrue(sodium == 4, "should make 4 sodium out of 4 buckets of water, has " + sodium);
            h.getLevel().setDayTime(time);
        });
    }
}
