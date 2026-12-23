package io.github.nishiki001.rttc.content.arcade;

import java.util.ArrayDeque;
import java.util.Deque;

/** Drives over the Moon by itself, faster and faster. Jump over craters and rocks. */
final class MoonBuggyGame extends ArcadeGame {
    private static final int GROUND = 84, X = 22, LONG = 18, HIGH = 9;
    /** Of a pixel. */
    private static final int PART = 16;
    /** In parts a tick. The buggy stays up for about 19 ticks. */
    private static final int LEAP = 56, FALL = 6, SPEED = 36, FASTEST = 80, FASTER = 70;
    private static final int CRATER = 12, ROCK = 8, ROCK_HIGH = 7;
    /** From one thing to the next: so many ticks to land and look, and at most as many pixels more by chance. */
    private static final int BREAK = 30, CHANCE = 70;
    private static final int POINT = 4, BONUS = 5;
    private static final int SPACE = 0xFF08080F, STAR = 0xFFB0B0C0, EARTH = 0xFF3C78D8, LAND = 0xFF48A048, HILL = 0xFF5A5A66, DUST = 0xFFB4B4BC, DUST_DARK = 0xFF8C8C96, HOLE = 0xFF1C1C24, STONE = 0xFF74747E, STONE_LIGHT = 0xFF9A9AA4,
            BODY = 0xFFE0C040, CABIN = 0xFF60C8E0, WHEEL = 0xFF303038, HUB = 0xFFD0D0D8;

    /** left is in parts from the edge of the screen. */
    private record Thing(int left, int wide, boolean rock) {
        Thing moved(int by) {
            return new Thing(this.left - by, this.wide, this.rock);
        }
    }

    private Deque<Thing> things = new ArrayDeque<>();
    private int up, rise, way, next = WIDTH * PART;

    MoonBuggyGame(long seed) {
        super(seed);
    }

    private int speed() {
        return Math.min(FASTEST, SPEED + this.ticks / FASTER);
    }

    @Override
    protected void step(int keys, int pressed) {
        int speed = speed();
        this.way += speed;
        this.next -= speed;
        if (this.next <= 0) {
            boolean rock = this.random.nextInt(3) == 0;
            int wide = rock ? ROCK : CRATER + this.random.nextInt(CRATER);
            this.things.addLast(new Thing(WIDTH * PART, wide, rock));
            this.next = speed * BREAK + (wide + this.random.nextInt(CHANCE)) * PART;
        }
        if (this.up == 0 && (keys & (FIRE | UP)) != 0) {
            this.rise = LEAP;
            sound(Sound.JUMP);
        }
        if (this.up > 0 || this.rise > 0) {
            this.up += this.rise;
            this.rise -= FALL;
            if (this.up <= 0) {
                this.up = 0;
                this.rise = 0;
            }
        }
        Deque<Thing> moved = new ArrayDeque<>();
        for (Thing thing : this.things) {
            Thing now = thing.moved(speed);
            int left = now.left / PART;
            if (left + now.wide > 0) {
                moved.addLast(now);
            } else {
                score(BONUS);
                sound(Sound.SCORE);
            }
            // a wheel in the hole or the front on a rock; a little of both is forgiven
            if (now.rock ? left + 2 < X + LONG && left + now.wide - 2 > X && this.up < (ROCK_HIGH - 1) * PART : this.up == 0 && (inside(now, X + 4) || inside(now, X + LONG - 4))) {
                end();
            }
        }
        this.things = moved;
        if (this.ticks % POINT == 0 && !isOver()) {
            score(1);
        }
    }

    private static boolean inside(Thing crater, int x) {
        return x > crater.left / PART + 1 && x < crater.left / PART + crater.wide - 1;
    }

    @Override
    public void draw(Canvas canvas) {
        canvas.box(0, 0, WIDTH, HEIGHT, SPACE);
        for (int i = 0; i < 24; i++) {
            canvas.box((i * 53 + 7) % WIDTH, (i * 31 + 5) % 60, 1, 1, STAR);
        }
        canvas.box(112, 12, 12, 16, EARTH);
        canvas.box(110, 14, 16, 12, EARTH);
        canvas.box(113, 15, 6, 5, LAND);
        canvas.box(119, 21, 4, 4, LAND);
        for (int i = 0; i < 5; i++) {
            int left = Math.floorMod(i * 40 - this.way / PART / 4, 200) - 40, high = 10 + i * 7 % 13;
            for (int step = 0; step < 4; step++) {
                canvas.box(Math.max(0, left + step * 4), GROUND - high + step * high / 4, Math.clamp(left + 40 - step * 4, 0, WIDTH) - Math.clamp(left + step * 4, 0, WIDTH), high - step * high / 4, HILL);
            }
        }
        canvas.box(0, GROUND, WIDTH, HEIGHT - GROUND, DUST);
        for (int i = 0; i < 16; i++) {
            canvas.box(Math.floorMod(i * 47 - this.way / PART, WIDTH), GROUND + 3 + i * 5 % 15, 2, 1, DUST_DARK);
        }
        for (Thing thing : this.things) {
            int left = Math.clamp(thing.left / PART, 0, WIDTH), right = Math.clamp(thing.left / PART + thing.wide, 0, WIDTH);
            if (thing.rock) {
                canvas.box(left, GROUND - ROCK_HIGH + 2, right - left, ROCK_HIGH - 2, STONE);
                canvas.box(Math.min(left + 1, right), GROUND - ROCK_HIGH, Math.max(0, right - left - 3), 3, STONE_LIGHT);
            } else {
                canvas.box(left, GROUND, right - left, 9, HOLE);
            }
        }
        int top = GROUND - HIGH - this.up / PART;
        canvas.box(X, top + 3, LONG, 4, BODY);
        canvas.box(X + 9, top, 6, 4, CABIN);
        canvas.box(X + 2, top - 3, 1, 6, HUB);
        for (int wheel : new int[] {X + 1, X + LONG - 6}) {
            canvas.box(wheel, top + 5, 5, 5, WHEEL);
            canvas.box(wheel + 1 + this.way / PART / 4 % 2 * 2, top + 7, 1, 1, HUB);
        }
    }
}
