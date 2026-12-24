package io.github.nishiki001.rttc.content.race;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.gauge.Reading;
import io.github.nishiki001.rttc.content.race.RacePostBlock.Lamp;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.function.DoubleConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class RaceTests {
    private static final String EMPTY = "empty";
    private static final BlockPos LEFT = new BlockPos(1, 2, 3), RIGHT = new BlockPos(6, 2, 3);

    private static RacePostBlockEntity post(GameTestHelper h, BlockPos pos, Direction facing) {
        h.setBlock(pos, ModBlocks.RACE_POST.get().defaultBlockState().setValue(RacePostBlock.FACING, facing));
        return h.getBlockEntity(pos);
    }

    private static Lamp lamp(GameTestHelper h, BlockPos pos) {
        return h.getBlockState(pos).getValue(RacePostBlock.LAMP);
    }

    /** Two make a gate, a third one is left over, and one that is turned the other way doesn't fit. */
    @GameTest(template = EMPTY)
    public static void twoPostsAreAGate(GameTestHelper h) {
        RacePostBlockEntity left = post(h, LEFT, Direction.NORTH);
        post(h, LEFT.east(2), Direction.EAST);
        h.assertTrue(left.partner() == null && left.keeper() == null, "alone");
        left.begin();
        h.assertTrue(lamp(h, LEFT) == Lamp.OFF, "no race with one post");
        RacePostBlockEntity right = post(h, RIGHT, Direction.SOUTH);
        h.assertTrue(left.partner() == right && right.partner() == left && left.keeper() == right.keeper(), "a gate");
        h.assertTrue(post(h, RIGHT.west(), Direction.NORTH).partner() == null, "the third is left over");
        right.moreRounds();
        h.assertTrue(left.describe().getString().contains("2") && right.describe().getString().contains("2"), "both know the rounds");
        RacePostBlockEntity loaded = new RacePostBlockEntity(left.getBlockPos(), left.getBlockState());
        loaded.setLevel(h.getLevel());
        loaded.loadWithComponents(left.saveWithoutMetadata(h.getLevel().registryAccess()), h.getLevel().registryAccess());
        h.assertTrue(loaded.partner() == right, "is saved");
        h.setBlock(RIGHT, Blocks.AIR);
        h.assertTrue(left.partner() != null && left.partner().getBlockPos().equals(h.absolutePos(RIGHT.west())), "takes the third one now");
        h.succeed();
    }

    /** Two rounds for somebody at the start, by redstone; whoever is far away takes no part. */
    @GameTest(template = EMPTY, timeoutTicks = 300, batch = "laps")
    public static void raceRuns(GameTestHelper h) {
        RacePostBlockEntity keeper = post(h, LEFT, Direction.NORTH);
        post(h, RIGHT, Direction.NORTH);
        keeper = keeper.keeper();
        RacePostBlockEntity gate = keeper;
        gate.moreRounds();
        ServerPlayer player = h.makeMockServerPlayerInLevel(), far = h.makeMockServerPlayerInLevel();
        player.setNoGravity(true);
        far.setNoGravity(true);
        DoubleConsumer to = z -> player.setPos(h.absoluteVec(new Vec3(3.5, 2, z)));
        to.accept(5);
        far.setPos(h.absoluteVec(new Vec3(3.5, 2, 3.5 + RacePostBlockEntity.WAITING + 4)));
        h.setBlock(LEFT.below(), Blocks.REDSTONE_BLOCK);
        h.startSequence()
                .thenExecute(() -> h.assertTrue(lamp(h, LEFT) == Lamp.RED && lamp(h, RIGHT) == Lamp.RED, "red"))
                .thenWaitUntil(() -> h.assertTrue(lamp(h, LEFT) == Lamp.GREEN && lamp(h, RIGHT) == Lamp.GREEN, "green"))
                .thenExecute(() -> h.assertTrue(h.getTick() >= 55, "after three seconds, not " + h.getTick()))
                .thenExecute(() -> to.accept(1)).thenIdle(3)
                .thenExecute(() -> h.assertTrue(gate.best().isEmpty(), "passing the start is no round"))
                .thenExecute(() -> to.accept(25)).thenIdle(12)
                .thenExecute(() -> to.accept(6)).thenIdle(2).thenExecute(() -> to.accept(1)).thenIdle(2)
                .thenExecute(() -> h.assertTrue(gate.best().size() == 1 && lamp(h, LEFT) == Lamp.GREEN, "one of two rounds"))
                .thenExecute(() -> to.accept(25)).thenIdle(12)
                .thenExecute(() -> to.accept(6)).thenIdle(2).thenExecute(() -> to.accept(1)).thenIdle(12)
                .thenExecute(() -> {
                    h.assertTrue(lamp(h, LEFT) == Lamp.OFF && lamp(h, RIGHT) == Lamp.OFF, "the race is over");
                    h.assertTrue(gate.best().size() == 1 && gate.best().getFirst().player().equals(player.getUUID()), "only one took part");
                    h.getLevel().getServer().getPlayerList().remove(player);
                    h.getLevel().getServer().getPlayerList().remove(far);
                    Reading reading = ((RacePostBlockEntity) h.getBlockEntity(RIGHT)).reading();
                    h.assertTrue(reading.list().size() == 1, "a board on any post shows it");
                    BlockPos first = gate.getBlockPos().equals(h.absolutePos(LEFT)) ? LEFT : RIGHT, other = first == LEFT ? RIGHT : LEFT;
                    h.setBlock(first, Blocks.AIR);
                    h.assertTrue(((RacePostBlockEntity) h.getBlockEntity(other)).best().size() == 1, "the other post keeps the times");
                    h.succeed();
                });
    }

    /** Nobody there, and a post that breaks in the middle: the lights go out. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void raceEndsWithoutAnybody(GameTestHelper h) {
        RacePostBlockEntity left = post(h, LEFT, Direction.NORTH);
        post(h, RIGHT, Direction.NORTH);
        left.begin();
        h.runAfterDelay(100, () -> {
            h.assertTrue(lamp(h, LEFT) == Lamp.OFF && lamp(h, RIGHT) == Lamp.OFF, "nobody came");
            left.begin();
            h.setBlock(RIGHT, Blocks.AIR);
            BlockState state = h.getBlockState(LEFT);
            h.assertTrue(state.getValue(RacePostBlock.LAMP) == Lamp.OFF, "no gate, no light");
            h.succeed();
        });
    }
}
