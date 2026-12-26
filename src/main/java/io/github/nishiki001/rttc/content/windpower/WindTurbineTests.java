package io.github.nishiki001.rttc.content.windpower;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.kinetic.Wind;
import io.github.nishiki001.rttc.kinetic.KineticMaterial;
import io.github.nishiki001.rttc.kinetic.KineticPart;
import io.github.nishiki001.rttc.kinetic.ShaftHatchBlock;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class WindTurbineTests {
    private WindTurbineTests() {}

    private static void build(GameTestHelper h, BlockPos at, int size, boolean remove) {
        WindTurbineBlock.SIZES.get(size).forEach(at, Direction.NORTH, (pos, part) -> h.setBlock(pos, remove || part.block() == null ? Blocks.AIR : part.block().get()));
        h.setBlock(at, remove ? Blocks.AIR.defaultBlockState() : ModBlocks.WIND_TURBINE.get().defaultBlockState());
    }

    /** With its blades at the best height and nothing around, high above the other tests. Alone in its batch, because of the others' wind. */
    @GameTest(template = "empty", batch = "wind_turbine", timeoutTicks = 200)
    public static void windTurbineTurns(GameTestHelper h) {
        int ground = h.absolutePos(BlockPos.ZERO).getY();
        BlockPos at = new BlockPos(4, Wind.BEST_HEIGHT - 13 - ground, 3), hub = at.above(13);
        build(h, at, 0, false);
        WindTurbineBlockEntity turbine = h.getBlockEntity(at);
        h.startSequence().thenWaitUntil(() -> h.assertTrue(turbine.supply() > 0 && h.getBlockState(at).getValue(KineticPart.TURNING), "should turn")).thenExecute(() -> {
            turbine.lookAround(h.getLevel());
            int most = turbine.supply();
            h.assertTrue(most >= WindTurbineBlockEntity.POWER * 0.69 && most <= WindTurbineBlockEntity.POWER, "between the weakest and the strongest gust, made " + most);

            h.setBlock(hub.offset(5, 0, -3), Blocks.STONE); // in one of six lines, with 2 of 16 blocks before it
            turbine.lookAround(h.getLevel());
            h.assertTrue(turbine.supply() < most * 0.8 && turbine.supply() > most * 0.6, "should miss what a wall takes, made " + turbine.supply() + " of " + most);
            h.setBlock(hub.offset(5, 0, -3), Blocks.AIR);
            h.setBlock(hub.above(6), Blocks.STONE);
            turbine.lookAround(h.getLevel());
            h.assertTrue(turbine.supply() == 0, "something is in the way of the blades");
            h.setBlock(hub.above(6), Blocks.AIR);

            h.setBlock(hub.above(10), ModBlocks.WINDMILL.get()); // across, and its sails come down to the blades
        }).thenIdle(2).thenExecute(() -> {
            turbine.lookAround(h.getLevel());
            h.assertTrue(turbine.supply() == 0, "should hit the sails of a windmill");
            h.setBlock(hub.above(10), Blocks.AIR);
            turbine.lookAround(h.getLevel());
            int most = turbine.supply();
            h.getLevel().setRainLevel(1);
            h.getLevel().setThunderLevel(1);
            turbine.lookAround(h.getLevel());
            int storm = turbine.supply();
            h.getLevel().setThunderLevel(0);
            turbine.lookAround(h.getLevel());
            int rain = turbine.supply();
            h.getLevel().setRainLevel(0);
            h.assertTrue(storm == 0 && Math.abs(rain - most * 1.3) <= 20, "should brake in a storm and make more in the rain, made " + storm + " and " + rain);

            h.setBlock(at.east(), ModBlocks.SHAFT_HATCH.get().defaultBlockState().setValue(ShaftHatchBlock.FACING, Direction.EAST));
            h.setBlock(at.east(2), ModBlocks.SHAFTS.get(KineticMaterial.STEEL).get().defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.X));
        }).thenIdle(25).thenExecute(() -> {
            h.assertTrue(turbine.isWhole() && h.getBlockState(at.east(2)).getValue(KineticPart.TURNING), "should turn the shaft at its hatch");
            h.setBlock(at.east(2), Blocks.AIR);
            h.setBlock(at.south().above(5), Blocks.AIR);
        }).thenIdle(25).thenExecute(() -> {
            h.assertTrue(!h.getBlockState(at).getValue(KineticPart.TURNING) && !turbine.isWhole(), "should stand still with a hole in its mast");
            build(h, at, 0, true);
        }).thenSucceed();
    }

    /** A higher mast is another size of the same machine. */
    @GameTest(template = "empty", batch = "wind_turbine_high", timeoutTicks = 200)
    public static void windTurbineGrows(GameTestHelper h) {
        BlockPos at = new BlockPos(4, 60, 3);
        build(h, at, 0, false);
        WindTurbineBlockEntity turbine = h.getBlockEntity(at);
        turbine.lookAtShape(h.getLevel());
        h.assertTrue(turbine.isWhole() && turbine.size() == 0, "should be whole");
        build(h, at, 0, true);
        build(h, at, 2, false);
        WindTurbineBlockEntity higher = h.getBlockEntity(at);
        higher.lookAtShape(h.getLevel());
        h.assertTrue(higher.isWhole() && higher.size() == 2, "should be the highest one now");
        WindTurbineBlockEntity loaded = new WindTurbineBlockEntity(higher.getBlockPos(), higher.getBlockState());
        loaded.loadCustomOnly(higher.saveCustomOnly(h.getLevel().registryAccess()), h.getLevel().registryAccess());
        h.assertTrue(loaded.isWhole() && loaded.size() == 2, "should remember that");
        build(h, at, 2, true);
        h.succeed();
    }
}
