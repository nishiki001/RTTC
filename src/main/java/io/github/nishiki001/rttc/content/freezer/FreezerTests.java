package io.github.nishiki001.rttc.content.freezer;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Items;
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
}
