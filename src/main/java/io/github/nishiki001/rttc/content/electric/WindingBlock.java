package io.github.nishiki001.rttc.content.electric;

import net.minecraft.world.level.block.Block;

/** A coil on an iron core, a part of multiblocks. Those add up what their coils are good for. */
public class WindingBlock extends Block {
    /** In W for each rad/s, as one of the five in an alternator. Its part of the shaft is 3200 W; the best one only loses the 2% that go into the bearings. */
    public static final int COPPER = 2400, GOLD = 2720, SUPERCONDUCTING = 3136;

    /** As much as there is on its part of the shaft. */
    public static final int PERFECT = 3200;
    public final int watts;
    /** The part of the power that a transformer with these keeps. A line has two of them, so they lose less than an alternator. */
    public final double kept;

    public WindingBlock(int watts, double kept, Properties properties) {
        super(properties);
        this.watts = watts;
        this.kept = kept;
    }
}
