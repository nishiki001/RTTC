package io.github.nishiki001.rttc.content.rail;

import static io.github.nishiki001.rttc.content.rail.TrainTests.cart;
import static io.github.nishiki001.rttc.content.rail.TrainTests.couple;
import static io.github.nishiki001.rttc.content.rail.TrainTests.rail;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.electric.ElectricTests;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModEntities;
import io.github.nishiki001.rttc.registry.ModFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class WaterTowerTests {
    /** Higher than the arena, so each has a batch of its own. */
    private static final BlockPos AT = new BlockPos(4, 6, 3), HATCH = AT.south();
    private static final IFluidHandler.FluidAction DO = IFluidHandler.FluidAction.EXECUTE;

    private WaterTowerTests() {}

    private static WaterTowerBlockEntity build(GameTestHelper h) {
        ElectricTests.build(h, AT, ModBlocks.WATER_TOWER.get());
        h.setBlock(HATCH, ModBlocks.FLUID_HATCH.get());
        for (int x = 0; x < 8; x++) {
            rail(h, x, 1, RailShape.EAST_WEST);
        }
        return h.getBlockEntity(AT);
    }

    private static void clear(GameTestHelper h) {
        BlockPos.betweenClosed(2, 6, 3, 6, 9, 7).forEach(pos -> h.setBlock(pos, Blocks.AIR));
    }

    /** Through a hatch into the tower, and from there into the locomotive of a train, but not into its Tank Cart. Oil doesn't go in. */
    @GameTest(template = "empty", batch = "water_tower", timeoutTicks = 200)
    public static void waterTowerFillsLocomotives(GameTestHelper h) {
        WaterTowerBlockEntity tower = build(h);
        IFluidHandler hatch = h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(HATCH), Direction.DOWN);
        h.assertTrue(hatch.fill(new FluidStack(ModFluids.OIL.source, 1000), DO) == 0 && hatch.fill(new FluidStack(Fluids.WATER, 20_000), DO) == 20_000, "only water");
        SteamLocomotive engine = cart(h, ModEntities.LOCOMOTIVE.get(), 2.9, 1);
        TankCart tank = cart(h, ModEntities.TANK_CART.get(), 4.5, 1);
        couple(h, engine);
        h.succeedWhen(() -> {
            int got = engine.water.getFluidInTank(0).getAmount();
            h.assertTrue(got == engine.water.getTankCapacity(0) && tower.tank.getFluidAmount() == 20_000 - got, "should be full, has " + got);
            h.assertTrue(tank.tank.isEmpty(), "a Tank Cart is for something else");
            clear(h);
        });
    }

    /** With a hole in its wall it gives nothing; and rain goes in until it is full. */
    @GameTest(template = "empty", batch = "water_tower_2", timeoutTicks = 200)
    public static void waterTowerNeedsAllItsWalls(GameTestHelper h) {
        WaterTowerBlockEntity tower = build(h);
        tower.collect();
        h.assertTrue(tower.tank.getFluidAmount() == WaterTowerBlockEntity.RAIN, "rain");
        tower.tank.setFluid(new FluidStack(Fluids.WATER, WaterTowerBlockEntity.CAPACITY - 5));
        tower.collect();
        h.assertTrue(tower.tank.getFluidAmount() == WaterTowerBlockEntity.CAPACITY, "full");
        BlockPos wall = AT.above(2);
        h.setBlock(wall, Blocks.AIR);
        SteamLocomotive engine = cart(h, ModEntities.LOCOMOTIVE.get(), 4.5, 1);
        h.runAfterDelay(40, () -> {
            h.assertTrue(engine.water.getFluidInTank(0).isEmpty(), "not with a hole");
            h.setBlock(wall, ModBlocks.TREATED_PLANKS.get());
            h.succeedWhen(() -> {
                h.assertTrue(!engine.water.getFluidInTank(0).isEmpty(), "but now");
                clear(h);
            });
        });
    }
}
