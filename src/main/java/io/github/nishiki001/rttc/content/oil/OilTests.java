package io.github.nishiki001.rttc.content.oil;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModWorldgen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class OilTests {
    private static final String EMPTY = "empty";

    private OilTests() {}

    /** The worst place for one: a bit of ground with nothing but air below. The oil must stay in its walls all the same. */
    @GameTest(template = EMPTY)
    public static void wellsAreWatertight(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos ground = h.absolutePos(new BlockPos(3, 0, 3)).atY(120);
        BlockState oil = ModFluids.OIL.block.get().defaultBlockState();
        Iterable<BlockPos> area = BlockPos.betweenClosed(ground.offset(-9, -60, -9), ground.offset(9, 12, 9));
        try {
            for (int seed = 0; seed < 5; seed++) {
                h.assertFalse(place(level, ground, seed), "should need ground");
                BlockPos.betweenClosed(ground.offset(-6, -1, -6), ground.offset(6, 0, 6)).forEach(pos -> level.setBlock(pos, Blocks.STONE.defaultBlockState(), Block.UPDATE_CLIENTS));
                h.assertTrue(place(level, ground, seed), "should fit");
                int blocks = 0;
                for (BlockPos pos : area) {
                    if (level.getBlockState(pos) != oil) {
                        continue;
                    }
                    blocks++;
                    for (Direction side : Direction.values()) {
                        if (pos.getY() <= ground.getY() && side != Direction.UP) {
                            BlockState next = level.getBlockState(pos.relative(side));
                            h.assertTrue(next == oil || next.isSolid(), "leaks at " + pos.subtract(ground) + " to the " + side);
                        }
                    }
                }
                h.assertTrue(blocks >= 250 && blocks <= 1050, "a well of " + blocks);
                area.forEach(pos -> level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS));
            }
        } finally {
            area.forEach(pos -> level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS));
        }
        h.succeed();
    }

    private static boolean place(ServerLevel level, BlockPos ground, long seed) {
        return ModWorldgen.OIL_WELL.get().place(NoneFeatureConfiguration.INSTANCE, level, level.getChunkSource().getGenerator(), RandomSource.create(seed), ground);
    }
}
