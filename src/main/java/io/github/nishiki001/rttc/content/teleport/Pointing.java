package io.github.nishiki001.rttc.content.teleport;

import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;

/** For the {@link LinkingToolItem}: leads to any block, which knows nothing about it. Unlike a {@link Linkable}, it is always clicked first. */
public interface Pointing {
    /** Returns what to tell the player. */
    String pointTo(ServerLevel level, GlobalPos there);
}
