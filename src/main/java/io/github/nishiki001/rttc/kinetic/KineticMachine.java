package io.github.nishiki001.rttc.kinetic;

import javax.annotation.Nullable;
import net.minecraft.network.chat.Component;

/** A block entity that makes or uses power. Asked often, so the answers must be ready-made. */
public interface KineticMachine {
    /** Power made right now, in Nm. */
    default int supply() {
        return 0;
    }

    /**
     * Which way a source with {@link KineticPart#REVERSED} is pushed: 1 or -1, or 0 if it goes along with the others. Those that lie along
     * the same axis and disagree cancel out.
     */
    default int direction() {
        return 0;
    }

    /** How fast a source turns, in rad/s; never changes. Sources of different speeds can't push the same shafts. */
    default int speed() {
        return 1;
    }

    /** Power needed right now, in Nm. If all machines together need more than there is, everything stops. */
    default int demand() {
        return 0;
    }

    /** For a machine that is content with less: how much it takes, in Nm, of what the others leave. It never stops the shafts. */
    default int takes() {
        return 0;
    }

    /** What to tell the player instead of the power on the shafts, or null. */
    @Nullable
    default Component details() {
        return null;
    }

    /** Why it doesn't work, for the player, or null. */
    @Nullable
    default Component problem() {
        return null;
    }
}
