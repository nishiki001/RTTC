package io.github.nishiki001.rttc.content.electric;

import net.minecraft.world.level.block.Block;

/** A coil on an iron core, a part of multiblocks. The alternator adds up what its own make. */
public class WindingBlock extends Block {
    /** In W for each rad/s, as one of the five in an alternator. Its part of the shaft is 3200 W; the best one only loses the 2% that go into the bearings. */
    public static final int COPPER = 2400, GOLD = 2720, SUPERCONDUCTING = 3136;

    public final int watts;

    public WindingBlock(int watts, Properties properties) {
        super(properties);
        this.watts = watts;
    }
}
