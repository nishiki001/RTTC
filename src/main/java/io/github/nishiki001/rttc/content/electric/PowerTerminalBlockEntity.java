package io.github.nishiki001.rttc.content.electric;

import io.github.nishiki001.rttc.electric.ElectricBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.electric.Outlets;
import io.github.nishiki001.rttc.electric.StorePort;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class PowerTerminalBlockEntity extends ElectricBlockEntity {
    /** What it can give: as much as a steam turbine makes. */
    public static final int WATTS = 96_000;

    public final StorePort port = new StorePort(this, ElectricPort.Role.SOURCE, Voltage.HIGH, this.energy, true);
    private final Outlets outlets = new Outlets(this);

    public PowerTerminalBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.POWER_TERMINAL.get(), pos, state, new EnergyStore(WATTS * 2, WATTS / 20.0));
    }

    @Override
    public void serverTick() {
        this.outlets.run();
    }
}
