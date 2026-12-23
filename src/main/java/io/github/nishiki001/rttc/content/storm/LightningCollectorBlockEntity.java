package io.github.nishiki001.rttc.content.storm;

import io.github.nishiki001.rttc.electric.ElectricBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.electric.Outlets;
import io.github.nishiki001.rttc.electric.StorePort;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;

/** Keeps what the lightning brought until the cables have taken it away. */
public class LightningCollectorBlockEntity extends ElectricBlockEntity implements Described {
    /** In J: one strike, and room for two. */
    public static final int STRIKE = 500_000, CAPACITY = 2 * STRIKE;
    public static final int WATTS = 20_000;

    public final StorePort port = new StorePort(this, ElectricPort.Role.SOURCE, Voltage.HIGH, this.energy, true);
    private final Outlets outlets = new Outlets(this);

    public LightningCollectorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.LIGHTNING_COLLECTOR.get(), pos, state, new EnergyStore(CAPACITY, WATTS / 20.0));
    }

    void strike() {
        this.energy.add(STRIKE);
        setChanged();
    }

    @Override
    public void serverTick() {
        if (this.energy.energy() > 0) {
            this.outlets.run();
        }
    }

    @Override
    public Component describe() {
        return this.energy.energy() == 0 ? Component.translatable("message.rttc.lightning_collector.empty") : Component.translatable("message.rttc.lightning_collector", Math.round(this.energy.energy() / 1000), CAPACITY / 1000);
    }
}
