package io.github.nishiki001.rttc.content.electric;

import io.github.nishiki001.rttc.electric.ElectricBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.Outlets;
import io.github.nishiki001.rttc.electric.StorePort;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class PowerTerminalBlockEntity extends ElectricBlockEntity {
    public final StorePort port = new StorePort(this, ElectricPort.Role.SOURCE, Voltage.HIGH, this.energy, true);
    private final Outlets outlets = new Outlets(this);

    public PowerTerminalBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.POWER_TERMINAL.get(), pos, state, GeneratorBlockEntity.store(AlternatorBlockEntity.WATTS));
    }

    @Override
    public void serverTick() {
        this.outlets.run();
    }
}
