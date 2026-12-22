package io.github.nishiki001.rttc.content.steam;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

/** The steam side of a machine at a boiler: it starts when there is pressure and runs until there is none. Each machine keeps one. */
final class SteamSupply {
    private final BlockEntity machine;
    @Nullable
    private BoilerBlockEntity boiler; // only good for the tick it was found in
    private boolean running;

    SteamSupply(BlockEntity machine) {
        this.machine = machine;
    }

    /** Every tick, before anything else. */
    void look(ServerLevel level, BlockPos pos) {
        this.boiler = BoilerBlockEntity.at(level, pos);
        run(this.boiler != null && (this.running || this.boiler.isReady()));
    }

    boolean isRunning() {
        return this.running;
    }

    /** One tick's worth of steam, right after {@link #look}. */
    boolean use() {
        run(this.running && this.boiler != null && this.boiler.takeSteam());
        return this.running;
    }

    private void run(boolean run) {
        if (this.running != run) {
            this.running = run;
            this.machine.setChanged();
        }
    }

    @Nullable
    Component problem() {
        return this.running ? null : Component.translatable(this.boiler == null ? "message.rttc.steam.no_boiler" : "message.rttc.steam.no_steam");
    }

    void save(CompoundTag tag) {
        tag.putBoolean("running", this.running);
    }

    void load(CompoundTag tag) {
        this.running = tag.getBoolean("running");
    }
}
