package io.github.nishiki001.rttc.content.teleport;

import javax.annotation.Nullable;
import net.minecraft.core.GlobalPos;

/** A block entity that a {@link LinkingToolItem} joins with one other, wherever that is. */
public interface Linkable {
    /** The other one, or null. */
    @Nullable
    GlobalPos target();

    /** Null to forget it. */
    void setTarget(@Nullable GlobalPos target);

    /** Whether the two belong together. */
    boolean fits(Linkable other);
}
