package io.github.nishiki001.rttc.content.logic;

import java.util.Locale;
import net.minecraft.util.StringRepresentable;

/** What a logic plate does with its signals from the left, the right and behind. */
public enum LogicMode implements StringRepresentable {
    AND, OR, XOR, NOR, LATCH, TOGGLE, PULSE, CLOCK;

    private final String id = name().toLowerCase(Locale.ROOT);

    /** Those that look at the signal behind them, and remember whether it was there. */
    boolean remembers() {
        return this == TOGGLE || this == PULSE || this == CLOCK;
    }

    boolean hasTime() {
        return this == PULSE || this == CLOCK;
    }

    /** Not for pulse and clock, which depend on the time. */
    boolean next(boolean on, boolean left, boolean right, boolean back, boolean before) {
        return switch (this) {
            case AND -> left && right;
            case OR -> left || right || back;
            case XOR -> left != right;
            case NOR -> !(left || right || back);
            case LATCH -> left == right ? on : left;
            case TOGGLE -> on != (back && !before);
            case PULSE, CLOCK -> on;
        };
    }

    @Override
    public String getSerializedName() {
        return this.id;
    }
}
