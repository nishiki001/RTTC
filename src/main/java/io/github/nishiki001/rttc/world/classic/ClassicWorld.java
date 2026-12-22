package io.github.nishiki001.rttc.world.classic;

import net.minecraft.server.MinecraftServer;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

/** Whether the world being played is a Classic one. Set by the server when it starts and on clients while they join. */
public final class ClassicWorld {
    private static volatile boolean active;

    private ClassicWorld() {}

    public static boolean active() {
        return active;
    }

    public static void setActive(boolean classic) {
        active = classic;
    }

    static boolean isClassic(MinecraftServer server) {
        return server.overworld().getChunkSource().getGenerator().getBiomeSource() instanceof ClassicBiomeSource;
    }

    public static void onServerStarted(ServerStartedEvent event) {
        active = isClassic(event.getServer());
    }

    public static void onServerStopped(ServerStoppedEvent event) {
        active = false; // the next world's data is loaded before it starts, and must not see the old value
    }
}
