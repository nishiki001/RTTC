package io.github.nishiki001.rttc.content.dam;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.electric.ElectricTests;
import io.github.nishiki001.rttc.content.electric.PowerTerminalBlockEntity;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class DamTests {
    private static final String EMPTY = "empty";
    /** The controller, which faces north, and the first block of water at its foot. */
    private static final BlockPos AT = new BlockPos(3, 3, 1), WATER = new BlockPos(3, 2, 4);

    private DamTests() {}

    /** A shaft of water, one block wide and so many high, in stone. */
    private static void lake(GameTestHelper h, int high) {
        for (int x = 2; x <= 4; x++) {
            for (int y = 1; y <= 5; y++) {
                for (int z = 4; z <= 5; z++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    boolean water = x == 3 && z == 4 && y >= 2 && y < 2 + high;
                    h.setBlock(pos, water ? Blocks.WATER : Blocks.STONE);
                }
            }
        }
    }

    private static int watts(int height) {
        return WaterTurbineBlockEntity.WATTS * height / (WaterRights.MOST * WaterRights.HIGHEST);
    }

    /** Every block counts by its height. It stops when nobody needs power, and when a part is missing. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void turbineRunsOnALake(GameTestHelper h) {
        lake(h, 4);
        ElectricTests.build(h, AT, ModBlocks.WATER_TURBINE.get());
        PowerTerminalBlockEntity terminal = h.getBlockEntity(WaterTurbineBlock.terminal(h.getBlockState(AT), AT));
        h.runAfterDelay(20, () -> {
            double before = terminal.energy.energy();
            h.runAfterDelay(20, () -> {
                double made = terminal.energy.energy() - before;
                h.assertTrue(Math.abs(made - watts(1 + 2 + 3 + 4)) < 1, "should make " + watts(10) + " W, not " + made);
                h.assertTrue(h.getBlockState(AT).getValue(WaterTurbineBlock.LIT), "and turn");
                terminal.energy.set(terminal.energy.capacity());
                h.runAfterDelay(3, () -> {
                    h.assertTrue(!h.getBlockState(AT).getValue(WaterTurbineBlock.LIT), "stands still when it is full");
                    terminal.energy.set(0);
                    h.setBlock(AT.south(2), Blocks.STONE);
                    h.runAfterDelay(25, () -> {
                        double energy = terminal.energy.energy();
                        h.runAfterDelay(10, () -> {
                            h.assertTrue(terminal.energy.energy() == energy, "stands still without a grate");
                            h.succeed();
                        });
                    });
                });
            });
        });
    }

    @GameTest(template = EMPTY)
    public static void turbineNeedsWaterAndAWayOut(GameTestHelper h) {
        lake(h, 0);
        ElectricTests.build(h, AT, ModBlocks.WATER_TURBINE.get());
        PowerTerminalBlockEntity terminal = h.getBlockEntity(WaterTurbineBlock.terminal(h.getBlockState(AT), AT));
        h.runAfterDelay(10, () -> {
            h.assertTrue(terminal.energy.energy() == 0, "nothing without water");
            lake(h, 4);
            h.setBlock(WaterTurbineBlock.outlet(h.getBlockState(AT), AT), Blocks.STONE);
            h.setBlock(AT, Blocks.AIR); // a new one looks at once
            ElectricTests.build(h, AT, ModBlocks.WATER_TURBINE.get());
            PowerTerminalBlockEntity other = h.getBlockEntity(WaterTurbineBlock.terminal(h.getBlockState(AT), AT));
            h.runAfterDelay(10, () -> {
                h.assertTrue(other.energy.energy() == 0, "nothing while the water can't run off");
                h.succeed();
            });
        });
    }

    /** Each block of water works for one turbine only, and for another one when that is gone. */
    @GameTest(template = EMPTY)
    public static void turbinesShareALake(GameTestHelper h) {
        lake(h, 3);
        WaterRights rights = WaterRights.of(h.getLevel());
        BlockPos water = h.absolutePos(WATER), one = h.absolutePos(AT), other = one.east();
        WaterRights.Lake all = new WaterRights.Lake(3, 6, true), nothing = new WaterRights.Lake(0, 0, true);
        h.runAfterDelay(2, () -> {
            h.assertTrue(rights.take(h.getLevel(), one, water.getY(), List.of(water)).equals(all), "the first takes all");
            h.assertTrue(rights.take(h.getLevel(), other, water.getY(), List.of(water)).equals(nothing), "nothing is left");
            h.assertTrue(rights.take(h.getLevel(), one, water.getY(), List.of(water)).equals(all), "it keeps what it has");
            rights.release(one);
            h.assertTrue(rights.take(h.getLevel(), other, water.getY(), List.of(water)).equals(all), "now the other one has it");
            h.assertTrue(rights.take(h.getLevel(), other, water.getY() + 1, List.of(water.above())).equals(new WaterRights.Lake(2, 3, true)), "only what is above it");
            rights.release(other);
            h.succeed();
        });
    }
}
