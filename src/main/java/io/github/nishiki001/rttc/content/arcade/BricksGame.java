package io.github.nishiki001.rttc.content.arcade;

import java.util.Arrays;

/** A ball, a bat and a wall. Three balls; a new wall comes when the old one is gone, and the ball gets faster. */
final class BricksGame extends ArcadeGame {
    private static final int COLUMNS = 9, ROWS = 5, BRICK = WIDTH / COLUMNS, THICK = 6, TOP = 14, BALL = 3, BAT = 26, BAT_Y = HEIGHT - 8, BAT_HEIGHT = 3, BAT_SPEED = 4;
    /** Of a pixel, for the ball. */
    private static final int PART = 16;
    /** In parts a tick, and how much more for each wall. */
    private static final int SPEED = 34, MORE = 6, FASTEST = 64;
    private static final int LIVES = 3, POINTS = 10;
    private static final int[] COLOURS = {0xFFD8403A, 0xFFE88A30, 0xFFE8D040, 0xFF58B848, 0xFF4080D8};
    private static final int NIGHT = 0xFF101020, WHITE = 0xFFF0F0F0, SHADE = 0x40000000, STEEL = 0xFFB8C0C8;

    private final boolean[] bricks = new boolean[COLUMNS * ROWS];
    private int bat = (WIDTH - BAT) / 2, x, y, dx, dy, left, walls, balls = LIVES;
    private boolean held = true;

    BricksGame(long seed) {
        super(seed);
        build();
    }

    private void build() {
        Arrays.fill(this.bricks, true);
        this.left = this.bricks.length;
    }

    @Override
    protected void step(int keys, int pressed) {
        this.bat = Math.clamp(this.bat + ((keys & RIGHT) != 0 ? BAT_SPEED : 0) - ((keys & LEFT) != 0 ? BAT_SPEED : 0), 0, WIDTH - BAT);
        if (this.held) {
            this.x = (this.bat + (BAT - BALL) / 2) * PART;
            this.y = (BAT_Y - BALL) * PART;
            if ((pressed & (FIRE | UP)) != 0) {
                this.held = false;
                this.dy = -Math.min(FASTEST, SPEED + MORE * this.walls);
                this.dx = (this.random.nextBoolean() ? 1 : -1) * (8 + this.random.nextInt(16));
                sound(Sound.JUMP);
            }
            return;
        }
        for (int i = 0; i < 4 && !this.held && !isOver(); i++) { // never more than a pixel at once, or it goes through things
            move();
        }
    }

    private void move() {
        this.x += this.dx / 4;
        if (this.x < 0 || this.x > (WIDTH - BALL) * PART || hitsBrick()) {
            this.x -= this.dx / 4;
            this.dx = -this.dx;
        }
        this.y += this.dy / 4;
        if (this.y < 0 || hitsBrick()) {
            this.y -= this.dy / 4;
            this.dy = -this.dy;
        }
        int px = this.x / PART, py = this.y / PART;
        if (this.dy > 0 && py + BALL >= BAT_Y && py < BAT_Y + BAT_HEIGHT && px + BALL > this.bat && px < this.bat + BAT) {
            this.dy = -this.dy;
            this.dx = (px + BALL / 2 - this.bat - BAT / 2) * 3; // the further out, the flatter
            sound(Sound.HIT);
        } else if (py > HEIGHT) {
            this.held = true;
            sound(Sound.HIT);
            if (--this.balls == 0) {
                end();
            }
        }
        if (this.left == 0) {
            this.walls++;
            this.held = true;
            build();
        }
    }

    /** And takes it away. */
    private boolean hitsBrick() {
        for (int corner = 0; corner < 4; corner++) {
            int column = (this.x / PART + corner % 2 * (BALL - 1)) / BRICK, row = (this.y / PART + corner / 2 * (BALL - 1) - TOP);
            if (row >= 0 && row < ROWS * THICK && column < COLUMNS && this.bricks[row / THICK * COLUMNS + column]) {
                this.bricks[row / THICK * COLUMNS + column] = false;
                this.left--;
                score(POINTS + POINTS / 2 * this.walls);
                sound(Sound.SCORE);
                return true;
            }
        }
        return false;
    }

    @Override
    public void draw(Canvas canvas) {
        canvas.box(0, 0, WIDTH, HEIGHT, NIGHT);
        for (int i = 0; i < this.bricks.length; i++) {
            if (this.bricks[i]) {
                int left = i % COLUMNS * BRICK, top = TOP + i / COLUMNS * THICK;
                canvas.box(left, top, BRICK - 1, THICK - 1, COLOURS[i / COLUMNS]);
                canvas.box(left, top + THICK - 2, BRICK - 1, 1, SHADE);
            }
        }
        canvas.box(this.bat, BAT_Y, BAT, BAT_HEIGHT, STEEL);
        canvas.box(this.x / PART, this.y / PART, BALL, BALL, WHITE);
        for (int i = 1; i < this.balls; i++) {
            canvas.box(WIDTH - i * (BALL + 2), 3, BALL, BALL, WHITE);
        }
    }
}
