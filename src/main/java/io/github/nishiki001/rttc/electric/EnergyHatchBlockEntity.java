package io.github.nishiki001.rttc.electric;

import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/** Too many volts destroy the hatch, not the machine. */
public class EnergyHatchBlockEntity extends ElectricBlockEntity {
    /** In J a tick. */
    private static final double RATE = 600;

    public final StorePort port = new StorePort(this, ElectricPort.Role.MACHINE, Voltage.LOW, this.energy, true);

    public EnergyHatchBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ENERGY_HATCH.get(), pos, state, new EnergyStore(10 * RATE, RATE));
    }

    /** For the controller. */
    public void empty(EnergyStore into) {
        double joules = this.energy.use(into.capacity() - into.energy());
        if (joules > 0) {
            into.add(joules);
            this.level.blockEntityChanged(this.worldPosition);
        }
    }

    @Override
    public void serverTick() {} // the cables and the controller do everything
}
