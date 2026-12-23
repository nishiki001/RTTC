package io.github.nishiki001.rttc.content.gauge;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.StorePort;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RedStoneWireBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class GaugeTests {
    private static final String EMPTY = "empty";
    private static final BlockPos BLOCK = new BlockPos(3, 1, 3), GAUGE = BLOCK.south();

    private GaugeTests() {}

    private static void hang(GameTestHelper h, int mark) {
        h.setBlock(GAUGE, ModBlocks.GAUGE.get().defaultBlockState().setValue(GaugeBlock.FACING, Direction.SOUTH).setValue(GaugeBlock.MARK, mark));
    }

    private static void fill(GameTestHelper h, int slots) {
        ChestBlockEntity chest = h.getBlockEntity(BLOCK);
        for (int i = 0; i < 27; i++) {
            chest.setItem(i, i < slots ? new ItemStack(Items.STONE, 64) : ItemStack.EMPTY);
        }
    }

    @GameTest(template = EMPTY, timeoutTicks = 60)
    public static void gaugeShowsHowFullAChestIs(GameTestHelper h) {
        h.setBlock(BLOCK, Blocks.CHEST);
        hang(h, 0);
        BlockPos wire = GAUGE.south();
        h.setBlock(wire.below(), Blocks.STONE);
        h.setBlock(wire, Blocks.REDSTONE_WIRE);
        h.runAfterDelay(13, () -> {
            h.assertBlockProperty(GAUGE, GaugeBlock.LEVEL, 0);
            fill(h, 14);
        });
        h.runAfterDelay(26, () -> {
            h.assertBlockProperty(GAUGE, GaugeBlock.LEVEL, 8);
            h.assertBlockProperty(wire, RedStoneWireBlock.POWER, 8);
            h.assertTrue(h.getLevel().getBestNeighborSignal(h.absolutePos(BLOCK)) == 0, "should not power what it hangs on");
            fill(h, 27);
        });
        h.runAfterDelay(39, () -> {
            h.assertBlockProperty(GAUGE, GaugeBlock.LEVEL, 15);
            h.setBlock(BLOCK, Blocks.AIR);
            h.assertBlockNotPresent(ModBlocks.GAUGE.get(), GAUGE);
            h.killAllEntities();
            h.succeed();
        });
    }

    @GameTest(template = EMPTY, timeoutTicks = 60)
    public static void gaugeWithAMarkIsASwitch(GameTestHelper h) {
        h.setBlock(BLOCK, Blocks.CHEST);
        hang(h, 2);
        fill(h, 12);
        BlockPos wire = GAUGE.south();
        h.setBlock(wire.below(), Blocks.STONE);
        h.setBlock(wire, Blocks.REDSTONE_WIRE);
        h.runAfterDelay(13, () -> {
            h.assertBlockProperty(wire, RedStoneWireBlock.POWER, 0);
            fill(h, 14);
        });
        h.runAfterDelay(26, () -> {
            h.assertBlockProperty(wire, RedStoneWireBlock.POWER, 15);
            h.succeed();
        });
    }

    /** Each kind of machine tells it something, and a stone nothing. */
    @GameTest(template = EMPTY)
    public static void gaugeReadsMachines(GameTestHelper h) {
        h.setBlock(BLOCK, ModBlocks.ACCUMULATOR.get());
        StorePort port = (StorePort) h.getLevel().getCapability(ElectricPort.CAPABILITY, h.absolutePos(BLOCK), Direction.SOUTH);
        port.store().set(port.store().capacity / 2);
        expect(h, 0.5, "accumulator");
        h.setBlock(BLOCK, ModBlocks.BOILER.get());
        expect(h, 0, "boiler");
        h.setBlock(BLOCK, ModBlocks.REACTOR.get());
        expect(h, 0, "reactor");
        h.setBlock(BLOCK, ModBlocks.WATER_WHEEL.get());
        expect(h, 0, "water wheel");
        h.setBlock(BLOCK, ModBlocks.COPPER_CABLE.get());
        expect(h, 0, "cable");
        h.setBlock(BLOCK, ModBlocks.FLUID_PIPE.get());
        expect(h, -1, "fluid pipe");
        h.setBlock(BLOCK, Blocks.STONE);
        expect(h, -1, "stone");
        h.assertTrue(Reading.level(0) == 0 && Reading.level(0.001) == 1 && Reading.level(0.999) == 14 && Reading.level(1) == 15, "scale");
        for (int signal = 2; signal <= 15; signal++) {
            h.assertTrue(Reading.level((signal - 1) / 14.0) == signal, "like a comparator at " + signal);
        }
        for (double mark = 0.25; mark <= 1; mark += 0.25) {
            h.assertTrue(Reading.level(mark - 0.001) < Reading.level(mark), "nothing below a mark counts: " + mark);
        }
        h.succeed();
    }

    private static void expect(GameTestHelper h, double part, String what) {
        Reading reading = Reading.of(h.getLevel(), h.absolutePos(BLOCK), Direction.SOUTH);
        h.assertTrue(part < 0 ? reading == null : reading != null && Math.abs(reading.part() - part) < 0.01, what + ": " + reading);
    }
}
