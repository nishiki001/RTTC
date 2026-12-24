package io.github.nishiki001.rttc.content.electric;

import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.kinetic.KineticMachine;
import io.github.nishiki001.rttc.kinetic.KineticNetwork;
import io.github.nishiki001.rttc.kinetic.KineticNetworks;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** Fills a store while the shaft turns, and needs no power while that is full: so nobody burns coal for electricity that nothing uses. */
abstract class GeneratorBlockEntity extends BlockEntity implements KineticMachine {
    static final int TOP_SPEED = 4;

    private final int power, watts;
    private boolean charging = true;
    private long lastTick = -100;

    /** power is in Nm, and watts what that makes for each rad/s. */
    GeneratorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int power, int watts) {
        super(type, pos, state);
        this.power = power;
        this.watts = watts;
    }

    /** In W for each rad/s. */
    int watts() {
        return this.watts;
    }

    /** Big enough for 2 seconds at the highest speed. */
    static EnergyStore store(int watts) {
        return new EnergyStore(watts * TOP_SPEED * 2, watts * TOP_SPEED / 20.0);
    }

    /** Which part of its power it gets while everything turns. */
    double share(KineticNetwork network) {
        return 1;
    }

    /** What it fills now, or null while it can't work. */
    @Nullable
    abstract EnergyStore store();

    /** What holds the store, so that it is saved. */
    abstract BlockPos storePos();

    @Override
    public int demand() {
        return wants();
    }

    /** Its power while there is room, in Nm. */
    final int wants() {
        return this.charging && this.level != null && this.level.getGameTime() - this.lastTick <= 1 ? this.power : 0;
    }

    @Nullable
    @Override
    public Component details() {
        KineticNetwork network = KineticNetworks.at((ServerLevel) this.level, this.worldPosition);
        return network == null || network.speed() == 0 ? null
                : this.charging ? Component.translatable("message.rttc.dynamo.running", (int) (watts() * network.speed() * share(network))) : Component.translatable("message.rttc.dynamo.idle");
    }

    void serverTick() {
        EnergyStore store = store();
        if (store == null) {
            return;
        }
        ServerLevel level = (ServerLevel) this.level;
        this.lastTick = level.getGameTime();
        if (this.charging) {
            KineticNetwork network = KineticNetworks.at(level, this.worldPosition);
            int speed = network == null ? 0 : network.speed();
            if (speed > 0) {
                store.add(watts() * speed * share(network) / 20.0);
                level.blockEntityChanged(storePos());
            }
        }
        this.charging = store.needsMore(this.charging);
    }
}
