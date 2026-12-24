package io.github.nishiki001.rttc.content.swing;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class SwingTests {
    private static final BlockPos AT = new BlockPos(3, 2, 3);
    private static final int BEAM = 3;

    private SwingTests() {}

    private static SwingSeat hang(GameTestHelper h, Pig rider) {
        h.setBlock(AT.above(BEAM), Blocks.OAK_PLANKS);
        h.setBlock(AT, ModBlocks.SWING.get().defaultBlockState().setValue(SwingBlock.FACING, Direction.EAST));
        double ropes = SwingBlock.ropes(h.getLevel(), h.absolutePos(AT));
        h.assertTrue(ropes == BEAM - SwingBlock.SEAT, "ropes should be 2.5 long, not " + ropes);
        SwingSeat seat = SwingSeat.hang(h.getLevel(), h.absolutePos(AT), ropes, Direction.EAST);
        seat.take(rider);
        return seat;
    }

    private static Pig rider(GameTestHelper h) {
        Pig pig = h.spawnWithNoFreeWill(EntityType.PIG, AT);
        pig.setNoAi(true); // or it would change this
        pig.zza = 1; // wears off slowly
        return pig;
    }

    /** Whoever pushes swings higher and higher, flies off with a jump, and then it comes to rest. */
    @GameTest(template = "empty", timeoutTicks = 1200)
    public static void swingGoesHigherAndThrowsOff(GameTestHelper h) {
        Pig pig = rider(h);
        SwingSeat seat = hang(h, pig);
        h.startSequence().thenWaitUntil(() -> h.assertTrue(seat.swing() > 0.8F, "should swing higher"))
                .thenWaitUntil(() -> h.assertTrue(seat.getY() > h.absolutePos(AT).getY() + SwingBlock.SEAT + 0.4, "should go up"))
                .thenExecute(() -> pig.setJumping(true)).thenIdle(1).thenExecute(() -> {
                    h.assertFalse(pig.isPassenger(), "should be off");
                    h.assertTrue(pig.getDeltaMovement().length() > 0.1, "should fly, not " + pig.getDeltaMovement());
                }).thenWaitUntil(() -> h.assertTrue(seat.isRemoved(), "should come to rest")).thenSucceed();
    }

    /** A wall stops it, and without its beam it lets go. */
    @GameTest(template = "empty", timeoutTicks = 600)
    public static void swingStopsAtWalls(GameTestHelper h) {
        for (int y = 0; y < 3; y++) {
            h.setBlock(AT.east(2).above(y), Blocks.STONE);
        }
        Pig pig = rider(h);
        SwingSeat seat = hang(h, pig);
        double wall = h.absolutePos(AT).getX() + 2;
        h.startSequence().thenExecuteFor(300, () -> h.assertTrue(seat.getX() < wall, "went into the wall")).thenExecute(() -> {
            h.assertTrue(pig.getVehicle() == seat && seat.swing() > 0.2F, "should still swing");
            h.setBlock(AT.above(BEAM), Blocks.AIR);
            h.assertTrue(SwingBlock.ropes(h.getLevel(), h.absolutePos(AT)) != BEAM - SwingBlock.SEAT, "nothing to hang from");
        }).thenWaitUntil(() -> h.assertTrue(seat.isRemoved() && !pig.isPassenger(), "should let go")).thenSucceed();
    }
}
