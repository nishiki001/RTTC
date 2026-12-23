package io.github.nishiki001.rttc.content.farming;

import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.FluidStack;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.block.FarmBlock;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** The sprinkler. */
@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class SprinklerTests {
    private static final String EMPTY = "empty";

    private SprinklerTests() {}

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void sprinklerWetsField(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 3, 3), crop = new BlockPos(1, 3, 1), fire = new BlockPos(5, 3, 5);
        h.setBlock(crop.below(), Blocks.FARMLAND);
        h.setBlock(crop, Blocks.WHEAT);
        h.setBlock(fire.below(), Blocks.NETHERRACK);
        h.setBlock(fire, Blocks.FIRE);
        h.setBlock(at, ModBlocks.SPRINKLER.get());
        h.setBlock(at.east(), Blocks.REDSTONE_BLOCK);
        SprinklerBlockEntity sprinkler = h.getBlockEntity(at);
        h.assertTrue(sprinkler.inlet.fill(new FluidStack(Fluids.LAVA, 100), IFluidHandler.FluidAction.EXECUTE) == 0, "no lava");
        h.assertTrue(sprinkler.inlet.fill(new FluidStack(Fluids.WATER, 10), IFluidHandler.FluidAction.EXECUTE) == 10, "water");
        h.runAfterDelay(25, () -> {
            h.assertTrue(sprinkler.inlet.getFluidInTank(0).getAmount() == 10, "it is off");
            h.assertBlockProperty(at, SprinklerBlock.RUNNING, false);
            h.setBlock(at.east(), Blocks.AIR);
        });
        h.runAfterDelay(47, () -> {
            h.assertTrue(sprinkler.inlet.getFluidInTank(0).isEmpty(), "should use it up");
            for (int i = 0; i < 2000; i++) { // what chance would do in time
                sprinkler.water(h.getLevel(), h.absolutePos(new BlockPos(crop.getX(), at.getY() + 1, crop.getZ())));
            }
            sprinkler.water(h.getLevel(), h.absolutePos(new BlockPos(fire.getX(), at.getY() + 1, fire.getZ())));
            h.assertBlockProperty(crop.below(), FarmBlock.MOISTURE, 7);
            h.assertTrue(h.getBlockState(crop).getValue(CropBlock.AGE) > 0, "should grow");
            h.assertBlockPresent(Blocks.AIR, fire);
            h.setBlock(at.below(2), Blocks.FARMLAND);
            sprinkler.water(h.getLevel(), h.absolutePos(at));
            h.assertBlockProperty(at.below(2), FarmBlock.MOISTURE, 7);
            h.setBlock(crop, Blocks.STONE);
            h.setBlock(crop.below(), Blocks.FARMLAND);
            sprinkler.water(h.getLevel(), h.absolutePos(crop));
            h.assertBlockProperty(crop.below(), FarmBlock.MOISTURE, 0); // under a roof
        });
        h.runAfterDelay(70, () -> {
            h.assertBlockProperty(at, SprinklerBlock.RUNNING, false);
            h.succeed();
        });
    }
}
