package io.github.nishiki001.rttc.content.logic;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ObserverBlock;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class LogicTests {
    private static final String EMPTY = "empty";
    private static final BlockPos POS = new BlockPos(3, 2, 3), LEFT = POS.west(), RIGHT = POS.east(), BACK = POS.south(), FRONT = POS.north();
    /** Longer than a plate takes. */
    private static final int WAIT = 5;

    private LogicTests() {}

    /** Its front is north. */
    private static void plate(GameTestHelper h, LogicMode mode, int time) {
        h.setBlock(POS.below(), Blocks.STONE);
        h.setBlock(POS, ModBlocks.LOGIC_PLATE.get().defaultBlockState().setValue(LogicPlateBlock.FACING, Direction.SOUTH).setValue(LogicPlateBlock.MODE, mode).setValue(LogicPlateBlock.TIME, time));
        h.setBlock(FRONT, Blocks.REDSTONE_LAMP);
        h.getLevel().scheduleTick(h.absolutePos(POS), ModBlocks.LOGIC_PLATE.get(), 1);
    }

    private static void signal(GameTestHelper h, BlockPos pos, boolean on) {
        h.setBlock(pos, on ? Blocks.REDSTONE_BLOCK : Blocks.AIR);
    }

    private static boolean isOn(GameTestHelper h) {
        return h.getBlockState(POS).getValue(LogicPlateBlock.POWERED);
    }

    /** All of left, right and back, in every combination: bit 1, 2 and 4 of the numbers in which it should be on. */
    private static void table(GameTestHelper h, LogicMode mode, Integer... on) {
        plate(h, mode, 0);
        var wanted = Set.of(on);
        var steps = h.startSequence();
        for (int i = 0; i < 8; i++) {
            int inputs = i;
            steps = steps.thenExecute(() -> {
                signal(h, LEFT, (inputs & 1) > 0);
                signal(h, RIGHT, (inputs & 2) > 0);
                signal(h, BACK, (inputs & 4) > 0);
            }).thenExecuteAfter(WAIT, () -> h.assertTrue(isOn(h) == wanted.contains(inputs), mode + " with " + inputs + " is " + isOn(h)));
        }
        steps.thenSucceed();
    }

    @GameTest(template = EMPTY)
    public static void logicAnd(GameTestHelper h) {
        table(h, LogicMode.AND, 3, 7);
    }

    @GameTest(template = EMPTY)
    public static void logicOr(GameTestHelper h) {
        table(h, LogicMode.OR, 1, 2, 3, 4, 5, 6, 7);
    }

    @GameTest(template = EMPTY)
    public static void logicXor(GameTestHelper h) {
        table(h, LogicMode.XOR, 1, 2, 5, 6);
    }

    @GameTest(template = EMPTY)
    public static void logicNor(GameTestHelper h) {
        table(h, LogicMode.NOR, 0);
    }

    @GameTest(template = EMPTY)
    public static void logicLatch(GameTestHelper h) {
        plate(h, LogicMode.LATCH, 0);
        h.startSequence().thenExecute(() -> signal(h, LEFT, true)).thenExecuteAfter(WAIT, () -> signal(h, LEFT, false))
                .thenExecuteAfter(WAIT, () -> {
                    h.assertTrue(isOn(h), "left switches it on, and it stays");
                    h.assertBlockProperty(FRONT, RedstoneLampBlock.LIT, true);
                    signal(h, RIGHT, true);
                }).thenExecuteAfter(WAIT, () -> signal(h, RIGHT, false))
                .thenExecuteAfter(WAIT, () -> h.assertFalse(isOn(h), "right switches it off")).thenSucceed();
    }

    @GameTest(template = EMPTY)
    public static void logicToggle(GameTestHelper h) {
        plate(h, LogicMode.TOGGLE, 0);
        h.startSequence().thenExecute(() -> signal(h, BACK, true)).thenExecuteAfter(2 * WAIT, () -> h.assertTrue(isOn(h), "on once"))
                .thenExecute(() -> signal(h, BACK, false)).thenExecuteAfter(WAIT, () -> h.assertTrue(isOn(h), "stays on"))
                .thenExecute(() -> signal(h, BACK, true)).thenExecuteAfter(WAIT, () -> h.assertFalse(isOn(h), "the second one switches it off")).thenSucceed();
    }

    @GameTest(template = EMPTY, timeoutTicks = 120)
    public static void logicPulse(GameTestHelper h) {
        plate(h, LogicMode.PULSE, 1);
        h.startSequence().thenExecuteAfter(WAIT, () -> signal(h, BACK, true)).thenExecuteAfter(WAIT, () -> h.assertTrue(isOn(h), "should start"))
                .thenExecuteAfter(LogicPlateBlock.PULSES[1], () -> h.assertFalse(isOn(h), "should end, though the signal is still there"))
                .thenExecuteAfter(20, () -> h.assertFalse(isOn(h), "only once")).thenExecute(() -> signal(h, BACK, false))
                .thenExecuteAfter(WAIT, () -> signal(h, BACK, true)).thenExecuteAfter(WAIT, () -> h.assertTrue(isOn(h), "and again")).thenSucceed();
    }

    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void logicClock(GameTestHelper h) {
        plate(h, LogicMode.CLOCK, 0);
        int[] pulses = {0};
        boolean[] before = {false};
        h.onEachTick(() -> {
            if (isOn(h) && !before[0]) {
                pulses[0]++;
            }
            before[0] = isOn(h);
        });
        h.runAfterDelay(102, () -> {
            h.assertTrue(pulses[0] >= 9 && pulses[0] <= 11, "should be 10 in 100 ticks: " + pulses[0]);
            signal(h, BACK, true);
        });
        h.runAfterDelay(120, () -> pulses[0] = 0);
        h.runAfterDelay(150, () -> {
            h.assertTrue(pulses[0] == 0 && !isOn(h), "a signal stops it");
            signal(h, BACK, false);
        });
        h.runAfterDelay(180, () -> {
            h.assertTrue(pulses[0] >= 2, "and it goes on");
            h.succeed();
        });
    }

    /** One that switches itself off must not freeze the server, only blink. */
    @GameTest(template = EMPTY)
    public static void logicLoopBlinks(GameTestHelper h) {
        plate(h, LogicMode.NOR, 0);
        for (BlockPos pos : new BlockPos[] {FRONT, FRONT.west(), LEFT}) {
            h.setBlock(pos.below(), Blocks.STONE);
            h.setBlock(pos, Blocks.REDSTONE_WIRE);
        }
        int[] changes = {0};
        boolean[] before = {false};
        h.onEachTick(() -> {
            changes[0] += isOn(h) != before[0] ? 1 : 0;
            before[0] = isOn(h);
        });
        h.runAfterDelay(60, () -> {
            h.assertTrue(changes[0] > 10 && changes[0] < 40, "changes: " + changes[0]);
            h.succeed();
        });
    }

    /** The next tick of a slow clock is far away. Neither a signal nor another mode may wait for it. */
    @GameTest(template = EMPTY, timeoutTicks = 100)
    public static void logicSlowClockStops(GameTestHelper h) {
        plate(h, LogicMode.CLOCK, 3);
        h.startSequence().thenExecuteAfter(WAIT, () -> h.assertTrue(isOn(h), "should have begun")).thenExecute(() -> signal(h, BACK, true))
                .thenExecuteAfter(WAIT, () -> h.assertFalse(isOn(h), "should stop at once")).thenExecute(() -> signal(h, BACK, false))
                .thenExecuteAfter(WAIT, () -> h.assertTrue(isOn(h), "should begin again")).thenExecute(() -> {
                    h.useBlock(POS); // AND
                    signal(h, LEFT, true);
                    signal(h, RIGHT, true);
                }).thenExecuteAfter(WAIT, () -> h.assertTrue(isOn(h), "should be an AND now")).thenExecute(() -> signal(h, LEFT, false))
                .thenExecuteAfter(WAIT, () -> h.assertFalse(isOn(h), "and look at its inputs")).thenSucceed();
    }

    @GameTest(template = EMPTY)
    public static void logicSeesObserver(GameTestHelper h) {
        plate(h, LogicMode.TOGGLE, 0);
        h.setBlock(BACK, Blocks.OBSERVER.defaultBlockState().setValue(ObserverBlock.FACING, Direction.SOUTH));
        h.startSequence().thenExecuteAfter(10, () -> h.setBlock(POS, h.getBlockState(POS).setValue(LogicPlateBlock.POWERED, false).setValue(LogicPlateBlock.INPUT, false)))
                .thenExecuteAfter(WAIT, () -> h.setBlock(BACK.south(), Blocks.STONE)).thenExecuteAfter(10, () -> h.assertTrue(isOn(h), "should have seen the pulse")).thenSucceed();
    }

    /** A pulse from behind turns it, the signal comes when the sand is through and only at the front, and turning it early sends back what has run down. */
    @GameTest(template = "empty", timeoutTicks = 500)
    public static void hourglassRunsThrough(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 2, 3), front = at.south(), behind = at.north(), beside = at.east();
        h.setBlock(at, ModBlocks.HOURGLASS.get().defaultBlockState().setValue(HourglassBlock.FACING, h.getTestRotation().rotate(Direction.SOUTH)));
        for (BlockPos lamp : List.of(front, beside)) {
            h.setBlock(lamp, Blocks.REDSTONE_LAMP);
        }
        HourglassBlockEntity glass = h.getBlockEntity(at);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.setShiftKeyDown(true);
        for (int i = 0; i < HourglassBlockEntity.SECONDS.length - 1; i++) {
            h.useBlock(at, player);
        }
        player.setShiftKeyDown(false);
        h.assertTrue(!glass.isRunning() && glass.signal() == 0, "all of it is at the bottom");
        h.startSequence().thenIdle(2).thenExecute(() -> h.setBlock(behind, Blocks.REDSTONE_BLOCK)).thenExecuteAfter(60, () -> {
            h.assertTrue(glass.left() > 135 && glass.left() < 145 && glass.signal() == 11, "10 seconds, left " + glass.left());
            h.assertBlockProperty(front, RedstoneLampBlock.LIT, false);
            h.useBlock(at, player);
            h.assertTrue(glass.left() > 55 && glass.left() < 65, "what ran down runs back, left " + glass.left());
        }).thenExecuteAfter(50, () -> h.assertBlockProperty(front, RedstoneLampBlock.LIT, false)).thenExecuteAfter(15, () -> {
            h.assertBlockProperty(front, RedstoneLampBlock.LIT, true);
            h.assertBlockProperty(beside, RedstoneLampBlock.LIT, false);
            h.useBlock(at, player);
            h.assertTrue(glass.left() == 200, "all of it again");
        }).thenExecuteAfter(10, () -> h.assertBlockProperty(front, RedstoneLampBlock.LIT, false)).thenExecuteAfter(195, () -> h.assertBlockProperty(front, RedstoneLampBlock.LIT, true)).thenSucceed();
    }
}
