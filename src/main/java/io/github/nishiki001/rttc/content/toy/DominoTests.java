package io.github.nishiki001.rttc.content.toy;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class DominoTests {
    private DominoTests() {}

    private static void put(GameTestHelper h, BlockPos pos, Direction facing) {
        h.setBlock(pos.below(), Blocks.STONE);
        h.setBlock(pos, ModBlocks.DOMINO.get().defaultBlockState().setValue(DominoBlock.FACING, facing));
    }

    private static void fallen(GameTestHelper h, BlockPos pos, int how) {
        h.assertBlockProperty(pos, DominoBlock.FALLEN, how);
    }

    /** Pushed with redstone from one end, against the way they were put: down a step, up a step, around a corner, and the last one lights a lamp. Then all are put up again. */
    @GameTest(template = "empty")
    public static void dominoesFallAroundCorners(GameTestHelper h) {
        BlockPos start = new BlockPos(1, 3, 1), low = start.east().below(), high = low.east().above(), corner = high.east(), end = corner.south(), lamp = end.south();
        put(h, start, Direction.EAST);
        put(h, low, Direction.WEST);
        put(h, high, Direction.WEST);
        put(h, corner, Direction.NORTH);
        put(h, end, Direction.NORTH);
        h.setBlock(lamp, Blocks.REDSTONE_LAMP);
        h.setBlock(start.north(), Blocks.REDSTONE_BLOCK);
        h.startSequence().thenWaitUntil(() -> h.assertBlockProperty(lamp, RedstoneLampBlock.LIT, true)).thenExecute(() -> {
            for (BlockPos pos : new BlockPos[] {start, low, high, corner}) {
                fallen(h, pos, 3);
            }
            fallen(h, end, 5);
            h.setBlock(start.north(), Blocks.AIR);
            Player player = h.makeMockPlayer(GameType.SURVIVAL);
            player.setShiftKeyDown(true);
            h.useBlock(high, player);
            for (BlockPos pos : new BlockPos[] {start, low, high, corner, end}) {
                fallen(h, pos, 0);
            }
        }).thenIdle(20).thenExecute(() -> {
            fallen(h, start, 0);
            h.assertBlockProperty(lamp, RedstoneLampBlock.LIT, false);
        }).thenSucceed();
    }

    /** A push by hand goes the way that the player looks, and where the row meets another one across it, both sides fall. */
    @GameTest(template = "empty")
    public static void dominoesBranch(GameTestHelper h) {
        BlockPos start = new BlockPos(3, 2, 1), middle = start.south(), left = middle.east(), right = middle.west();
        put(h, start, Direction.NORTH);
        put(h, middle, Direction.EAST);
        put(h, left, Direction.EAST);
        put(h, right, Direction.EAST);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.setYRot(0); // south
        h.useBlock(start, player);
        h.startSequence().thenWaitUntil(() -> {
            fallen(h, left, 4);
            fallen(h, right, 4);
            h.assertBlockProperty(right, DominoBlock.FACING, Direction.WEST);
        }).thenExecute(() -> h.setBlock(start.below(), Blocks.AIR)).thenWaitUntil(() -> h.assertBlockPresent(Blocks.AIR, start)).thenSucceed();
    }

    /** Placed by hand, the end of a row turns to where the next ones stand. One that nobody has turned falls that way all the same. */
    @GameTest(template = "empty")
    public static void dominoesTurnAtCorners(GameTestHelper h) {
        BlockPos start = new BlockPos(1, 2, 1), corner = start.east(), end = corner.south();
        put(h, start, Direction.EAST);
        put(h, corner, Direction.EAST);
        put(h, end, Direction.SOUTH);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.setYRot(-90); // east
        h.useBlock(start, player);
        h.startSequence().thenWaitUntil(() -> fallen(h, end, 4)).thenExecute(() -> {
            put(h, corner, Direction.EAST);
            BlockPos at = h.absolutePos(end);
            ModBlocks.DOMINO.get().setPlacedBy(h.getLevel(), at, h.getLevel().getBlockState(at).setValue(DominoBlock.FACING, Direction.SOUTH), player, ItemStack.EMPTY);
            h.assertBlockProperty(corner, DominoBlock.FACING, Direction.SOUTH);
        }).thenSucceed();
    }
}
