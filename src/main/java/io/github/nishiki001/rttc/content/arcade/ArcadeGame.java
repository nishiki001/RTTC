package io.github.nishiki001.rttc.content.arcade;

import java.util.function.LongFunction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.LegacyRandomSource;

/**
 * A little game, one step for each tick. With the same seed and the same keys it always goes the same way, so it only uses its own dice, and of Math nothing
 * that computers may work out differently (StrictMath has the sine): the player's computer shows it at once, and the server plays it again to know the score.
 */
public abstract class ArcadeGame {
    public static final int WIDTH = 144, HEIGHT = 104;
    /** Bits of the keys that are down. */
    public static final int LEFT = 1, RIGHT = 2, UP = 4, DOWN = 8, FIRE = 16;

    /** What can be played. Scores are saved under the name. */
    public enum Title {
        WORM(WormGame::new), BRICKS(BricksGame::new), MOON_BUGGY(MoonBuggyGame::new), PINBALL(PinballGame::new);

        private final LongFunction<ArcadeGame> start;

        Title(LongFunction<ArcadeGame> start) {
            this.start = start;
        }

        public ArcadeGame start(long seed) {
            return this.start.apply(seed);
        }
    }

    public enum Sound { NONE, SCORE, HIT, JUMP, OVER }

    /** Where it is drawn: the corner at the top left is 0, 0. */
    public interface Canvas {
        void box(int x, int y, int width, int height, int colour);
    }

    protected final RandomSource random;
    protected int ticks;
    private int score, before;
    private boolean over;
    private Sound sound = Sound.NONE;

    protected ArcadeGame(long seed) {
        this.random = new LegacyRandomSource(seed);
    }

    /** pressed are the keys that weren't down a tick ago. */
    protected abstract void step(int keys, int pressed);

    public abstract void draw(Canvas canvas);

    public final void tick(int keys) {
        this.sound = Sound.NONE;
        if (!this.over) {
            this.ticks++;
            step(keys, keys & ~this.before);
            this.before = keys;
        }
    }

    protected final void score(int points) {
        this.score += points;
    }

    protected final void sound(Sound sound) {
        this.sound = sound;
    }

    protected final void end() {
        this.over = true;
        this.sound = Sound.OVER;
    }

    public final int score() {
        return this.score;
    }

    public final boolean isOver() {
        return this.over;
    }

    /** Of the last tick. */
    public final Sound sound() {
        return this.sound;
    }
}
