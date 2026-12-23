package io.github.nishiki001.rttc.content.moon;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModFluids;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class GreenhouseTests {
    private static final BlockPos CONTROL = new BlockPos(3, 2, 6);
    private static final List<BlockPos> CANES = BlockPos.betweenClosedStream(2, 2, 2, 4, 2, 4).map(BlockPos::immutable).toList();

    private GreenhouseTests() {}

    /** Five by five inside, with nine canes, which grow without light. */
    private static GreenhouseBlockEntity build(GameTestHelper h, Block roof) {
        BlockPos.betweenClosed(0, 1, 0, 6, 5, 6).forEach(pos -> {
            boolean wall = pos.getX() % 6 == 0 || pos.getZ() % 6 == 0;
            h.setBlock(pos, pos.getY() == 1 ? Blocks.SAND : pos.getY() == 5 ? roof : wall ? Blocks.STONE : Blocks.AIR);
        });
        CANES.forEach(pos -> h.getLevel().setBlock(h.absolutePos(pos), Blocks.SUGAR_CANE.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE));
        h.setBlock(CONTROL, ModBlocks.GREENHOUSE.get().defaultBlockState().setValue(OxygenVentBlock.FACING, Direction.NORTH));
        GreenhouseBlockEntity control = h.getBlockEntity(CONTROL);
        control.energy.set(20_000);
        return control;
    }

    private static int grown(GameTestHelper h) {
        return CANES.stream().mapToInt(pos -> h.getBlockState(pos).is(Blocks.SUGAR_CANE) ? h.getBlockState(pos).getValue(SugarCaneBlock.AGE) : 0).sum();
    }

    /** Nine canes get 9 * 2 / 68.3 random ticks more a second, so about 26 in 100 seconds. */
    @GameTest(template = "empty")
    public static void greenhouseMakesPlantsGrow(GameTestHelper h) {
        GreenhouseBlockEntity control = build(h, ModBlocks.GREENHOUSE_GLASS.get());
        for (int i = 0; i < 100; i++) {
            control.energy.set(20_000);
            control.second(h.getLevel(), true);
        }
        h.assertTrue(h.getBlockState(CONTROL).getValue(OxygenVentBlock.LIT), "should run: " + control.describe().getString());
        h.assertTrue(control.energy.energy() == 20_000 - GreenhouseBlockEntity.WATTS, "should use " + GreenhouseBlockEntity.WATTS + " J a second");
        int grown = grown(h);
        h.assertTrue(grown >= 10 && grown <= 50, "should grow about 26 times, not " + grown);
        h.succeed();
    }

    /** Neither under a roof of stone, nor with a hole in the wall, nor without power. */
    @GameTest(template = "empty", skyAccess = true)
    public static void greenhouseNeedsGlassAndWalls(GameTestHelper h) {
        GreenhouseBlockEntity control = build(h, Blocks.STONE);
        control.second(h.getLevel(), true);
        h.assertFalse(h.getBlockState(CONTROL).getValue(OxygenVentBlock.LIT), "not under stone");
        control = build(h, Blocks.GLASS);
        h.setBlock(new BlockPos(1, 3, 6), Blocks.AIR);
        control.second(h.getLevel(), true);
        h.assertFalse(h.getBlockState(CONTROL).getValue(OxygenVentBlock.LIT), "not with a hole");
        control = build(h, Blocks.GLASS);
        control.energy.set(0);
        control.second(h.getLevel(), true);
        h.assertFalse(h.getBlockState(CONTROL).getValue(OxygenVentBlock.LIT), "not without power");
        h.assertTrue(grown(h) == 0, "nothing should have grown");
        h.succeed();
    }

    /** Pipes and cables in glass keep the room closed, connect to ordinary ones, and count as glass in the roof. */
    @GameTest(template = "empty")
    public static void pipesGoThroughGlass(GameTestHelper h) {
        GreenhouseBlockEntity control = build(h, ModBlocks.GREENHOUSE_GLASS.get());
        int z = 2;
        for (Block pipe : List.of(ModBlocks.GLASS_FLUID_PIPE.get(), ModBlocks.GLASS_ITEM_PIPE.get(), ModBlocks.GLASS_CABLE.get())) {
            h.setBlock(new BlockPos(0, 3, z++), pipe);
        }
        BlockPos roof = new BlockPos(2, 5, 2);
        h.setBlock(roof, ModBlocks.GLASS_FLUID_PIPE.get());
        h.setBlock(roof.below(), ModBlocks.FLUID_PIPE.get());
        control.second(h.getLevel(), true);
        h.assertTrue(h.getBlockState(CONTROL).getValue(OxygenVentBlock.LIT), "should still be closed: " + control.describe().getString());
        h.assertTrue(h.getBlockState(roof.below()).getValue(PipeBlock.UP) && h.getBlockState(roof).getValue(PipeBlock.DOWN), "should connect");
        h.assertTrue(h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(roof), Direction.UP) != null, "machines should find it");
        h.succeed();
    }

    /** The test world has no planets, so this one only believes that it is on one: it needs oxygen, makes air, and makes nothing grow faster. */
    @GameTest(template = "empty")
    public static void greenhouseMakesAirOnPlanets(GameTestHelper h) {
        build(h, ModBlocks.GREENHOUSE_GLASS.get());
        GreenhouseBlockEntity control = new GreenhouseBlockEntity(h.absolutePos(CONTROL), h.getBlockState(CONTROL)) {
            @Override
            protected boolean needsOxygen() {
                return true;
            }
        };
        h.getLevel().setBlockEntity(control);
        control.energy.set(20_000);
        control.second(h.getLevel(), true);
        h.assertFalse(h.getBlockState(CONTROL).getValue(OxygenVentBlock.LIT), "not without oxygen");
        control.tank.fill(new FluidStack(ModFluids.OXYGEN, 4000), IFluidHandler.FluidAction.EXECUTE);
        for (int i = 0; i < 100; i++) {
            control.energy.set(20_000);
            control.second(h.getLevel(), true);
        }
        h.assertTrue(h.getBlockState(CONTROL).getValue(OxygenVentBlock.LIT), "should run with oxygen: " + control.describe().getString());
        h.assertTrue(control.tank.getFluidAmount() < 4000, "should use oxygen");
        h.assertTrue(grown(h) <= 5, "should not grow faster than at home");
        h.succeed();
    }
}
