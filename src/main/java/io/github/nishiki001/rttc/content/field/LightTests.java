package io.github.nishiki001.rttc.content.field;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.moon.AirRoom;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class LightTests {
    private static final String EMPTY = "empty";
    private static final BlockPos AT = new BlockPos(3, 3, 0), SIGNAL = AT.above(), STONE = AT.south(5);

    private LightTests() {}

    private static BlockState emitter(Block block, Direction facing) {
        return block.defaultBlockState().setValue(LightEmitterBlock.FACING, facing);
    }

    private static int bridge(GameTestHelper h) {
        int length = 0;
        while (length < 7 && h.getBlockState(AT.south(length + 1)).is(ModBlocks.BRIDGE_LIGHT)) {
            length++;
        }
        return length;
    }

    /** As far as it can, on when that is out of the way, over a gap again, and gone all at once. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void lightBridgeComesAndGoes(GameTestHelper h) {
        h.setBlock(AT, emitter(ModBlocks.LIGHT_BRIDGE.get(), Direction.SOUTH));
        h.setBlock(STONE, Blocks.STONE);
        h.startSequence().thenExecuteAfter(5, () -> {
            h.assertTrue(bridge(h) == 0, "nothing without a signal");
            h.setBlock(SIGNAL, Blocks.REDSTONE_BLOCK);
        }).thenExecuteAfter(12, () -> {
            h.assertTrue(bridge(h) == 4 && h.getBlockState(STONE).is(Blocks.STONE), "up to the stone, not " + bridge(h));
            h.setBlock(STONE, Blocks.AIR);
        }).thenExecuteAfter(8, () -> {
            h.assertTrue(bridge(h) == 7, "and on when it is gone, not " + bridge(h));
            var pig = h.spawn(EntityType.PIG, AT.south(3).above(2));
            h.runAfterDelay(20, () -> h.assertTrue(pig.onGround() && pig.getY() >= h.absolutePos(AT).getY() + 1, "it carries a pig"));
            h.setBlock(AT.south(6), Blocks.AIR);
        }).thenExecuteAfter(25, () -> {
            h.assertTrue(bridge(h) == 7, "it closes a gap, not " + bridge(h));
            h.setBlock(SIGNAL, Blocks.AIR);
            h.assertTrue(bridge(h) == 0 && h.getBlockState(AT.south(7)).isAir(), "gone at once");
        }).thenSucceed();
    }

    /** A door without a door: the room holds its air, water stays outside, creatures walk through, and a signal opens it. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void airCurtainClosesARoom(GameTestHelper h) {
        BlockPos.betweenClosed(1, 1, 1, 5, 5, 5).forEach(p -> h.setBlock(p, p.getX() > 1 && p.getX() < 5 && p.getY() > 1 && p.getY() < 5 && p.getZ() > 1 && p.getZ() < 5 ? Blocks.AIR : Blocks.STONE));
        BlockPos top = new BlockPos(3, 4, 5), door = top.below(), inside = new BlockPos(3, 2, 3);
        h.setBlock(door, Blocks.AIR);
        h.setBlock(door.below(), Blocks.AIR);
        h.setBlock(top, emitter(ModBlocks.AIR_CURTAIN.get(), Direction.DOWN).setValue(LightEmitterBlock.LIT, true));
        h.startSequence().thenExecuteAfter(6, () -> {
            h.assertTrue(h.getBlockState(door).is(ModBlocks.CURTAIN_LIGHT) && h.getBlockState(door.below()).is(ModBlocks.CURTAIN_LIGHT), "down to the floor");
            AirRoom.Result room = AirRoom.find(h.getLevel(), h.absolutePos(inside), 200);
            h.assertTrue(room.closed() && room.blocks().size() <= 29, "holds the air");
            h.setBlock(door.below().south(), Blocks.WATER);
            var pig = h.spawnWithNoFreeWill(EntityType.PIG, inside);
            h.runAfterDelay(1, () -> pig.setDeltaMovement(0, 0, 0.9));
            h.runAfterDelay(2, () -> pig.setDeltaMovement(0, 0, 0.9));
            h.runAfterDelay(20, () -> h.assertTrue(pig.getZ() > h.absolutePos(door).getZ(), "a pig goes through, is at " + h.relativeVec(pig.position())));
        }).thenExecuteAfter(25, () -> {
            h.assertTrue(h.getBlockState(door.below()).is(ModBlocks.CURTAIN_LIGHT) && h.getBlockState(inside).isAir(), "water stays outside");
            h.setBlock(top.above(), Blocks.REDSTONE_BLOCK);
        }).thenExecuteAfter(2, () -> {
            h.assertFalse(h.getBlockState(top).getValue(LightEmitterBlock.LIT) || h.getBlockState(door).is(ModBlocks.CURTAIN_LIGHT), "open");
            h.assertFalse(AirRoom.find(h.getLevel(), h.absolutePos(inside), 40).closed(), "and the air is gone");
        }).thenSucceed();
    }
}
