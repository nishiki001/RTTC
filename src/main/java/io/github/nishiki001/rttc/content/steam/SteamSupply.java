package io.github.nishiki001.rttc.content.steam;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/** The steam side of a machine at a boiler: it starts when there is pressure and runs until there is none. Each machine keeps one. */
final class SteamSupply {
    @Nullable
    private BoilerBlockEntity boiler; // only good for the tick it was found in
    private boolean running;

    /** Every tick, before anything else. */
    void look(ServerLevel level, BlockPos pos) {
        this.boiler = BoilerBlockEntity.at(level, pos);
        this.running = this.boiler != null && this.boiler.hasPressure();
    }

    boolean isRunning() {
        return this.running;
    }

    /** One tick's worth of steam, right after {@link #look}. */
    boolean use() {
        this.running = this.boiler != null && this.boiler.takeSteam();
        return this.running;
    }

    @Nullable
    Component problem() {
        return this.running ? null : Component.translatable(this.boiler == null ? "message.rttc.steam.no_boiler" : "message.rttc.steam.no_steam");
    }
}
