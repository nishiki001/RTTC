package io.github.nishiki001.rttc.electric;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;

/** The cables around a source or a storage. It runs them, because without one there is nothing to do. */
public final class Outlets {
    private static final int LOOK_INTERVAL = 20;

    private final BlockEntity owner;
    private final List<ElectricNetwork> networks = new ArrayList<>();
    private long lookAt;

    public Outlets(BlockEntity owner) {
        this.owner = owner;
    }

    /** Every tick. */
    public void run() {
        List<ElectricNetwork> networks = networks();
        for (int i = 0; i < networks.size(); i++) {
            networks.get(i).run();
        }
    }

    /** Cheap enough for every tick. */
    public List<ElectricNetwork> networks() {
        ServerLevel level = (ServerLevel) this.owner.getLevel();
        long now = level.getGameTime();
        boolean look = now >= this.lookAt;
        for (int i = 0; i < this.networks.size() && !look; i++) {
            look = this.networks.get(i).isGone();
        }
        if (look) {
            this.lookAt = now + LOOK_INTERVAL;
            this.networks.clear();
            for (Direction side : Direction.values()) {
                ElectricNetwork network = ElectricNetworks.at(level, this.owner.getBlockPos().relative(side));
                if (network != null && !this.networks.contains(network)) {
                    this.networks.add(network);
                }
            }
        }
        return this.networks;
    }
}
