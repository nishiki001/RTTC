package io.github.nishiki001.rttc.content.games;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

/**
 * The rules of English draughts, which know nothing about blocks. Red sits at row 7 and begins. Whoever can jump has to, and goes on with the same piece as
 * long as it can. Who can't move has lost. A move is {@link #move from and to} in one number.
 */
public final class Draughts {
    public static final int SIZE = 8, FIELDS = SIZE * SIZE;
    /** Also the sign of their pieces. */
    public static final int RED = 1, WHITE = -1;
    static final int KING = 2;
    /** Moves without a jump and without a step of a man after which nobody wins any more. */
    static final int DRAW = 80;
    private static final int MAN_WORTH = 100, KING_WORTH = 170, ROW_WORTH = 3, LOST = 100_000;

    final byte[] fields;
    int turn = RED;
    /** The piece that is in the middle of its jumps, or -1. */
    int jumping = -1;
    int quiet;

    public Draughts() {
        this.fields = new byte[FIELDS];
        for (int i = 0; i < FIELDS; i++) {
            if (isDark(i)) {
                this.fields[i] = (byte) (row(i) < 3 ? WHITE : row(i) > 4 ? RED : 0);
            }
        }
    }

    Draughts(byte[] fields, int turn, int jumping, int quiet) {
        this.fields = fields;
        this.turn = turn;
        this.jumping = jumping;
        this.quiet = quiet;
    }

    private Draughts copy() {
        return new Draughts(this.fields.clone(), this.turn, this.jumping, this.quiet);
    }

    static int row(int field) {
        return field / SIZE;
    }

    static int column(int field) {
        return field % SIZE;
    }

    static boolean isDark(int field) {
        return (row(field) + column(field)) % 2 == 1;
    }

    static int move(int from, int to) {
        return from * FIELDS + to;
    }

    static int from(int move) {
        return move / FIELDS;
    }

    static int to(int move) {
        return move % FIELDS;
    }

    private static boolean isJump(int move) {
        return Math.abs(row(from(move)) - row(to(move))) == 2;
    }

    /** 0 if it is empty, 1 for a man, 2 for a king, and less than 0 for white. */
    public int at(int field) {
        return this.fields[field];
    }

    public int turn() {
        return this.turn;
    }

    /** All that is allowed now. */
    IntList moves() {
        IntList moves = new IntArrayList();
        for (int jump = 2; jump >= 1 && moves.isEmpty(); jump--) {
            if (jump == 1 && this.jumping >= 0) {
                break;
            }
            for (int from = 0; from < FIELDS; from++) {
                if (this.fields[from] * this.turn > 0 && (this.jumping < 0 || this.jumping == from)) {
                    add(moves, from, jump);
                }
            }
        }
        return moves;
    }

    private void add(IntList moves, int from, int far) {
        boolean king = Math.abs(this.fields[from]) == KING;
        for (int down = -1; down <= 1; down += 2) {
            if (!king && down != -this.turn) {
                continue;
            }
            for (int right = -1; right <= 1; right += 2) {
                int row = row(from) + down * far, column = column(from) + right * far;
                if (row >= 0 && row < SIZE && column >= 0 && column < SIZE && this.fields[row * SIZE + column] == 0
                        && (far == 1 || this.fields[(row - down) * SIZE + column - right] * this.turn < 0)) {
                    moves.add(move(from, row * SIZE + column));
                }
            }
        }
    }

    /** Where the piece on this field may go. */
    public IntList targets(int from) {
        IntList targets = new IntArrayList();
        moves().forEach(move -> {
            if (from(move) == from) {
                targets.add(to(move));
            }
        });
        return targets;
    }

    /** Only for one of {@link #moves}. */
    void play(int move) {
        int from = from(move), to = to(move);
        byte piece = this.fields[from];
        boolean man = Math.abs(piece) != KING, crowned = man && row(to) == (this.turn == RED ? 0 : SIZE - 1);
        this.fields[from] = 0;
        this.fields[to] = (byte) (crowned ? KING * this.turn : piece);
        this.quiet = man || isJump(move) ? 0 : this.quiet + 1;
        this.jumping = -1;
        if (isJump(move)) {
            this.fields[(from + to) / 2] = 0;
            IntList more = new IntArrayList();
            add(more, to, 2);
            if (!crowned && !more.isEmpty()) { // a new king has to wait
                this.jumping = to;
                return;
            }
        }
        this.turn = -this.turn;
    }

    boolean isDrawn() {
        return this.quiet >= DRAW;
    }

    boolean isOver() {
        return isDrawn() || moves().isEmpty();
    }

    /** What a decent, but not perfect player would do. Not to be asked when it is over. */
    int think(int depth, RandomSource random) {
        IntList moves = moves();
        int best = moves.getInt(0), most = Integer.MIN_VALUE;
        int first = random.nextInt(moves.size()); // of equally good ones not always the same
        for (int i = 0; i < moves.size(); i++) {
            int move = moves.getInt((first + i) % moves.size()), worth = after(move, depth, -LOST * 2, LOST * 2);
            if (worth > most) {
                most = worth;
                best = move;
            }
        }
        return best;
    }

    /** How good this move is for whoever makes it. */
    private int after(int move, int depth, int low, int high) {
        Draughts next = copy();
        next.play(move);
        return next.turn == this.turn ? next.worth(depth, low, high) : -next.worth(depth - 1, -high, -low);
    }

    /** For the one whose turn it is: alpha-beta search. */
    private int worth(int depth, int low, int high) {
        if (isDrawn()) {
            return 0;
        }
        IntList moves = moves();
        if (moves.isEmpty()) {
            return -LOST - depth; // better late than soon
        }
        if (depth <= 0 && !isJump(moves.getInt(0))) { // never stops in the middle of an exchange
            return count() * this.turn;
        }
        int most = -LOST * 2;
        for (int i = 0; i < moves.size() && most < high; i++) {
            most = Math.max(most, after(moves.getInt(i), depth, Math.max(low, most), high));
        }
        return most;
    }

    /** More than 0 if it looks good for red. */
    private int count() {
        int sum = 0;
        for (int i = 0; i < FIELDS; i++) {
            int piece = this.fields[i];
            if (piece != 0) {
                int side = Mth.sign(piece);
                sum += Math.abs(piece) == KING ? side * KING_WORTH : side * MAN_WORTH + ROW_WORTH * (side == RED ? SIZE - 1 - row(i) : -row(i));
            }
        }
        return sum;
    }
}
