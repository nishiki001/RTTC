package io.github.nishiki001.rttc.kinetic;

import javax.annotation.Nullable;
import net.minecraft.network.chat.Component;

/** A block entity that makes or uses power. Asked often, so the answers must be ready-made. */
public interface KineticMachine {
    /** Power made right now, in Nm. */
    default int supply() {
        return 0;
    }

    /** Which way a source with {@link KineticPart#REVERSED} is pushed. Those that lie along the same axis and disagree cancel out. */
    default boolean pushesBackwards() {
        return false;
    }

    /** Power needed right now, in Nm; 0 while there is nothing to do. */
    default int demand() {
        return 0;
    }

    /** Why it doesn't work, for the player, or null. */
    @Nullable
    default Component problem() {
        return null;
    }
}
