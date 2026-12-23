package io.github.nishiki001.rttc.content.pipe;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/** The block entity of a pipe that takes things out of what it touches while an {@link ActuatorBlock} at its side drives it. */
interface Extractor {
    /** One stroke of the actuator. Returns whether anything moved, or could. */
    boolean extract(ServerLevel level, int force, boolean simulate);

    /** Why it can't work here, or null. */
    @Nullable
    Component problem(ServerLevel level);

    static Component noSource() {
        return Component.translatable("message.rttc.extractor.no_source");
    }

    static Component noGoal() {
        return Component.translatable("message.rttc.extractor.no_goal");
    }
}
