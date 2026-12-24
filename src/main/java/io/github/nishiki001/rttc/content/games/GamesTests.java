package io.github.nishiki001.rttc.content.games;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import io.github.nishiki001.rttc.registry.ModEntities;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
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

    private static final BlockPos HOLE = new BlockPos(4, 1, 6);

    /** A green with a hole, and a ball five blocks away from it. */
    private static GolfBall course(GameTestHelper h, Player player) {
        BlockPos.betweenClosed(0, 1, 0, 7, 1, 7).forEach(pos -> h.setBlock(pos, ModBlocks.GOLF_GREEN.get()));
        h.setBlock(HOLE, ModBlocks.GOLF_HOLE.get());
        GolfBall ball = new GolfBall(h.getLevel(), player, h.absoluteVec(new Vec3(4.5, 2, 1.5)), ModItems.GOLF_BALL.toStack());
        player.setPos(ball.position().add(-0.8, 0, 0));
        h.getLevel().addFreshEntity(ball);
        return ball;
    }

    /** With the right speed it falls in, comes back, and counts. */
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void puttFallsIntoTheHole(GameTestHelper h) {
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        GolfBall ball = course(h, player);
        GolfHoleBlockEntity hole = h.getBlockEntity(HOLE);
        h.runAfterDelay(3, () -> {
            h.assertTrue(ball.isStill(), "should lie still");
            h.assertTrue(GolfBall.of(player, GolfClubItem.REACH) == ball && GolfBall.of(h.makeMockPlayer(GameType.SURVIVAL), 64) == null, "only its owner's");
            ball.hit(new Vec3(0, 0, 0.16));
        });
        h.succeedWhen(() -> {
            h.assertTrue(ball.isRemoved(), "should be in, is at " + h.relativeVec(ball.position()) + " with " + ball.getDeltaMovement());
            h.assertTrue(hole.best().entries().getFirst().score() == 1, "a hole in one");
            ItemStack back = player.getInventory().items.stream().filter(s -> s.is(ModItems.GOLF_BALL)).findFirst().orElseThrow(() -> new GameTestAssertException("should be back"));
            h.assertTrue(new GolfRound(1, 1).equals(back.get(ModDataComponents.GOLF_ROUND)), "should remember it, not " + back.get(ModDataComponents.GOLF_ROUND));
        });
    }

    /** Too hard, and it jumps over the hole and comes back from the wall. From too close nothing counts. Fewer strokes are better. */
    @GameTest(template = "empty", timeoutTicks = 300)
    public static void hardPuttJumpsOverTheHole(GameTestHelper h) {
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        GolfBall ball = course(h, player);
        GolfHoleBlockEntity hole = h.getBlockEntity(HOLE);
        h.setBlock(new BlockPos(4, 2, 7), Blocks.STONE);
        double[] farthest = {0};
        boolean[] bounced = {false};
        h.runAfterDelay(3, () -> ball.hit(new Vec3(0, 0, 0.6)));
        h.onEachTick(() -> {
            farthest[0] = Math.max(farthest[0], h.relativeVec(ball.position()).z);
            bounced[0] |= ball.getDeltaMovement().z < -0.1;
        });
        h.runAfterDelay(25, () -> {
            h.assertTrue(farthest[0] > 6.85 && bounced[0], "should bounce off the wall, got to " + farthest[0]);
            ball.discard();
            GolfBall near = new GolfBall(h.getLevel(), player, h.absoluteVec(new Vec3(4.5, 2, 5)), ModItems.GOLF_BALL.toStack());
            h.getLevel().addFreshEntity(near);
            near.hit(new Vec3(0, 0, 0.09));
            h.runAfterDelay(60, () -> {
                h.assertTrue(near.isRemoved() && hole.best().entries().isEmpty(), "too close doesn't count, is at " + h.relativeVec(near.position()));
                hole.sink(player, 3, new GolfRound(1, 3));
                hole.sink(player, 2, new GolfRound(1, 2));
                hole.sink(player, 5, new GolfRound(1, 5));
                h.assertTrue(hole.best().entries().getFirst().score() == 2, "fewest strokes");
                h.succeed();
            });
        });
    }

    /** In water it is lost: it lies where it was, for one more stroke. All of that is saved with it. */
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void golfBallComesOutOfTheWater(GameTestHelper h) {
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        GolfBall ball = course(h, player);
        BlockPos pond = new BlockPos(4, 1, 3);
        h.setBlock(pond, Blocks.WATER);
        Vec3 start = ball.position();
        h.runAfterDelay(3, () -> ball.hit(new Vec3(0, 0, 0.06)));
        h.runAfterDelay(70, () -> {
            h.assertTrue(ball.isStill() && ball.position().closerThan(start, 0.05) && ball.strokes() == 2, "should lie where it was after " + ball.strokes() + " strokes, is at " + h.relativeVec(ball.position()));
            GolfBall loaded = ModEntities.GOLF_BALL.get().create(h.getLevel());
            loaded.load(ball.saveWithoutId(new CompoundTag()));
            h.assertTrue(loaded.strokes() == 2 && loaded.item().is(ModItems.GOLF_BALL), "should be saved");
            ball.interact(player, InteractionHand.MAIN_HAND);
            h.assertTrue(ball.isRemoved() && player.getInventory().contains(ModItems.GOLF_BALL.toStack()), "an empty hand picks it up");
            h.succeed();
        });
    }

    /** The whole of it with items: lay it down, hold the club, and let go. Sneaking lifts it over a wall. */
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void clubHitsTheBall(GameTestHelper h) {
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        course(h, player).discard();
        h.setBlock(new BlockPos(4, 2, 4), Blocks.STONE);
        player.setItemInHand(InteractionHand.MAIN_HAND, ModItems.GOLF_BALL.toStack());
        Vec3 at = h.absoluteVec(new Vec3(4.5, 2, 1.5));
        player.getMainHandItem().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(at, Direction.UP, h.absolutePos(new BlockPos(4, 1, 1)), false)));
        GolfBall ball = GolfBall.of(player, GolfClubItem.REACH);
        h.assertTrue(ball != null && player.getMainHandItem().isEmpty(), "should lie there");
        ItemStack club = ModItems.GOLF_CLUB.toStack();
        player.setItemInHand(InteractionHand.MAIN_HAND, club);
        player.setYRot(0);
        player.setShiftKeyDown(true);
        h.runAfterDelay(3, () -> {
            club.use(h.getLevel(), player, InteractionHand.MAIN_HAND);
            h.assertTrue(player.isUsingItem(), "should aim");
            club.releaseUsing(h.getLevel(), player, club.getUseDuration(player) - GolfClubItem.FULL);
            h.assertTrue(ball.strokes() == 1 && ball.getDeltaMovement().y > 0.2 && Math.abs(ball.getDeltaMovement().x) < 0.01, "should fly ahead, not " + ball.getDeltaMovement());
        });
        h.runAfterDelay(40, () -> {
            h.assertTrue(h.relativeVec(ball.position()).z > 5, "should be behind the wall, is at " + h.relativeVec(ball.position()));
            ball.discard();
            h.succeed();
        });
    }

    /** Two players take turns for a whole game, and both get onto the list. */
    @GameTest(template = "empty")
    public static void twoPlayBowling(GameTestHelper h) {
        BlockPos pins = new BlockPos(3, 2, 6);
        h.setBlock(pins.below(), Blocks.STONE);
        h.setBlock(pins, ModBlocks.BOWLING_PINS.get());
        BowlingPinsBlockEntity deck = h.getBlockEntity(pins);
        Vec3 front = h.absoluteVec(new Vec3(3.5, 2, 6.1)), way = new Vec3(0, 0, 0.5);
        ServerPlayer[] players = {h.makeMockServerPlayerInLevel(), h.makeMockServerPlayerInLevel()};
        for (ServerPlayer player : players) {
            player.setPos(front);
        }
        int balls = 0;
        for (int frame = 0; frame < 10; frame++) {
            for (ServerPlayer player : players) {
                do {
                    deck.bowl(player, front, way, 9);
                    balls++;
                    if (turn(h, deck) != null) {
                        ServerPlayer other = player == players[0] ? players[1] : players[0];
                        int before = thrown(h, deck, other);
                        deck.bowl(other, front, way, 9);
                        h.assertTrue(thrown(h, deck, other) == before && player.getUUID().equals(turn(h, deck)), "it isn't their turn");
                    }
                } while (turn(h, deck) != null);
            }
        }
        CompoundTag games = deck.saveWithoutMetadata(h.getLevel().registryAccess()).getCompound("games");
        for (ServerPlayer player : players) {
            h.getLevel().getServer().getPlayerList().remove(player);
        }
        h.assertTrue(games.isEmpty() && deck.best().entries().size() == 2, "both should be done after ten frames and " + balls + " balls, but " + games);
        h.assertTrue(balls >= 22 && balls <= 42 && deck.best().entries().stream().allMatch(e -> e.score() > 30 && e.score() <= 300), balls + " balls, " + deck.best().entries());
        h.succeed();
    }

    private static int thrown(GameTestHelper h, BowlingPinsBlockEntity deck, Player player) {
        return deck.saveWithoutMetadata(h.getLevel().registryAccess()).getCompound("games").getIntArray(player.getUUID().toString()).length;
    }

    /** Whoever has to throw again. */
    private static UUID turn(GameTestHelper h, BowlingPinsBlockEntity deck) {
        CompoundTag tag = deck.saveWithoutMetadata(h.getLevel().registryAccess());
        return tag.hasUUID("turn") ? tag.getUUID("turn") : null;
    }

    private static void shoot(GameTestHelper h, Player player, BlockPos duck) {
        Snowball ball = new Snowball(h.getLevel(), player);
        BlockPos pos = h.absolutePos(duck);
        h.getLevel().getBlockState(pos).onProjectileHit(h.getLevel(), h.getBlockState(duck), new BlockHitResult(Vec3.atCenterOf(pos), Direction.NORTH, pos, false), ball);
    }

    /** Ducks stand up by themselves and count for the one who plays, from far enough, until the time is over. */
    @GameTest(template = "empty", timeoutTicks = 800, batch = "gallery")
    public static void galleryCountsDucks(GameTestHelper h) {
        BlockPos at = new BlockPos(1, 2, 1);
        h.setBlock(at, ModBlocks.GALLERY.get());
        GalleryBlockEntity gallery = h.getBlockEntity(at);
        ServerPlayer player = h.makeMockServerPlayerInLevel(), other = h.makeMockServerPlayerInLevel();
        player.setPos(h.absoluteVec(new Vec3(3.5, 2, 0.5)));
        gallery.begin(player);
        List<BlockPos> ducks = List.of(new BlockPos(1, 2, 6), new BlockPos(3, 2, 6), new BlockPos(5, 2, 6), new BlockPos(6, 2, 6));
        ducks.forEach(duck -> h.setBlock(duck, ModBlocks.POP_UP_TARGET.get().defaultBlockState().setValue(PopUpTargetBlock.UP, true)));
        gallery.begin(player);
        h.assertTrue(ducks.stream().noneMatch(duck -> h.getBlockState(duck).getValue(PopUpTargetBlock.UP)), "all lie down at first, and it didn't start without any");
        int[] hits = {0, 0};
        h.onEachTick(() -> {
            List<BlockPos> up = ducks.stream().filter(duck -> h.getBlockState(duck).getValue(PopUpTargetBlock.UP)).toList();
            h.assertTrue(up.size() <= GalleryBlockEntity.MOST_UP, "too many");
            if (up.isEmpty() || h.getTick() > GalleryBlockEntity.ROUND - 10) {
                return;
            }
            int before = gallery.points();
            if (hits[0]++ == 0) {
                shoot(h, other, up.getFirst());
                h.assertTrue(gallery.points() == 0 && !h.getBlockState(up.getFirst()).getValue(PopUpTargetBlock.UP), "falls, but only one of them plays");
            } else if (hits[0] == 2) {
                Vec3 place = player.position();
                player.setPos(Vec3.atBottomCenterOf(h.absolutePos(up.getFirst().north())));
                shoot(h, player, up.getFirst());
                player.setPos(place);
                h.assertTrue(gallery.points() == 0, "too close");
            } else {
                shoot(h, player, up.getFirst());
                hits[1]++;
                h.assertTrue(gallery.points() == before + GalleryBlockEntity.QUICK_POINTS, "a quick one");
            }
        });
        h.runAfterDelay(GalleryBlockEntity.ROUND + 20, () -> {
            h.getLevel().getServer().getPlayerList().remove(player);
            h.getLevel().getServer().getPlayerList().remove(other);
            h.assertTrue(hits[1] > 20 && gallery.best().entries().size() == 1 && gallery.best().entries().getFirst().score() == hits[1] * GalleryBlockEntity.QUICK_POINTS, hits[1] + " hits, " + gallery.best().entries());
            h.assertTrue(ducks.stream().noneMatch(duck -> h.getBlockState(duck).getValue(PopUpTargetBlock.UP)), "all lie down again");
            shoot(h, player, ducks.getFirst());
            h.assertFalse(h.getBlockState(ducks.getFirst()).getValue(PopUpTargetBlock.UP), "nothing to hit");
            h.succeed();
        });
    }

    /** As fast as its trim it goes down evenly, one block for eight forward. Much faster, it goes over its back. On the Moon it falls like a stone. */
    @GameTest(template = "empty")
    public static void gliderFliesByItself(GameTestHelper h) {
        double far = 0, down = 0;
        Gliding soft = new Gliding(Gliding.TRIM, -0.12), hard = new Gliding(Gliding.TRIM * 2.2, 0), moon = new Gliding(Gliding.TRIM, 0);
        double steepest = 0;
        for (int tick = 0; tick < 200; tick++) {
            soft.step(1, true);
            hard.step(1, true);
            moon.step(1 / 6.0, false);
            far += soft.forward();
            down -= soft.up();
            steepest = Math.max(steepest, hard.climb);
        }
        h.assertTrue(far > 50 && Math.abs(far / down - 8) < 1.5, "should glide 8 to 1, went " + far + " and down " + down);
        h.assertTrue(steepest > Math.PI, "should turn a loop, got to " + steepest);
        h.assertTrue(moon.up() < -1 && moon.climb < -1, "nothing carries it without air");
        h.succeed();
    }

    /** Against a wall, down to the ground, and back into the pocket with its colour and its record. */
    @GameTest(template = "empty", timeoutTicks = 160)
    public static void gliderComesDown(GameTestHelper h) {
        ItemStack stack = ModItems.BALSA_GLIDER.toStack();
        stack.set(DataComponents.DYED_COLOR, new DyedItemColor(0x3060C0, true));
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(h.absoluteVec(new Vec3(4, 2, 1.5)));
        Vec3 way = h.absoluteVec(new Vec3(4, 2, 6)).subtract(player.position());
        player.setYRot((float) Math.toDegrees(Math.atan2(-way.x, way.z)));
        BalsaGlider glider = new BalsaGlider(h.getLevel(), player, stack, Gliding.TRIM, 0);
        h.getLevel().addFreshEntity(glider);
        glider.playerTouch(player);
        h.assertTrue(!glider.isRemoved(), "nobody catches it in the air");
        h.succeedWhen(() -> {
            h.assertTrue(glider.isLanded(), "should come down");
            glider.playerTouch(player);
            ItemStack back = player.getInventory().getItem(0);
            int best = back.getOrDefault(ModDataComponents.BEST_FLIGHT, 0);
            h.assertTrue(glider.isRemoved() && back.is(ModItems.BALSA_GLIDER) && back.has(DataComponents.DYED_COLOR), "should be in the pocket again");
            h.assertTrue(best >= 3 && best <= 7, "should know how far it came, " + best);
        });
    }

    /** As high as it says, higher each time with the key held and lower without; and its rider doesn't get hurt. */
    @GameTest(template = "empty")
    public static void pogoStickBounces(GameTestHelper h) {
        for (double height : new double[] {1, 3, PogoStickItem.HIGHEST}) {
            double y = 0;
            for (double speed = PogoStickItem.speed(height); speed > 0; speed = (speed - 0.08) * 0.98) {
                y += speed;
            }
            h.assertTrue(Math.abs(y - height) < 0.3, "should go " + height + " high, went " + y);
        }
        double height = 1.25;
        for (int i = 0; i < 6; i++) {
            height = PogoStickItem.height(height, true);
        }
        h.assertTrue(height == PogoStickItem.HIGHEST, "six bounces to the top, got " + height);
        int bounces = 0;
        for (; height > 0; bounces++) {
            height = PogoStickItem.height(height, false);
        }
        h.assertTrue(bounces > 3 && bounces < 8 && PogoStickItem.height(0.5, true) == 0, "comes to rest after " + bounces);

        ServerPlayer player = h.makeMockServerPlayerInLevel();
        LivingFallEvent without = new LivingFallEvent(player, 10, 1), with = new LivingFallEvent(player, 10, 1), deep = new LivingFallEvent(player, 30, 1);
        PogoStickItem.onFall(without);
        player.setItemInHand(InteractionHand.OFF_HAND, ModItems.POGO_STICK.toStack());
        PogoStickItem.onFall(with);
        PogoStickItem.onFall(deep);
        h.getLevel().getServer().getPlayerList().remove(player);
        h.assertTrue(without.getDistance() == 10 && with.getDistance() == 0 && deep.getDistance() == 18, "it catches 12 blocks of a fall");
        h.succeed();
    }
}
