package io.github.nishiki001.rttc.content.electric;

import net.minecraft.world.level.block.Block;

/** A coil on an iron core, a part of multiblocks. The alternator adds up what its own make. */
public class WindingBlock extends Block {
    /** In W for each rad/s, as one of the five in an alternator. It gets 3200 W from the shaft, so the best one loses nothing. */
    public static final int COPPER = 2400, GOLD = 2720, SUPERCONDUCTING = 3200;

    public final int watts;

    public WindingBlock(int watts, Properties properties) {
        super(properties);
        this.watts = watts;
    }
}
