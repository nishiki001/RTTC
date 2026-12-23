package io.github.nishiki001.rttc.content.games;

import java.util.Arrays;

/** Ten frames with the usual points: a strike counts the next two balls again, a spare the next one. */
final class BowlingGame {
    static final int PINS = 10, FRAMES = 10;
    private int[] rolls;

    BowlingGame(int... rolls) {
        this.rolls = rolls;
    }

    int[] rolls() {
        return this.rolls;
    }

    void roll(int pins) {
        this.rolls = Arrays.copyOf(this.rolls, this.rolls.length + 1);
        this.rolls[this.rolls.length - 1] = pins;
    }

    private int roll(int index, int count) {
        int pins = 0;
        for (int i = index; i < Math.min(index + count, this.rolls.length); i++) {
            pins += this.rolls[i];
        }
        return pins;
    }

    /** The first ball of each frame, and after the last one where the next ball will be. */
    private int firstOf(int frame) {
        int first = 0;
        for (int i = 0; i < frame; i++) {
            first += first < this.rolls.length && this.rolls[first] == PINS ? 1 : 2;
        }
        return first;
    }

    /** From 0. The last one can have three balls. */
    int frame() {
        int frame = 0;
        while (frame < FRAMES - 1 && firstOf(frame + 1) <= this.rolls.length) {
            frame++;
        }
        return frame;
    }

    boolean isOver() {
        int last = firstOf(FRAMES - 1);
        return this.rolls.length >= last + (roll(last, 2) >= PINS ? 3 : 2);
    }

    /** Whether the same player throws again before anybody else. */
    boolean isFrameOpen() {
        return !isOver() && this.rolls.length > firstOf(frame());
    }

    int score() {
        int score = 0;
        for (int frame = 0; frame < FRAMES; frame++) {
            int first = firstOf(frame);
            score += roll(first, roll(first, 1) == PINS || roll(first, 2) == PINS ? 3 : 2);
        }
        return score;
    }
}
