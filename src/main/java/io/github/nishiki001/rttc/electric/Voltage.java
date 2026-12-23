package io.github.nishiki001.rttc.electric;

/** The voltages there are. A higher one loses less in the cables, and breaks machines made for a lower one. */
public enum Voltage {
    LOW(100, 0.01), HIGH(1000, 0.001),
    /** Only in power lines, see {@link ElectricPort#LINE}. */
    LINE(10_000, 0.0001);

    public final int volts;
    /** The part of the power that is lost in each block of cable. */
    public final double loss;

    Voltage(int volts, double loss) {
        this.volts = volts;
        this.loss = loss;
    }
}
