package io.github.nishiki001.rttc.content.arcade;

import java.util.ArrayDeque;
import java.util.Deque;

/** Eats apples and gets longer and faster. Must not bite itself or the edge. */
final class WormGame extends ArcadeGame {
    private static final int CELL = 8, COLUMNS = WIDTH / CELL, ROWS = HEIGHT / CELL, START = 4, POINTS = 10;
    /** Ticks for a step at first and at the end, and how many apples make it a tick faster. */
    private static final int SLOW = 4, FAST = 2, FASTER = 12;
    /** Turns that it remembers, for two quick ones after another. */
    private static final int AHEAD = 2;
    private static final int GRASS = 0xFF16301A, GRASS_LIGHT = 0xFF1A3820, SKIN = 0xFFE89AA0, SKIN_DARK = 0xFFCC7880, EYE = 0xFF201010, APPLE = 0xFFE03028, STALK = 0xFF7A5230;

    /** Cells as numbers, the head first. */
    private final Deque<Integer> worm = new ArrayDeque<>();
    private final Deque<Integer> turns = new ArrayDeque<>();
    private int way = RIGHT, apple, eaten, wait = SLOW;

    WormGame(long seed) {
        super(seed);
        for (int i = 0; i < START; i++) {
            this.worm.addLast(cell(COLUMNS / 3 - i, ROWS / 2));
        }
        grow();
    }

    private static int cell(int x, int y) {
        return y * COLUMNS + x;
    }

    private void grow() {
        do {
            this.apple = this.random.nextInt(COLUMNS * ROWS);
        } while (this.worm.contains(this.apple));
    }

    @Override
    protected void step(int keys, int pressed) {
        for (int key : new int[] {LEFT, RIGHT, UP, DOWN}) {
            int last = this.turns.isEmpty() ? this.way : this.turns.getLast();
            if ((pressed & key) != 0 && this.turns.size() < AHEAD && isLevel(key) != isLevel(last)) {
                this.turns.addLast(key);
            }
        }
        if (--this.wait > 0) {
            return;
        }
        this.wait = Math.max(FAST, SLOW - this.eaten / FASTER);
        if (!this.turns.isEmpty()) {
            this.way = this.turns.removeFirst();
        }
        int head = this.worm.getFirst(), x = head % COLUMNS + (this.way == RIGHT ? 1 : this.way == LEFT ? -1 : 0), y = head / COLUMNS + (this.way == DOWN ? 1 : this.way == UP ? -1 : 0);
        if (x < 0 || x >= COLUMNS || y < 0 || y >= ROWS) {
            end();
            return;
        }
        int next = cell(x, y);
        boolean eats = next == this.apple;
        if (!eats) {
            this.worm.removeLast();
        }
        if (this.worm.contains(next)) {
            end();
            return;
        }
        this.worm.addFirst(next);
        if (eats) {
            this.eaten++;
            score(POINTS);
            sound(Sound.SCORE);
            if (this.worm.size() == COLUMNS * ROWS) {
                end(); // there is no room for another apple
            } else {
                grow();
            }
        }
    }

    private static boolean isLevel(int key) {
        return key == LEFT || key == RIGHT;
    }

    @Override
    public void draw(Canvas canvas) {
        canvas.box(0, 0, WIDTH, HEIGHT, GRASS);
        for (int i = 0; i < COLUMNS * ROWS; i++) {
            if ((i % COLUMNS + i / COLUMNS) % 2 == 0) {
                canvas.box(i % COLUMNS * CELL, i / COLUMNS * CELL, CELL, CELL, GRASS_LIGHT);
            }
        }
        int x = this.apple % COLUMNS * CELL, y = this.apple / COLUMNS * CELL;
        canvas.box(x + 1, y + 2, CELL - 2, CELL - 3, APPLE);
        canvas.box(x + 4, y, 1, 3, STALK);
        int i = 0;
        for (int cell : this.worm) {
            x = cell % COLUMNS * CELL;
            y = cell / COLUMNS * CELL;
            canvas.box(x, y, CELL, CELL, i % 2 == 0 ? SKIN : SKIN_DARK);
            if (i++ == 0) {
                boolean level = isLevel(this.way);
                int front = this.way == RIGHT || this.way == DOWN ? 5 : 1;
                canvas.box(x + (level ? front : 1), y + (level ? 1 : front), 2, 2, EYE);
                canvas.box(x + (level ? front : 5), y + (level ? 5 : front), 2, 2, EYE);
            }
        }
    }
}
