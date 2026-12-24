package io.github.nishiki001.rttc.content.arcade;

import java.util.Arrays;

/** Three balls, two flippers, bumpers in the middle and targets on the walls. Whoever hits all targets gets more points for everything from then on. */
final class PinballGame extends ArcadeGame {
    /** The table, and the lane at its right that the ball comes up in. */
    private static final int LEFT_WALL = 24, RIGHT_WALL = 112, OUTSIDE = 120, TOP = 6;
    private static final double RADIUS = 2, GRAVITY = 0.16, FASTEST = 8, BOUNCE = 0.55, FLIP_BOUNCE = 0.35;
    /** So many looks for each tick: never more than half a pixel at once, or the ball goes through things. */
    private static final int LOOKS = 16;
    /** Lines that never move, each from x, y to x, y. */
    private static final int[][] WALLS = {
        {LEFT_WALL, 76, LEFT_WALL, 16}, {LEFT_WALL, 16, 34, TOP}, {34, TOP, 108, TOP}, {108, TOP, OUTSIDE, 18}, {OUTSIDE, 18, OUTSIDE, HEIGHT},
        {RIGHT_WALL, 26, RIGHT_WALL, HEIGHT}, {LEFT_WALL, 76, 49, 88}, {RIGHT_WALL, 76, 87, 88}};
    /** Below the top, so that the ball doesn't just roll around the edge. */
    private static final int[][] PINS = {{38, 19}, {53, 15}, {68, 18}, {83, 15}, {98, 19}};
    private static final int PIN = 1;
    /** Shuts the lane behind the ball. */
    private static final int[] GATE = {RIGHT_WALL, 26, OUTSIDE, 18};
    /** These throw the ball away. */
    private static final int[][] SLINGS = {{34, 60, 43, 73}, {34, 60, 34, 69}, {34, 69, 43, 73}, {102, 60, 93, 73}, {102, 60, 102, 69}, {102, 69, 93, 73}};
    private static final int[][] BUMPERS = {{53, 33}, {83, 33}, {68, 52}};
    private static final int BUMPER = 8, TARGETS = 6, TARGET_TOP = 30, TARGET_STEP = 11, TARGET_HEIGHT = 8;
    private static final double KICK = 4, SLING_KICK = 2.6;
    /** Degrees below level, at rest and up, and a tick. */
    private static final double REST = 25, UP_ANGLE = -30, FLIP = 28;
    /** Lower than the slopes that lead to them, or the ball would rest in the notch. */
    private static final int PIVOT_LEFT = 49, PIVOT_RIGHT = 87, PIVOT_Y = 90, FLIPPER = 17;
    private static final double THICK = 1.5;
    private static final int START_X = 116, START_Y = 98, FULL = 24, LIVES = 3, MOST = 5, FLASH = 4;
    private static final double WEAKEST = 3.5;
    private static final int BUMPER_POINTS = 10, SLING_POINTS = 5, TARGET_POINTS = 25, ALL_POINTS = 250;
    private static final int NIGHT = 0xFF141030, TABLE = 0xFF1C2858, STEEL = 0xFFB8C0C8, WHITE = 0xFFF0F0F0, RED = 0xFFD8403A, YELLOW = 0xFFE8D040, GREEN = 0xFF58B848, ORANGE = 0xFFE88A30, DARK = 0xFF404860;

    private double x = START_X, y = START_Y, dx, dy, left = REST, right = REST;
    private int power, balls = LIVES, times = 1;
    private boolean held = true, out;
    private final boolean[] down = new boolean[TARGETS];
    /** Ticks that each bumper still glows. */
    private final int[] glow = new int[BUMPERS.length];

    PinballGame(long seed) {
        super(seed);
    }

    @Override
    protected void step(int keys, int pressed) {
        for (int i = 0; i < this.glow.length; i++) {
            this.glow[i] = Math.max(0, this.glow[i] - 1);
        }
        if (this.held) {
            pull((keys & (FIRE | DOWN)) != 0);
        }
        if ((pressed & (LEFT | RIGHT)) != 0) {
            sound(Sound.JUMP);
        }
        double turnLeft = turn(this.left, (keys & LEFT) != 0), turnRight = turn(this.right, (keys & RIGHT) != 0);
        if (!this.held) {
            this.dy += GRAVITY;
        }
        for (int i = 0; i < LOOKS; i++) {
            this.left += turnLeft / LOOKS;
            this.right += turnRight / LOOKS;
            if (!this.held && !isOver()) {
                move(turnLeft, turnRight);
            }
        }
    }

    /** The longer, the faster it goes. */
    private void pull(boolean pulls) {
        if (pulls) {
            this.power = Math.min(FULL, this.power + 1);
        } else if (this.power > 0) {
            this.dy = -(WEAKEST + (FASTEST - WEAKEST) * this.power / FULL) - this.random.nextDouble() * 0.2;
            this.power = 0;
            this.held = false;
            sound(Sound.HIT);
        }
    }

    private static double turn(double angle, boolean up) {
        return Math.clamp((up ? UP_ANGLE : REST) - angle, -FLIP, FLIP);
    }

    /** One look. The turns are those of the flippers in this tick. */
    private void move(double turnLeft, double turnRight) {
        double speed = Math.sqrt(this.dx * this.dx + this.dy * this.dy);
        if (speed > FASTEST) {
            this.dx *= FASTEST / speed;
            this.dy *= FASTEST / speed;
        }
        this.x += this.dx / LOOKS;
        this.y += this.dy / LOOKS;
        for (int[] wall : WALLS) {
            touch(wall[0], wall[1], wall[2], wall[3], RADIUS, BOUNCE, 0);
        }
        for (int[] pin : PINS) {
            touch(pin[0], pin[1], pin[0], pin[1], RADIUS + PIN, BOUNCE, 0);
        }
        if (this.out) {
            touch(GATE[0], GATE[1], GATE[2], GATE[3], RADIUS, BOUNCE, 0);
        } else if (this.x < RIGHT_WALL - RADIUS) {
            this.out = true;
        } else if (this.y > START_Y) { // too weak
            hold();
            return;
        }
        for (int[] sling : SLINGS) {
            if (touch(sling[0], sling[1], sling[2], sling[3], RADIUS, BOUNCE, SLING_KICK)) {
                gain(SLING_POINTS, Sound.HIT);
            }
        }
        for (int i = 0; i < BUMPERS.length; i++) {
            if (touch(BUMPERS[i][0], BUMPERS[i][1], BUMPERS[i][0], BUMPERS[i][1], RADIUS + BUMPER, BOUNCE, KICK)) {
                this.glow[i] = FLASH;
                gain(BUMPER_POINTS, Sound.SCORE);
            }
        }
        targets();
        flipper(PIVOT_LEFT, 1, this.left, turnLeft);
        flipper(PIVOT_RIGHT, -1, this.right, turnRight);
        if (this.y > HEIGHT + RADIUS) {
            sound(Sound.HIT);
            hold();
            if (--this.balls == 0) {
                end();
            }
        }
    }

    private void hold() {
        this.x = START_X;
        this.y = START_Y;
        this.dx = this.dy = 0;
        this.held = true;
        this.out = false;
    }

    private void gain(int points, Sound sound) {
        score(points * this.times);
        sound(sound);
    }

    /** Whether the ball hits a line, or a place if both ends are the same. It bounces off, and no slower than the kick if there is one. */
    private boolean touch(double x0, double y0, double x1, double y1, double reach, double bounce, double kick) {
        double part = nearest(x0, y0, x1, y1), awayX = this.x - x0 - (x1 - x0) * part, awayY = this.y - y0 - (y1 - y0) * part;
        return bounce(awayX, awayY, reach, bounce, kick, 0, 0);
    }

    /** From 0 to 1: the place on the line next to the ball. */
    private double nearest(double x0, double y0, double x1, double y1) {
        double wide = x1 - x0, high = y1 - y0, length = wide * wide + high * high;
        return length == 0 ? 0 : Math.clamp(((this.x - x0) * wide + (this.y - y0) * high) / length, 0, 1);
    }

    /** away: from the nearest place to the ball. The last two are how fast that place moves. */
    private boolean bounce(double awayX, double awayY, double reach, double bounce, double kick, double moveX, double moveY) {
        double distance = Math.sqrt(awayX * awayX + awayY * awayY);
        if (distance >= reach || distance == 0) {
            return false;
        }
        double normalX = awayX / distance, normalY = awayY / distance, into = (this.dx - moveX) * normalX + (this.dy - moveY) * normalY;
        this.x += normalX * (reach - distance);
        this.y += normalY * (reach - distance);
        if (into >= 0) {
            return false;
        }
        double push = Math.max(-into * bounce, kick) - into;
        this.dx += normalX * push;
        this.dy += normalY * push;
        return true;
    }

    /** side: 1 if it points to the right. */
    private void flipper(int pivot, int side, double angle, double turn) {
        double radians = Math.toRadians(angle), tipX = pivot + side * StrictMath.cos(radians) * FLIPPER, tipY = PIVOT_Y + StrictMath.sin(radians) * FLIPPER;
        double part = nearest(pivot, PIVOT_Y, tipX, tipY), armX = (tipX - pivot) * part, armY = (tipY - PIVOT_Y) * part, spin = Math.toRadians(turn) * side;
        bounce(this.x - pivot - armX, this.y - PIVOT_Y - armY, RADIUS + THICK, FLIP_BOUNCE, 0, -armY * spin, armX * spin);
    }

    private static int targetTop(int target) {
        return TARGET_TOP + target / 2 * TARGET_STEP;
    }

    /** Three on each side. The wall behind them has already sent the ball back. */
    private void targets() {
        boolean atLeft = this.x < LEFT_WALL + RADIUS + 1;
        if (!atLeft && (this.x < RIGHT_WALL - RADIUS - 1 || this.x > RIGHT_WALL)) {
            return;
        }
        boolean all = true;
        for (int i = 0; i < TARGETS; i++) {
            if (!this.down[i] && i % 2 == (atLeft ? 0 : 1) && this.y >= targetTop(i) && this.y < targetTop(i) + TARGET_HEIGHT) {
                this.down[i] = true;
                gain(TARGET_POINTS, Sound.SCORE);
            }
            all &= this.down[i];
        }
        if (all) {
            Arrays.fill(this.down, false);
            gain(ALL_POINTS, Sound.JUMP);
            this.times = Math.min(MOST, this.times + 1);
        }
    }

    double ballX() {
        return this.x;
    }

    double ballY() {
        return this.y;
    }

    boolean isHeld() {
        return this.held;
    }

    @Override
    public void draw(Canvas canvas) {
        canvas.box(0, 0, WIDTH, HEIGHT, NIGHT);
        for (int row = TOP; row < HEIGHT; row++) { // its corners are cut off
            int from = LEFT_WALL + Math.max(0, 16 - row), to = OUTSIDE - Math.max(0, 18 - row);
            canvas.box(from, row, to - from, 1, TABLE);
        }
        for (int[] wall : WALLS) {
            line(canvas, wall[0], wall[1], wall[2], wall[3], 1, STEEL);
        }
        if (this.out) {
            line(canvas, GATE[0], GATE[1], GATE[2], GATE[3], 1, ORANGE);
        }
        for (int[] pin : PINS) {
            disc(canvas, pin[0], pin[1], PIN, STEEL);
        }
        for (int[] sling : SLINGS) {
            line(canvas, sling[0], sling[1], sling[2], sling[3], 1, GREEN);
        }
        for (int i = 0; i < BUMPERS.length; i++) {
            disc(canvas, BUMPERS[i][0], BUMPERS[i][1], BUMPER, this.glow[i] > 0 ? WHITE : RED);
            disc(canvas, BUMPERS[i][0], BUMPERS[i][1], BUMPER - 2, this.glow[i] > 0 ? YELLOW : WHITE);
            disc(canvas, BUMPERS[i][0], BUMPERS[i][1], 2, RED);
        }
        for (int i = 0; i < TARGETS; i++) {
            canvas.box(i % 2 == 0 ? LEFT_WALL : RIGHT_WALL - 1, targetTop(i), 2, TARGET_HEIGHT, this.down[i] ? DARK : YELLOW);
        }
        flipper(canvas, PIVOT_LEFT, 1, this.left);
        flipper(canvas, PIVOT_RIGHT, -1, this.right);
        disc(canvas, (int) this.x, (int) this.y, (int) RADIUS, WHITE);
        for (int i = 0; i < LIVES; i++) { // the balls at the left, what the points are worth below them
            disc(canvas, 10, 24 + i * 8, 2, i < this.balls ? WHITE : DARK);
        }
        for (int i = 0; i < MOST; i++) {
            canvas.box(6, HEIGHT - 12 - i * 7, 9, 5, i < this.times ? ORANGE : DARK);
        }
        int pulled = this.power * 40 / FULL;
        canvas.box(129, HEIGHT - 50, 6, 40, DARK);
        canvas.box(129, HEIGHT - 10 - pulled, 6, pulled, this.power == FULL ? RED : YELLOW);
    }

    private static void flipper(Canvas canvas, int pivot, int side, double angle) {
        double radians = Math.toRadians(angle);
        line(canvas, pivot, PIVOT_Y, (int) Math.round(pivot + side * Math.cos(radians) * FLIPPER), (int) Math.round(PIVOT_Y + Math.sin(radians) * FLIPPER), 3, ORANGE);
    }

    private static void line(Canvas canvas, int x0, int y0, int x1, int y1, int thick, int colour) {
        if (x0 == x1 || y0 == y1) {
            canvas.box(Math.min(x0, x1), Math.min(y0, y1), Math.max(thick, Math.abs(x1 - x0)), Math.max(thick, Math.abs(y1 - y0)), colour);
            return;
        }
        int steps = Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0));
        for (int i = 0; i <= steps; i++) {
            canvas.box(x0 + (x1 - x0) * i / steps - thick / 2, y0 + (y1 - y0) * i / steps - thick / 2, thick, thick, colour);
        }
    }

    private static void disc(Canvas canvas, int x, int y, int radius, int colour) {
        for (int row = -radius; row <= radius; row++) {
            int half = (int) Math.sqrt(radius * radius + radius - row * row);
            canvas.box(x - half, y + row, half * 2 + 1, 1, colour);
        }
    }
}
