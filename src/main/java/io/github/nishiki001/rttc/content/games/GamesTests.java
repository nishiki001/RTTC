package io.github.nishiki001.rttc.content.games;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModEntities;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class GamesTests {
    private static final BlockPos AT = new BlockPos(3, 2, 6);
    private static final int ALL = 1023;

    private GamesTests() {}

    /** Hits the board this many pixels from the middle. */
    private static void hit(GameTestHelper h, DartBoardBlockEntity board, Player player, double pixels, double from) {
        Vec3 place = h.absoluteVec(Vec3.atCenterOf(AT)).add(pixels / 16, 0, 0.375);
        board.hit(player, place.add(0, 0, -from), new BlockHitResult(place, Direction.NORTH, board.getBlockPos(), false));
    }

    @GameTest(template = "empty")
    public static void dartsMakeARound(GameTestHelper h) {
        h.setBlock(AT.south(), Blocks.STONE);
        h.setBlock(AT, ModBlocks.DART_BOARD.get());
        DartBoardBlockEntity board = h.getBlockEntity(AT);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        hit(h, board, player, 0, 1);
        hit(h, board, player, 0.5, 4);
        hit(h, board, player, -2, 4);
        h.assertTrue(board.best().entries().isEmpty(), "too close doesn't count, so the round isn't over");
        hit(h, board, player, 7.5, 4);
        h.assertTrue(board.best().entries().getFirst().score() == 75, "50 and 25 and the frame, is " + board.best().entries());
        h.assertTrue(board.reading().list().size() == 1, "for a display board");
        h.succeed();
    }

    /** One that is really thrown sticks in the board, and comes back with a click. */
    @GameTest(template = "empty")
    public static void dartSticksInTheBoard(GameTestHelper h) {
        h.setBlock(AT.south(), Blocks.STONE);
        h.setBlock(AT, ModBlocks.DART_BOARD.get());
        DartBoardBlockEntity board = h.getBlockEntity(AT);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(h.absoluteVec(new Vec3(3.5, 1, 2)));
        Dart dart = new Dart(h.getLevel(), player, ModItems.DART.toStack());
        dart.pickup = AbstractArrow.Pickup.ALLOWED;
        dart.shoot(0, 0.02, 1, 1.4F, 0);
        h.getLevel().addFreshEntity(dart);
        h.runAfterDelay(20, () -> {
            h.assertTrue(dart.isAlive() && dart.blockPosition().closerThan(h.absolutePos(AT), 1.5), "should stick in it, is at " + h.relativeVec(dart.position()));
            h.assertTrue(board.giveDarts(player) && dart.isRemoved() && player.getInventory().contains(ModItems.DART.toStack()), "should come back");
            h.assertFalse(board.giveDarts(player), "only once");
            player.setItemInHand(InteractionHand.MAIN_HAND, ModItems.DART.toStack());
            BlockHitResult click = new BlockHitResult(h.absoluteVec(Vec3.atCenterOf(AT)), Direction.NORTH, board.getBlockPos(), false);
            h.assertFalse(board.getBlockState().useItemOn(player.getMainHandItem(), h.getLevel(), player, InteractionHand.MAIN_HAND, click).consumesAction(), "at the line a click throws");
            h.succeed();
        });
    }

    @GameTest(template = "empty")
    public static void bowlingCountsLikeEverywhere(GameTestHelper h) {
        BowlingGame perfect = new BowlingGame(), spares = new BowlingGame(), gutter = new BowlingGame();
        for (int i = 0; i < 12; i++) {
            h.assertFalse(perfect.isOver(), "not after " + i);
            perfect.roll(10);
        }
        for (int i = 0; i < 21; i++) {
            h.assertTrue(!spares.isOver() && spares.isFrameOpen() == (i % 2 == 1 || i == 20), "ball " + i);
            spares.roll(5);
        }
        for (int i = 0; i < 20; i++) {
            gutter.roll(0);
        }
        h.assertTrue(perfect.isOver() && perfect.score() == 300, "300, is " + perfect.score());
        h.assertTrue(spares.isOver() && spares.score() == 150, "150, is " + spares.score());
        h.assertTrue(gutter.isOver() && gutter.score() == 0, "nothing");
        BowlingGame some = new BowlingGame(10, 3, 4, 6, 4, 2);
        h.assertTrue(some.score() == 17 + 7 + 12 + 2 && some.frame() == 3 && some.isFrameOpen(), "38 in the fourth frame, is " + some.score() + " in " + some.frame());
        h.succeed();
    }

    /** Straight in the middle is best, too far out takes few, and next to them none. */
    @GameTest(template = "empty")
    public static void bowlingPinsFallTogether(GameTestHelper h) {
        RandomSource random = RandomSource.create(5);
        int strikes = 0, outside = 0;
        for (int i = 0; i < 1000; i++) {
            strikes += BowlingPinsBlockEntity.fallen(ALL, 0.02, 0, random) == ALL ? 1 : 0;
            outside += Integer.bitCount(BowlingPinsBlockEntity.fallen(ALL, 0.4, 0, random));
        }
        h.assertTrue(strikes > 200 && strikes < 800, "a strike is neither certain nor rare: " + strikes);
        h.assertTrue(outside > 0 && outside < 4000, "few at the edge: " + outside);
        h.assertTrue(BowlingPinsBlockEntity.fallen(ALL, 0.9, 0, random) == 0 && BowlingPinsBlockEntity.fallen(0, 0, 0, random) == 0, "none");
        h.succeed();
    }

    /** A ball rolls down the lane, counts, and goes back. The pins come back after the frame. */
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void bowlingBallComesBack(GameTestHelper h) {
        BlockPos.betweenClosed(0, 1, 0, 7, 1, 7).forEach(pos -> h.setBlock(pos, Blocks.STONE));
        BlockPos pins = new BlockPos(3, 2, 7);
        h.setBlock(pins, ModBlocks.BOWLING_PINS.get());
        BowlingPinsBlockEntity deck = h.getBlockEntity(pins);
        Player player = h.makeMockPlayer(GameType.SURVIVAL), other = h.makeMockPlayer(GameType.SURVIVAL);
        BowlingBall ball = new BowlingBall(h.getLevel(), player, h.absoluteVec(new Vec3(3.5, 2, 0.5)), new Vec3(0, 0, 0.7));
        player.setPos(ball.position());
        h.getLevel().addFreshEntity(ball);
        Vec3 front = h.absoluteVec(new Vec3(3.5, 2, 7.1)), way = new Vec3(0, 0, 0.5);
        h.runAfterDelay(35, () -> {
            h.assertTrue(ball.isRemoved(), "should be back, is at " + h.relativeVec(ball.position()));
            h.assertTrue(deck.standing() != ALL && (deck.standing() & 1) == 0, "the first pin should be down");
            h.assertEntityNotPresent(ModEntities.BOWLING_BALL.get());
            deck.sweep();
            boolean strike = deck.standing() == ALL;
            int before = deck.standing();
            CompoundTag saved = deck.saveWithoutMetadata(h.getLevel().registryAccess());
            h.assertTrue(strike || saved.hasUUID("turn"), "still a ball to throw");
            deck.bowl(player, front, way, 3);
            h.assertTrue(deck.standing() == before, "not from so close");
            deck.bowl(player, front, way.reverse(), 9);
            h.assertTrue(deck.standing() == before, "not from behind");
            deck.bowl(player, front, way, 9);
            CompoundTag games = deck.saveWithoutMetadata(h.getLevel().registryAccess()).getCompound("games");
            h.assertTrue(games.getIntArray(player.getUUID().toString()).length == 2, "two balls of theirs");
            deck.bowl(other, front.add(3, 0, 0), way, 9);
            h.assertTrue(deck.saveWithoutMetadata(h.getLevel().registryAccess()).getUUID("turn").equals(other.getUUID()), "the next player, also when the first one has gone in the middle of a frame");
            deck.loadWithComponents(saved, h.getLevel().registryAccess());
            h.assertTrue(deck.standing() == before, "remembers the pins");
            h.succeed();
        });
    }
}
