package io.github.nishiki001.rttc.content.games;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class DraughtsTests {
    private static final String EMPTY = "empty";
    private static final BlockPos AT = new BlockPos(3, 1, 3);

    private DraughtsTests() {}

    /** From rows of r, R, w, W and dots. */
    private static Draughts board(int turn, String... rows) {
        byte[] fields = new byte[Draughts.FIELDS];
        for (int i = 0; i < fields.length; i++) {
            fields[i] = (byte) switch (rows[Draughts.row(i)].charAt(Draughts.column(i))) {
                case 'r' -> 1;
                case 'R' -> 2;
                case 'w' -> -1;
                case 'W' -> -2;
                default -> 0;
            };
        }
        return new Draughts(fields, turn, -1, 0);
    }

    private static int field(int row, int column) {
        return row * Draughts.SIZE + column;
    }

    private static int move(int row, int column, int toRow, int toColumn) {
        return Draughts.move(field(row, column), field(toRow, toColumn));
    }

    @GameTest(template = EMPTY)
    public static void draughtsRules(GameTestHelper h) {
        h.assertTrue(new Draughts().moves().size() == 7, "seven moves to begin with");
        Draughts jumps = board(Draughts.RED, "........", "........", ".w......", "........", "...w....", "..r...r.", "........", "........");
        h.assertTrue(jumps.moves().size() == 1 && jumps.moves().getInt(0) == move(5, 2, 3, 4), "has to jump, and only that one can");
        jumps = board(Draughts.RED, "........", "........", "..w.....", "........", "..w.....", ".r......", "........", "........");
        jumps.play(move(5, 1, 3, 3));
        h.assertTrue(jumps.turn() == Draughts.RED && jumps.moves().size() == 1 && jumps.at(field(4, 2)) == 0, "goes on with the same piece");
        jumps.play(move(3, 3, 1, 1));
        h.assertTrue(jumps.turn() == Draughts.WHITE && jumps.isOver(), "white has nothing left, so red has won");
        Draughts crown = board(Draughts.RED, "........", "..w.w...", ".r......", "........", "........", "........", "........", "........");
        crown.play(move(2, 1, 0, 3));
        h.assertTrue(crown.at(field(0, 3)) == Draughts.KING && crown.turn() == Draughts.WHITE, "a new king waits, even if it could jump");
        crown.play(move(1, 4, 2, 5));
        h.assertTrue(crown.targets(field(0, 3)).size() == 2, "and then goes backwards");
        Draughts kings = board(Draughts.RED, ".W......", "........", "........", "........", "........", "........", "........", "R.......");
        for (int i = 0; i < Draughts.DRAW; i++) {
            h.assertFalse(kings.isOver(), "goes on, after " + i);
            kings.play(i % 4 == 0 ? move(7, 0, 6, 1) : i % 4 == 2 ? move(6, 1, 7, 0) : i % 4 == 1 ? move(0, 1, 1, 0) : move(1, 0, 0, 1));
        }
        h.assertTrue(kings.isDrawn(), "nobody gets anywhere");
        h.succeed();
    }

    /** Against somebody who moves without thinking it should hardly ever lose, and it must be quick about it. */
    @GameTest(template = EMPTY, batch = "draughts")
    public static void draughtsTableThinks(GameTestHelper h) {
        RandomSource random = RandomSource.create(5);
        int won = 0, thoughts = 0;
        long worst = 0, all = 0;
        for (int round = 0; round < 10; round++) {
            Draughts game = new Draughts();
            while (!game.isOver()) {
                if (game.turn() == Draughts.WHITE) {
                    long begun = System.nanoTime();
                    game.play(game.think(DraughtsTableBlockEntity.DEPTH, random));
                    long took = System.nanoTime() - begun;
                    worst = Math.max(worst, took);
                    all += took;
                    thoughts++;
                } else {
                    game.play(game.moves().getInt(random.nextInt(game.moves().size())));
                }
            }
            won += !game.isDrawn() && game.turn() == Draughts.RED ? 1 : 0;
        }
        RTTC.LOGGER.info("Draughts: {} us a move, at most {} us", all / thoughts / 1000, worst / 1000);
        h.assertTrue(won >= 9, "won " + won + " of 10");
        h.assertTrue(all / thoughts < 5_000_000, "takes " + all / thoughts + " ns for a move");
        h.succeed();
    }

    /** Every field, whichever way the table stands. */
    @GameTest(template = EMPTY)
    public static void draughtsFieldsFit(GameTestHelper h) {
        for (Direction front : Direction.Plane.HORIZONTAL) {
            for (int i = 0; i < Draughts.FIELDS; i++) {
                Vec3 at = DraughtsTableBlock.place(front, i);
                h.assertTrue(DraughtsTableBlock.field(front, at.x, at.z) == i, front + " " + i);
            }
            Vec3 red = DraughtsTableBlock.place(front, field(7, 3)).subtract(0.5, 1, 0.5);
            h.assertTrue(red.x * front.getStepX() + red.z * front.getStepZ() > 0.4, "red sits at the front");
        }
        h.succeed();
    }

    private static ServerPlayer player(GameTestHelper h) {
        ServerPlayer player = h.makeMockServerPlayerInLevel();
        player.setGameMode(GameType.CREATIVE);
        player.moveTo(h.absoluteVec(new Vec3(3.5, 1, 1.5)));
        return player;
    }

    private static void click(GameTestHelper h, ServerPlayer player, int row, int column) {
        BlockState state = h.getBlockState(AT);
        BlockPos pos = h.absolutePos(AT);
        Vec3 at = Vec3.atLowerCornerOf(pos).add(DraughtsTableBlock.place(state.getValue(DraughtsTableBlock.FACING), field(row, column)));
        state.useWithoutItem(h.getLevel(), player, new BlockHitResult(at, Direction.UP, pos, false));
    }

    /** Alone against the table, until a friend takes over its side. */
    @GameTest(template = EMPTY, timeoutTicks = 400, batch = "draughts")
    public static void draughtsAtTheTable(GameTestHelper h) {
        h.setBlock(AT, ModBlocks.DRAUGHTS_TABLE.get());
        DraughtsTableBlockEntity table = h.getBlockEntity(AT);
        ServerPlayer red = player(h), white = player(h);
        click(h, red, 4, 1);
        h.assertTrue(table.selected() < 0, "nothing on an empty field");
        click(h, red, 5, 0);
        h.assertTrue(table.selected() == field(5, 0), "picked up");
        click(h, red, 3, 2);
        h.assertTrue(table.game().turn() == Draughts.RED, "not so far");
        click(h, red, 4, 1);
        h.assertTrue(table.game().turn() == Draughts.WHITE && table.game().at(field(4, 1)) == 1, "has moved");
        click(h, red, 5, 2);
        h.assertTrue(table.selected() < 0, "not twice");
        h.startSequence().thenWaitUntil(() -> h.assertTrue(table.game().turn() == Draughts.RED, "the table answers")).thenExecute(() -> {
            table.setGame(new Draughts());
            click(h, white, 5, 0);
            h.assertTrue(table.selected() < 0, "red is taken");
            click(h, white, 2, 1);
            click(h, red, 5, 0);
            click(h, red, 4, 1);
        }).thenExecuteAfter(2 * DraughtsTableBlockEntity.THINKS, () -> {
            h.assertTrue(table.game().turn() == Draughts.WHITE, "waits for the friend");
            CompoundTag tag = table.saveWithoutMetadata(h.getLevel().registryAccess());
            table.setGame(new Draughts());
            table.loadWithComponents(tag, h.getLevel().registryAccess());
            h.assertTrue(table.game().turn() == Draughts.WHITE && table.game().at(field(4, 1)) == 1, "as it was after a reload");
            click(h, white, 2, 1);
            click(h, white, 3, 0);
            h.assertTrue(table.game().turn() == Draughts.RED, "and goes on");
            h.getLevel().getServer().getPlayerList().remove(red);
            click(h, white, 2, 3);
        }).thenWaitUntil(() -> h.assertTrue(table.game().turn() == Draughts.WHITE, "plays for whoever has left")).thenExecute(() -> {
            table.setGame(board(Draughts.WHITE, "........", "........", "..w.....", ".r......", "........", "........", "........", "........"));
            click(h, white, 2, 2);
            click(h, white, 4, 0);
            h.assertTrue(table.game().isOver(), "won");
            click(h, white, 0, 0);
            h.assertTrue(table.game().moves().size() == 7 && table.game().turn() == Draughts.RED, "a new one with the next click");
            h.getLevel().getServer().getPlayerList().remove(white);
        }).thenSucceed();
    }
}
