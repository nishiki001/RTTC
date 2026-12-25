package io.github.nishiki001.rttc.content.rail;

import io.github.nishiki001.rttc.electric.ElectricBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.electric.StorePort;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Lies below a rail and charges the locomotives that come over it. They ask; it does nothing by itself. */
public class MaglevFeederBlockEntity extends ElectricBlockEntity implements Described {
    /** Enough for two locomotives, one after the other. */
    static final int CAPACITY = 2 * SuperconductingLocomotive.CAPACITY;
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
        return !BaseRailBlock.isRail(this.level, this.worldPosition.above()) ? Component.translatable("message.rttc.maglev_feeder.no_rail")
                : Component.translatable("message.rttc.maglev_feeder.holds", (int) (this.energy.energy() / 1000), SuperconductingLocomotive.CAPACITY / 1000);
    }
}
