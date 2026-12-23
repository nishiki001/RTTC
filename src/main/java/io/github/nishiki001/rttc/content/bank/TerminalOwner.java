package io.github.nishiki001.rttc.content.bank;

import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import javax.annotation.Nullable;

/** A multiblock with {@link BankTerminalBlockEntity terminals} in its walls. It looks for them itself and tells them that they belong to it. */
public interface TerminalOwner {
    /** What they give out or fill, or null while it doesn't work. */
    @Nullable
    EnergyStore terminalStore();

    /** What they are to the cables. When this changes, every terminal has to be {@link BankTerminalBlockEntity#connect connected} again. */
    ElectricPort.Role terminalRole();

    /** Each of them offers only its part of what is in here, or two on the same cables would sell it twice. */
    int terminals();

    /** What all of them together let through into superconducting cables, in J a tick. */
    default double mostThroughTerminals() {
        return Double.MAX_VALUE;
    }
}
