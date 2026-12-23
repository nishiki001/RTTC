package io.github.nishiki001.rttc.content.redstone;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.RedStoneWireBlock;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class RedstoneCableTests {
    private static final String EMPTY = "empty";
    /** Longer than a lamp takes to go out. */
    private static final int WAIT = 8;

    private RedstoneCableTests() {}

    /** Like a player does it, so that it connects. */
    private static void cable(GameTestHelper h, DyeColor color, BlockPos... places) {
        for (BlockPos place : places) {
            BlockPos pos = h.absolutePos(place);
            h.getLevel().setBlockAndUpdate(pos, Block.updateFromNeighbourShapes(ModBlocks.REDSTONE_CABLES.get(color).get().defaultBlockState(), h.getLevel(), pos));
        }
    }

    private static void lit(GameTestHelper h, BlockPos lamp, boolean on) {
        h.assertBlockProperty(lamp, RedstoneLampBlock.LIT, on);
    }

    /** Up a wall and around a corner, on, off, and off again when it is cut. */
    @GameTest(template = EMPTY, timeoutTicks = 100)
    public static void redstoneCableClimbs(GameTestHelper h) {
        BlockPos source = new BlockPos(1, 1, 1), lamp = new BlockPos(3, 4, 1);
        cable(h, DyeColor.RED, source.east(), source.east().above(), source.east().above(2), source.east().above(3));
        h.setBlock(lamp, Blocks.REDSTONE_LAMP);
        h.startSequence().thenExecute(() -> h.setBlock(source, Blocks.REDSTONE_BLOCK)).thenExecuteAfter(WAIT, () -> lit(h, lamp, true))
                .thenExecute(() -> h.setBlock(source, Blocks.AIR)).thenExecuteAfter(WAIT, () -> lit(h, lamp, false))
                .thenExecute(() -> h.setBlock(source, Blocks.REDSTONE_BLOCK)).thenExecuteAfter(WAIT, () -> lit(h, lamp, true))
                .thenExecute(() -> h.setBlock(source.east().above(), Blocks.AIR)).thenExecuteAfter(WAIT, () -> lit(h, lamp, false))
                .thenExecute(() -> cable(h, DyeColor.RED, source.east().above())).thenExecuteAfter(WAIT, () -> lit(h, lamp, true)).thenSucceed();
    }

    @GameTest(template = EMPTY, timeoutTicks = 60)
    public static void redstoneCableColoursStayApart(GameTestHelper h) {
        BlockPos source = new BlockPos(1, 1, 1);
        cable(h, DyeColor.RED, source.east(), source.east(2));
        cable(h, DyeColor.BLUE, source.east(3), source.east(4));
        h.setBlock(source, Blocks.REDSTONE_BLOCK);
        h.setBlock(source.east(5), Blocks.REDSTONE_LAMP);
        h.setBlock(source.east(2).above(), Blocks.REDSTONE_LAMP);
        h.runAfterDelay(WAIT, () -> {
            lit(h, source.east(2).above(), true);
            lit(h, source.east(5), false);
            h.succeed();
        });
    }

    /** Dust that a cable feeds at one end and that feeds it at the other must go out with the source. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void redstoneCableLetsDustGoOut(GameTestHelper h) {
        BlockPos start = new BlockPos(2, 2, 2);
        for (BlockPos pos : BlockPos.betweenClosed(1, 1, 1, 5, 1, 5)) {
            h.setBlock(pos, Blocks.STONE);
        }
        cable(h, DyeColor.WHITE, start, start.east(), start.east(2));
        for (BlockPos dust : new BlockPos[] {start.south(), start.south().east(), start.south().east(2)}) {
            h.setBlock(dust, Blocks.REDSTONE_WIRE);
        }
        h.setBlock(start.west(), Blocks.REDSTONE_BLOCK);
        h.startSequence().thenExecuteAfter(WAIT, () -> h.assertBlockProperty(start.south().east(), RedStoneWireBlock.POWER, 15))
                .thenExecute(() -> h.setBlock(start.west(), Blocks.AIR))
                .thenExecuteAfter(40, () -> h.assertBlockProperty(start.south().east(), RedStoneWireBlock.POWER, 0)).thenSucceed();
    }

    /** Through the block that a lever is on, with the strength that arrives. */
    @GameTest(template = EMPTY, timeoutTicks = 60)
    public static void redstoneCableHearsThroughBlock(GameTestHelper h) {
        BlockPos stone = new BlockPos(2, 2, 2);
        h.setBlock(stone, Blocks.STONE);
        cable(h, DyeColor.LIME, stone.east());
        h.setBlock(stone.west(), Blocks.LEVER.defaultBlockState().setValue(LeverBlock.FACE, AttachFace.WALL).setValue(LeverBlock.FACING, Direction.WEST).setValue(LeverBlock.POWERED, true));
        h.runAfterDelay(WAIT, () -> {
            SignalNetwork network = SignalNetworks.at(h.getLevel(), h.absolutePos(stone.east()));
            h.assertTrue(network.strength() == 15, "strength is " + network.strength());
            h.succeed();
        });
    }

    /** The same with a block between them, which the dust powers. */
    @GameTest(template = EMPTY, timeoutTicks = 100)
    public static void redstoneCableLetsDustOnBlockGoOut(GameTestHelper h) {
        BlockPos low = new BlockPos(2, 2, 2), stone = low.east(), dust = stone.above();
        h.setBlock(stone, Blocks.STONE);
        cable(h, DyeColor.WHITE, low, low.above());
        h.setBlock(dust, Blocks.REDSTONE_WIRE);
        h.setBlock(low.west(), Blocks.REDSTONE_BLOCK);
        h.startSequence().thenExecuteAfter(WAIT, () -> h.assertBlockProperty(dust, RedStoneWireBlock.POWER, 15))
                .thenExecute(() -> h.setBlock(low.west(), Blocks.AIR))
                .thenExecuteAfter(40, () -> h.assertBlockProperty(dust, RedStoneWireBlock.POWER, 0)).thenSucceed();
    }

    /** All of a cable that is too long is dead, wherever one looks. */
    @GameTest(template = EMPTY, timeoutTicks = 60)
    public static void redstoneCableCanBeTooLong(GameTestHelper h) {
        BlockPos first = new BlockPos(0, 10, 0), last = new BlockPos(7, 18, 7);
        for (BlockPos pos : BlockPos.betweenClosed(first, last)) {
            cable(h, DyeColor.WHITE, pos.immutable());
        }
        h.setBlock(first.below(), Blocks.REDSTONE_BLOCK);
        h.runAfterDelay(WAIT, () -> {
            for (BlockPos end : new BlockPos[] {first, last}) {
                SignalNetwork network = SignalNetworks.at(h.getLevel(), h.absolutePos(end));
                h.assertTrue(network.isTooLong() && network.strength() == 0, "should be dead, has " + network.strength());
            }
            BlockPos.betweenClosed(first.above(4), last).forEach(pos -> h.setBlock(pos, Blocks.AIR));
        });
        h.runAfterDelay(2 * WAIT, () -> {
            int strength = SignalNetworks.at(h.getLevel(), h.absolutePos(last.below(5))).strength();
            BlockPos.betweenClosed(first.below(), last).forEach(pos -> h.setBlock(pos, Blocks.AIR));
            h.assertTrue(strength == 15, "short enough now, has " + strength);
            h.succeed();
        });
    }
}
