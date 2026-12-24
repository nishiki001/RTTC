package io.github.nishiki001.rttc.content.rail;

import io.github.nishiki001.rttc.electric.ElectricBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.electric.StorePort;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;

/** Lies below a Maglev Rail and charges the trains that come over it. They ask; it does nothing by itself. */
public class MaglevFeederBlockEntity extends ElectricBlockEntity implements Described {
    /** Enough for two trains, one after the other. */
    static final int CAPACITY = 2 * Maglev.RANGE * Maglev.JOULES;
    /** With this it is full again in 51 seconds. */
    static final int WATTS = 20_000;

    public final StorePort port = new StorePort(this, ElectricPort.Role.MACHINE, Voltage.HIGH, this.energy, true);

    public MaglevFeederBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MAGLEV_FEEDER.get(), pos, state, new EnergyStore(CAPACITY, WATTS / 20.0));
    }

    @Override
    public void serverTick() {} // the cables and the trains do everything

    double take(double joules) {
        double taken = this.energy.use(joules);
        if (taken > 0) {
            setChanged();
        }
        return taken;
    }

    @Override
    public Component describe() {
        return !this.level.getBlockState(this.worldPosition.above()).is(ModBlocks.MAGLEV_RAIL) ? Component.translatable("message.rttc.maglev_feeder.no_rail")
                : Component.translatable("message.rttc.maglev_feeder.holds", (int) (this.energy.energy() / Maglev.JOULES));
    }
}
