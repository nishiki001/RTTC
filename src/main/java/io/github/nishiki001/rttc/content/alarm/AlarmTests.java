package io.github.nishiki001.rttc.content.alarm;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class AlarmTests {
    private static final BlockPos WALL = new BlockPos(3, 2, 3), ALARM = WALL.north();

    private AlarmTests() {}

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void alarmHowlsWithSignal(GameTestHelper h) {
        h.setBlock(WALL, Blocks.STONE);
        h.setBlock(ALARM, ModBlocks.ALARM.get());
        h.assertBlockProperty(ALARM, AlarmBlock.POWERED, false);
        h.setBlock(ALARM.above(), Blocks.REDSTONE_BLOCK);
        h.assertBlockProperty(ALARM, AlarmBlock.POWERED, true);
        h.runAfterDelay(AlarmBlock.TICKS + 5, () -> {
            h.assertTrue(h.getLevel().getBlockTicks().hasScheduledTick(h.absolutePos(ALARM), ModBlocks.ALARM.get()), "should go on");
            h.setBlock(ALARM.above(), Blocks.AIR);
            h.assertBlockProperty(ALARM, AlarmBlock.POWERED, false);
        });
        h.runAfterDelay(2 * AlarmBlock.TICKS + 10, () -> {
            h.assertFalse(h.getLevel().getBlockTicks().hasScheduledTick(h.absolutePos(ALARM), ModBlocks.ALARM.get()), "should be silent");
            h.setBlock(WALL, Blocks.AIR);
            h.assertBlockPresent(Blocks.AIR, ALARM);
            h.succeed();
        });
    }
}
