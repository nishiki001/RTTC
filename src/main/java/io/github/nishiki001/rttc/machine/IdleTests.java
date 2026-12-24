package io.github.nishiki001.rttc.machine;

import com.sun.management.ThreadMXBean;
import io.github.nishiki001.rttc.RTTC;
import java.lang.management.ManagementFactory;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class IdleTests {
    private static final BlockPos AT = new BlockPos(3, 2, 3);
    /** Ticks for each block, of which the first ones don't count, and how often each of them. */
    private static final int TICKS = 25, WARM_UP = 5, TIMES = 40;
    /** Bytes a tick. An idle machine takes 0 to 150; one that searches the blocks around it every tick takes thousands. */
    private static final int MOST = 500;

    private IdleTests() {}

    /** Every block of ours that ticks, alone and without anything to do. Measures memory and not time, which would depend on the computer. */
    @GameTest(template = "empty", batch = "idle", timeoutTicks = 10_000)
    public static void idleMachinesDoNextToNothing(GameTestHelper h) {
        List<Block> blocks = BuiltInRegistries.BLOCK.stream().filter(b -> b instanceof EntityBlock && BuiltInRegistries.BLOCK.getKey(b).getNamespace().equals(RTTC.MODID)).toList();
        ThreadMXBean threads = (ThreadMXBean) ManagementFactory.getThreadMXBean();
        List<String> greedy = new ArrayList<>();
        long[] bytes = {0};
        h.onEachTick(() -> {
            int now = (int) h.getTick(), tick = now % TICKS;
            if (now / TICKS >= blocks.size()) {
                h.assertTrue(greedy.isEmpty(), "bytes in each idle tick: " + greedy);
                h.succeed();
                return;
            }
            Block block = blocks.get(now / TICKS);
            if (tick == 0) {
                h.setBlock(AT, Blocks.AIR);
                h.setBlock(AT, block);
                bytes[0] = 0;
            }
            long used = tick(h, threads);
            bytes[0] += tick < WARM_UP ? 0 : used;
            if (tick == TICKS - 1 && bytes[0] / ((TICKS - WARM_UP) * TIMES) > MOST) {
                greedy.add(BuiltInRegistries.BLOCK.getKey(block).getPath() + " " + bytes[0] / ((TICKS - WARM_UP) * TIMES));
            }
        });
    }

    @SuppressWarnings("unchecked")
    private static long tick(GameTestHelper h, ThreadMXBean threads) {
        ServerLevel level = h.getLevel();
        BlockPos pos = h.absolutePos(AT);
        BlockEntity machine = level.getBlockEntity(pos);
        BlockEntityTicker<BlockEntity> ticker = machine == null ? null : (BlockEntityTicker<BlockEntity>) machine.getBlockState().getTicker(level, machine.getType());
        if (ticker == null) {
            return 0;
        }
        long before = threads.getCurrentThreadAllocatedBytes();
        for (int i = 0; i < TIMES && !machine.isRemoved(); i++) {
            ticker.tick(level, pos, machine.getBlockState(), machine);
        }
        return threads.getCurrentThreadAllocatedBytes() - before;
    }
}
