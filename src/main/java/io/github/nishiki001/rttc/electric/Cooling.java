package io.github.nishiki001.rttc.electric;

/**
 * How cold a superconducting cable is, and how much it carries because of that. It gets warmer by itself, which is worked out when somebody asks. Close to
 * {@link #CRITICAL} it can carry less and less, and from there on nothing. More than it can carry breaks its superconductivity.
 */
public final class Cooling {
    /** In K: without cooling, where it stops working, and as cold as liquid nitrogen. */
    public static final double ROOM = 293, CRITICAL = 92, COLDEST = 77;
    /** What it carries at its coldest, in J a tick: 20 MW, so that even the largest strike gets through while it lasts. */
    public static final double MOST = 1_000_000;
    /** The part of the way to what is around it that it gets warmer in a tick: about 1.1 K a second when it is cold. */
    private static final double WARMING = 0.00026;
    /** So many J warm it by 1 K. */
    private static final double JOULES = 2_400_000;
    /** In K: as warm as it gets when too much current breaks its superconductivity. A cryostat needs two or three seconds to cool that. */
    static final double BROKEN = 120;

    /** In K: on the ice cap of Mars, where a cable gets warmer only a third as fast. */
    public static final double FROST = 149;

    private double kelvin = ROOM, around = ROOM;
    private long at;

    public double kelvin(long now) {
        if (now > this.at) {
            this.kelvin = this.around - (this.around - this.kelvin) * Math.pow(1 - WARMING, now - this.at);
        }
        this.at = now;
        return this.kelvin;
    }

    /** In J a tick: the critical current of a superconductor falls with the square of its temperature. */
    public double limit(long now) {
        return limitAt(kelvin(now));
    }

    public static double limitAt(double kelvin) {
        return Math.max(0, MOST * (1 - square(kelvin / CRITICAL)) / (1 - square(COLDEST / CRITICAL)));
    }

    private static double square(double value) {
        return value * value;
    }

    /** How warm it is where the cable lies, in K. */
    public void setAround(long now, double kelvin) {
        kelvin(now);
        this.around = kelvin;
    }

    /** Never below what nitrogen can do. */
    public void cool(long now, double kelvins) {
        this.kelvin = Math.max(COLDEST, kelvin(now) - kelvins);
    }

    /** For cables that were already this cold before somebody changed something about them. */
    public void remember(long now, double kelvin) {
        this.kelvin = Math.max(COLDEST, Math.min(kelvin(now), kelvin));
    }

    void quench(long now) {
        this.kelvin = Math.max(BROKEN, kelvin(now));
    }

    void carried(double joules) {
        this.kelvin = Math.min(ROOM, this.kelvin + joules / JOULES);
    }
}
