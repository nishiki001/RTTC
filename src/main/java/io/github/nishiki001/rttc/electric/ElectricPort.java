package io.github.nishiki001.rttc.electric;

import io.github.nishiki001.rttc.RTTC;
import net.minecraft.core.Direction;
import net.neoforged.neoforge.capabilities.BlockCapability;
import org.jetbrains.annotations.Nullable;

/** Where cables connect to a block. Energy is in joules, always for one tick. */
public interface ElectricPort {
    BlockCapability<ElectricPort, @Nullable Direction> CAPABILITY = BlockCapability.createSided(RTTC.id("electric_port"), ElectricPort.class);

    /** The same for the insulators of power lines. They and the cables have nothing in common, so 10,000 V never get into a cable. */
    BlockCapability<ElectricPort, @Nullable Direction> LINE = BlockCapability.createSided(RTTC.id("line_port"), ElectricPort.class);

    /** The same for superconducting cables, which know no limit and only work while they are cold. */
    BlockCapability<ElectricPort, @Nullable Direction> SUPERCONDUCTING = BlockCapability.createSided(RTTC.id("superconducting_port"), ElectricPort.class);

    enum Role {
        SOURCE, MACHINE,
        /** Helps out when the sources can't keep up, and takes what they have left. */
        STORAGE
    }

    Role role();

    Voltage voltage();

    /** What a source or storage could give now. */
    double available();

    /** What a machine or storage would take now. */
    double wanted();

    void take(double joules);

    /** What arrives, of what was sent off; the part that got lost on the way is only for the player to see. */
    void give(double joules, double lost);

    /** The cables have more volts than it can take. */
    void overvoltage();
}
