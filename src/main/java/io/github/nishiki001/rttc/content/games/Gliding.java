package io.github.nishiki001.rttc.content.games;

import net.minecraft.util.Mth;

/**
 * How a model glider flies by itself. Its lift and its drag grow with the square of its speed, and at {@link #TRIM} the lift carries just what it weighs.
 * So it glides when it is as fast as that, bobs up and down when it isn't, and turns a loop when it is much faster.
 */
final class Gliding {
    /** In blocks a tick, and a tick squared. */
    static final double TRIM = 0.35, GRAVITY = 0.04;
    /** So many blocks forward for one down. */
    private static final double RATIO = 8;
    /** Below this it would turn on the spot. */
    private static final double SLOWEST = 0.08;

    /** Blocks a tick, and in radians how steeply up it goes. More than a quarter turn is on its back. */
    double speed, climb;

    Gliding(double speed, double climb) {
        this.speed = speed;
        this.climb = climb;
    }

    /** One tick. The gravity is a part of the earth's; without air nothing carries it. */
    void step(double gravity, boolean air) {
        double lift = air ? GRAVITY * Mth.square(this.speed / TRIM) : 0, weight = GRAVITY * gravity;
        double faster = -weight * Math.sin(this.climb) - lift / RATIO;
        this.climb += (lift - weight * Math.cos(this.climb)) / Math.max(SLOWEST, this.speed);
        this.speed = Math.max(0, this.speed + faster);
    }

    double forward() {
        return this.speed * Math.cos(this.climb);
    }

    double up() {
        return this.speed * Math.sin(this.climb);
    }
}
