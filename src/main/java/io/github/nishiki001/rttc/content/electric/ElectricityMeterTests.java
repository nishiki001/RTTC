package io.github.nishiki001.rttc.content.electric;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.electric.ElectricNetworks;
import io.github.nishiki001.rttc.electric.FacingElectricBlock;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** From the west to the east: a full accumulator or a terminal, a cable, the meter, a cable, an empty accumulator. */
@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class ElectricityMeterTests {
    private static final BlockPos FROM = new BlockPos(1, 2, 3), METER = FROM.east(2), TO = METER.east(2);

    private ElectricityMeterTests() {}

    private static void place(GameTestHelper h, BlockPos pos, BlockState state) {
        h.setBlock(pos, state);
        BlockPos at = h.absolutePos(pos);
        h.getLevel().setBlockAndUpdate(at, Block.updateFromNeighbourShapes(h.getLevel().getBlockState(at), h.getLevel(), at));
    }

    private static ElectricityMeterBlockEntity meter(GameTestHelper h, Direction front) {
        place(h, METER, ModBlocks.ELECTRICITY_METER.get().defaultBlockState().setValue(FacingElectricBlock.FACING, front));
        place(h, METER.west(), ModBlocks.INSULATED_COPPER_CABLE.get().defaultBlockState());
        place(h, METER.east(), ModBlocks.INSULATED_COPPER_CABLE.get().defaultBlockState());
        return h.getBlockEntity(METER);
    }

    private static AccumulatorBlockEntity accumulator(GameTestHelper h, BlockPos pos, int joules) {
        place(h, pos, ModBlocks.ACCUMULATOR.get().defaultBlockState());
        AccumulatorBlockEntity accumulator = h.getBlockEntity(pos);
        accumulator.energy.set(joules);
        return accumulator;
    }

    /** Who looks at the front from the south has the west on the left. What it counts arrives, but for the loss in one cable. */
    @GameTest(template = "empty")
    public static void meterCounts(GameTestHelper h) {
        AccumulatorBlockEntity from = accumulator(h, FROM, 100_000), to = accumulator(h, TO, 0);
        ElectricityMeterBlockEntity meter = meter(h, Direction.SOUTH);
        h.runAfterDelay(60, () -> {
            h.assertTrue(to.energy.energy() > 3000 && from.energy.energy() < 100_000, "power should go through, arrived " + to.energy.energy());
            h.assertTrue(Math.abs(meter.counted() * (1 - Voltage.LOW.loss) - to.energy.energy()) < 1, "should count it, counted " + meter.counted() + " of " + to.energy.energy());
            meter.reset();
            h.assertTrue(meter.counted() == 0, "should begin again");
            h.succeed();
        });
    }

    /** Turned around, it lets nothing through. */
    @GameTest(template = "empty")
    public static void meterHasADirection(GameTestHelper h) {
        AccumulatorBlockEntity to = accumulator(h, TO, 0);
        accumulator(h, FROM, 100_000);
        ElectricityMeterBlockEntity meter = meter(h, Direction.NORTH);
        h.runAfterDelay(60, () -> {
            h.assertTrue(to.energy.energy() == 0 && meter.counted() == 0, "nothing should go backwards");
            h.assertTrue(meter.port(Direction.NORTH) == null && meter.port(Direction.UP) == null && meter.port(null) == null, "cables only fit on two sides");
            h.succeed();
        });
    }

    /** To the joule, and it goes on after a reset. */
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void meterStopsAtItsLimit(GameTestHelper h) {
        AccumulatorBlockEntity to = accumulator(h, TO, 0);
        accumulator(h, FROM, 100_000);
        ElectricityMeterBlockEntity meter = meter(h, Direction.SOUTH);
        CompoundTag tag = meter.saveWithoutMetadata(h.getLevel().registryAccess());
        tag.putDouble("counted", ElectricityMeterBlockEntity.KILOWATT_HOUR - 1000);
        meter.loadWithComponents(tag, h.getLevel().registryAccess());
        meter.nextLimit(); // 1 kWh
        h.runAfterDelay(60, () -> {
            h.assertTrue(Math.abs(to.energy.energy() - 1000 * (1 - Voltage.LOW.loss)) < 1, "should stop after the last 1000 J, let through " + to.energy.energy());
            h.assertTrue(meter.reading().part() == 1, "a gauge should show that");
            meter.reset();
            h.runAfterDelay(40, () -> {
                h.assertTrue(to.energy.energy() > 2000, "should go on after a reset");
                h.succeed();
            });
        });
    }

    /** It takes on the 1000 V of its cable instead of going up in smoke, and gives them on. */
    @GameTest(template = "empty")
    public static void meterTakesAnyVoltage(GameTestHelper h) {
        place(h, FROM, ModBlocks.POWER_TERMINAL.get().defaultBlockState());
        h.<PowerTerminalBlockEntity>getBlockEntity(FROM).energy.set(1000);
        place(h, TO, ModBlocks.TRANSFORMER.get().defaultBlockState().setValue(TransformerBlock.FACING, Direction.WEST));
        ElectricityMeterBlockEntity meter = meter(h, Direction.SOUTH);
        h.runAfterDelay(60, () -> {
            h.assertBlockPresent(ModBlocks.ELECTRICITY_METER.get(), METER);
            h.assertTrue(voltageBehind(h) == Voltage.HIGH, "should have 1000 V behind it");
            h.assertTrue(meter.counted() > 900, "the transformer should get its power, counted " + meter.counted());
            h.succeed();
        });
    }

    /** 100 V before it and 1000 V behind it: it doesn't blow up, and it is no free transformer. Without a cable before it nothing is left of its 1000 V. */
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void meterSurvivesOtherVoltages(GameTestHelper h) {
        place(h, TO, ModBlocks.POWER_TERMINAL.get().defaultBlockState());
        accumulator(h, FROM, 100_000);
        ElectricityMeterBlockEntity meter = meter(h, Direction.SOUTH);
        h.runAfterDelay(30, () -> {
            h.assertBlockPresent(ModBlocks.ELECTRICITY_METER.get(), METER);
            double counted = meter.counted();
            h.setBlock(FROM, Blocks.AIR);
            h.setBlock(TO, Blocks.AIR);
            place(h, FROM, ModBlocks.POWER_TERMINAL.get().defaultBlockState());
            h.<PowerTerminalBlockEntity>getBlockEntity(FROM).energy.set(1000);
            h.runAfterDelay(10, () -> {
                h.assertTrue(counted == 0 && voltageBehind(h) == Voltage.HIGH, "should have counted nothing, counted " + counted + ", and have 1000 V now");
                h.setBlock(METER.west(), Blocks.AIR);
                h.runAfterDelay(5, () -> {
                    h.assertTrue(voltageBehind(h) == Voltage.LOW, "nothing gives it 1000 V any more");
                    h.succeed();
                });
            });
        });
    }

    private static Voltage voltageBehind(GameTestHelper h) {
        return ElectricNetworks.at(h.getLevel(), h.absolutePos(METER.east())).voltage();
    }

    /** With a cable around it, the power would go in circles and be counted again and again. */
    @GameTest(template = "empty")
    public static void meterStopsWhenBypassed(GameTestHelper h) {
        accumulator(h, FROM, 100_000);
        ElectricityMeterBlockEntity meter = meter(h, Direction.SOUTH);
        for (int x = -1; x <= 1; x++) {
            place(h, METER.offset(x, 1, 0), ModBlocks.INSULATED_COPPER_CABLE.get().defaultBlockState());
        }
        h.runAfterDelay(30, () -> {
            double before = meter.counted();
            h.runAfterDelay(30, () -> {
                h.assertTrue(meter.counted() - before < 1, "should count nothing, counted " + (meter.counted() - before));
                h.succeed();
            });
        });
    }
}
