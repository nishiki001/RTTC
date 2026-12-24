package io.github.nishiki001.rttc.content.arcade;

import com.mojang.authlib.GameProfile;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.gauge.Reading;
import io.github.nishiki001.rttc.content.party.BestList;
import io.github.nishiki001.rttc.machine.TwoHigh;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.List;
import java.util.UUID;
import java.util.function.IntUnaryOperator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class ArcadeTests {
    private static final String EMPTY = "empty";

    private ArcadeTests() {}

    private static ServerPlayer player(GameTestHelper h, String name) {
        ServerPlayer player = FakePlayerFactory.get(h.getLevel(), new GameProfile(UUID.nameUUIDFromBytes(name.getBytes()), name));
        player.getInventory().clearContent();
        return player;
    }

    private static int play(ArcadeGame game, int most, IntUnaryOperator keys) {
        for (int i = 0; i < most && !game.isOver(); i++) {
            game.tick(keys.applyAsInt(i));
        }
        game.draw((x, y, width, height, colour) -> {});
        return game.score();
    }

    /** The server must come to the same score as the player's computer. */
    @GameTest(template = EMPTY)
    public static void gamesGoTheSameWayAgain(GameTestHelper h) {
        for (ArcadeGame.Title title : ArcadeGame.Title.values()) {
            for (long seed = 0; seed < 20; seed++) {
                long mix = seed * 31 + 7;
                IntUnaryOperator keys = i -> (int) (i / 9 * mix * 2654435761L >>> 13 & 31);
                ArcadeGame one = title.start(seed), other = title.start(seed);
                h.assertTrue(play(one, 2000, keys) == play(other, 2000, keys) && one.isOver() == other.isOver(), title + " differs with seed " + seed);
            }
        }
        h.succeed();
    }

    /** Left alone each ends, or waits; played well each gives points. */
    @GameTest(template = EMPTY)
    public static void gamesCanBePlayed(GameTestHelper h) {
        ArcadeGame worm = ArcadeGame.Title.WORM.start(1);
        play(worm, 400, i -> 0);
        h.assertTrue(worm.isOver() && worm.score() <= 10, "the worm runs into the edge");
        ArcadeGame circle = ArcadeGame.Title.WORM.start(1);
        play(circle, 400, i -> new int[] {ArcadeGame.DOWN, ArcadeGame.LEFT, ArcadeGame.UP, ArcadeGame.RIGHT}[i / 8 % 4]);
        h.assertFalse(circle.isOver(), "a short worm can go round in circles");
        ArcadeGame bricks = ArcadeGame.Title.BRICKS.start(1);
        play(bricks, 4000, i -> i % 2 == 0 ? ArcadeGame.FIRE : 0);
        h.assertTrue(bricks.score() >= 30, "each ball breaks something, got " + bricks.score());
        ArcadeGame buggy = ArcadeGame.Title.MOON_BUGGY.start(1);
        play(buggy, 4000, i -> 0);
        h.assertTrue(buggy.isOver() && buggy.score() > 5 && buggy.score() < 80, "the buggy crashes at the first thing, got " + buggy.score());
        h.succeed();
    }

    /** The ball always comes down again, wherever it gets, and somebody who uses the flippers gets more out of it. */
    @GameTest(template = EMPTY)
    public static void pinballCanBePlayed(GameTestHelper h) {
        int lazy = 0, good = 0;
        for (long seed = 0; seed < 30; seed++) {
            long mix = seed * 31 + 7;
            for (boolean flips : new boolean[] {false, true}) {
                PinballGame game = new PinballGame(seed);
                for (int i = 0; i < 12000 && !game.isOver(); i++) {
                    double x = game.ballX(), y = game.ballY();
                    boolean near = flips && y > 82 && y < 97;
                    game.tick(game.isHeld() ? i % 40 < 12 + mix % 24 ? ArcadeGame.FIRE : 0 : near && x > 50 && x < 69 ? ArcadeGame.LEFT : near && x >= 69 && x < 87 ? ArcadeGame.RIGHT : 0);
                    h.assertTrue(game.ballX() > 23 && game.ballX() < 121 && game.ballY() > 5, "the ball got out at " + game.ballX() + ", " + game.ballY() + " with seed " + seed);
                }
                h.assertTrue(game.isOver() || flips, "the ball hangs at " + game.ballX() + ", " + game.ballY() + " with seed " + seed);
                if (flips) {
                    good += game.score();
                } else {
                    lazy += game.score();
                }
            }
        }
        h.assertTrue(lazy > 0 && good > lazy * 2, "playing should pay: " + good + " against " + lazy);
        h.succeed();
    }

    /** Whatever comes, somebody who always jumps at the right time gets over it: looks ahead by trying both. */
    @GameTest(template = EMPTY)
    public static void buggyCanAlwaysJump(GameTestHelper h) {
        for (long seed = 0; seed < 6; seed++) {
            byte[] keys = new byte[1200];
            for (int tick = 0; tick < keys.length - 45; tick += 5) {
                if (!survives(seed, keys, tick + 45)) {
                    boolean found = false;
                    for (int jump = Math.max(0, tick - 5); jump < tick + 45 && !found; jump++) {
                        keys[jump] = ArcadeGame.UP;
                        found = survives(seed, keys, jump + 40);
                        if (!found) {
                            keys[jump] = 0;
                        }
                    }
                    h.assertTrue(found, "no way past tick " + tick + " with seed " + seed);
                }
            }
        }
        h.succeed();
    }

    private static boolean survives(long seed, byte[] keys, int until) {
        ArcadeGame game = ArcadeGame.Title.MOON_BUGGY.start(seed);
        play(game, until, i -> i < keys.length ? keys[i] : 0);
        return !game.isOver();
    }

    @GameTest(template = EMPTY)
    public static void bestScoresAreKept(GameTestHelper h) {
        ArcadeScores scores = ArcadeScores.load(new CompoundTag(), h.getLevel().registryAccess());
        ArcadeGame.Title title = ArcadeGame.Title.BRICKS;
        h.assertFalse(scores.add(title, player(h, "nobody"), 0), "nothing for no points");
        for (int i = 1; i <= BestList.PLACES; i++) {
            h.assertTrue(scores.add(title, player(h, "arcade" + i), i * 10), "there is room");
        }
        h.assertFalse(scores.add(title, player(h, "late"), 10), "not better than the last");
        h.assertTrue(scores.add(title, player(h, "arcade1"), 500) && !scores.add(title, player(h, "arcade1"), 400), "only the best of each player counts");
        h.assertTrue(scores.add(title, player(h, "late"), 25), "the full list has a place for somebody better");
        ArcadeScores loaded = ArcadeScores.load(scores.save(new CompoundTag(), h.getLevel().registryAccess()), h.getLevel().registryAccess());
        List<BestList.Entry> best = loaded.best(title);
        h.assertTrue(best.equals(scores.best(title)) && best.size() == BestList.PLACES && best.getFirst().name().equals("arcade1") && best.getLast().name().equals("late") && loaded.best(ArcadeGame.Title.WORM).isEmpty(), "got " + best);
        h.assertTrue(loaded.read().list().equals(List.of(new Reading.Line("arcade1", "Bricks 500"))), "a board shows the champion, got " + loaded.read().list());
        h.succeed();
    }

    /** Only what the server has played itself counts, and only as fast as time goes by. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void serverPlaysAgain(GameTestHelper h) {
        ServerPlayer honest = player(h, "arcade honest"), cheat = player(h, "arcade cheat");
        ArcadeMenu menu = new ArcadeMenu(1, honest.getInventory(), ContainerLevelAccess.NULL), fast = new ArcadeMenu(2, cheat.getInventory(), ContainerLevelAccess.NULL);
        int button = ArcadeGame.Title.MOON_BUGGY.ordinal();
        h.assertFalse(menu.clickMenuButton(honest, 9), "there is no such game");
        menu.play(new byte[20]); // before it begins: nothing happens
        h.assertTrue(menu.clickMenuButton(honest, button) && fast.clickMenuButton(cheat, button), "they begin");
        for (int i = 0; i < 20; i++) {
            fast.play(new byte[ArcadePayloads.MOST_KEYS]);
        }
        h.assertTrue(fast.game() == null, "too fast");
        fast.removed(cheat);
        menu.play(new byte[40]);
        menu.removed(honest);
        List<BestList.Entry> best = ArcadeScores.of(h.getLevel()).best(ArcadeGame.Title.MOON_BUGGY);
        h.assertTrue(best.stream().anyMatch(entry -> entry.player().equals(honest.getUUID()) && entry.score() == 10), "leaving early counts: " + best);
        h.assertTrue(best.stream().noneMatch(entry -> entry.player().equals(cheat.getUUID())), "cheating doesn't");
        h.succeed();
    }

    @GameTest(template = EMPTY)
    public static void machineHasTwoHalves(GameTestHelper h) {
        BlockPos floor = new BlockPos(3, 1, 3), at = floor.above();
        h.setBlock(floor, Blocks.STONE);
        ServerPlayer player = player(h, "arcade builder");
        for (boolean room : new boolean[] {false, true}) {
            h.setBlock(at.above(), room ? Blocks.AIR : Blocks.STONE);
            player.setItemInHand(InteractionHand.MAIN_HAND, ModItems.ARCADE_MACHINE.toStack());
            BlockPos clicked = h.absolutePos(floor);
            player.getMainHandItem().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atBottomCenterOf(clicked.above()), Direction.UP, clicked, false)));
            h.assertTrue(h.getBlockState(at).is(ModBlocks.ARCADE_MACHINE) == room, "needs room above");
        }
        h.assertTrue(TwoHigh.isUpper(h.getBlockState(at.above())), "with its upper half");
        h.getLevel().destroyBlock(h.absolutePos(at.above()), true);
        h.assertBlockPresent(Blocks.AIR, at);
        h.assertItemEntityCountIs(ModItems.ARCADE_MACHINE.get(), at, 2, 1);
        h.succeed();
    }

    /** Stopped over the prize in the middle it brings one, over nothing none. Nobody can press while it grabs, and it gives up on whoever goes away. */
    @GameTest(template = EMPTY, timeoutTicks = 700)
    public static void clawGrabs(GameTestHelper h) {
        BlockPos pos = new BlockPos(3, 2, 4);
        BlockState state = ModBlocks.CLAW_MACHINE.get().defaultBlockState();
        h.setBlock(pos, state);
        h.setBlock(pos.above(), state.setValue(TwoHigh.HALF, DoubleBlockHalf.UPPER));
        ClawMachineBlockEntity machine = h.getBlockEntity(pos);
        h.assertTrue(machine.press(h.getLevel()).equals("empty"), "nothing to win");
        machine.prizes.insertItem(4, new ItemStack(Items.DIAMOND, 2), false);
        int middle = ClawMachineBlockEntity.SWEEP / 2;
        Runnable press = () -> machine.press(h.getLevel());
        h.startSequence()
                .thenExecute(press).thenIdle(middle).thenExecute(press).thenIdle(middle).thenExecute(press).thenExecute(() -> {
                    h.assertTrue(machine.caught().is(Items.DIAMOND) && machine.prizes.getStackInSlot(4).getCount() == 1, "over the middle");
                    h.assertTrue(machine.press(h.getLevel()) == null, "busy");
                }).thenIdle(ClawMachineBlockEntity.DONE + 8).thenExecute(() -> {
                    h.assertItemEntityCountIs(Items.DIAMOND, pos, 3, 1);
                    h.assertTrue(machine.phase() == ClawMachineBlockEntity.Phase.IDLE && machine.caught().isEmpty(), "ready again");
                }).thenExecute(press).thenIdle(middle / 2).thenExecute(press).thenIdle(middle).thenExecute(press)
                .thenExecute(() -> h.assertTrue(machine.caught().isEmpty() && machine.prizes.getStackInSlot(4).getCount() == 1, "beside it"))
                .thenIdle(ClawMachineBlockEntity.DONE + 8).thenExecute(press).thenIdle(320)
                .thenExecute(() -> h.assertTrue(machine.phase() == ClawMachineBlockEntity.Phase.IDLE, "nobody there any more")).thenSucceed();
    }

    /** Prizes go in at the side and not at the front, also in the upper half, and nothing gets lost when it is broken. */
    @GameTest(template = EMPTY)
    public static void clawMachineIsFilled(GameTestHelper h) {
        BlockPos pos = new BlockPos(3, 2, 4);
        BlockState state = ModBlocks.CLAW_MACHINE.get().defaultBlockState();
        h.setBlock(pos, state);
        h.setBlock(pos.above(), state.setValue(TwoHigh.HALF, DoubleBlockHalf.UPPER));
        ClawMachineBlockEntity machine = h.getBlockEntity(pos);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.CAKE));
        BlockPos upper = h.absolutePos(pos.above());
        for (Direction side : List.of(Direction.NORTH, Direction.EAST)) {
            h.getLevel().getBlockState(upper).useItemOn(player.getMainHandItem(), h.getLevel(), player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(upper), side, upper, false));
            h.assertTrue(player.getMainHandItem().isEmpty() == (side == Direction.EAST), "only at the side");
        }
        h.assertTrue(machine.prizes.getStackInSlot(0).is(Items.CAKE), "in the first place");
        h.setBlock(pos, Blocks.AIR);
        h.assertItemEntityPresent(Items.CAKE, pos, 2);
        h.succeed();
    }
}
