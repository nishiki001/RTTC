package io.github.nishiki001.rttc.electric;

import javax.annotation.Nullable;

/** A multiblock with {@link EnergyHatchBlockEntity energyHatches} in its walls. It looks for them itself and tells them that they belong to it. */
public interface EnergyHatchOwner {
    /** What they give out or fill, or null while it doesn't work. */
    @Nullable
    EnergyStore hatchStore();

    /** What they are to the cables. When this changes, every terminal has to be {@link EnergyHatchBlockEntity#connect connected} again. */
    ElectricPort.Role hatchRole();

    /** Each of them offers only its part of what is in here, or two on the same cables would sell it twice. */
    int energyHatches();

    /** What all of them together let through into superconducting cables, in J a tick. */
    default double mostThroughHatches() {
        return Double.MAX_VALUE;
    }
}
