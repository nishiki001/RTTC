package io.github.nishiki001.rttc.content.electric;

import io.github.nishiki001.rttc.electric.ElectricBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.electric.Outlets;
import io.github.nishiki001.rttc.electric.StorePort;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.machine.Described;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** A small store that is a machine for one voltage and a source for the other. */
public class TransformerBlockEntity extends ElectricBlockEntity implements Described {
    public static final int WATTS = 10_000;

    private final StorePort highIn = port(ElectricPort.Role.MACHINE, Voltage.HIGH), lowOut = port(ElectricPort.Role.SOURCE, Voltage.LOW);
    private final StorePort lowIn = port(ElectricPort.Role.MACHINE, Voltage.LOW), highOut = port(ElectricPort.Role.SOURCE, Voltage.HIGH);
    private final Outlets outlets = new Outlets(this);

    public TransformerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TRANSFORMER.get(), pos, state, new EnergyStore(WATTS / 10.0, WATTS / 20.0));
    }

    private StorePort port(ElectricPort.Role role, Voltage voltage) {
        return new StorePort(this, role, voltage, this.energy, true);
    }

    private boolean stepsUp() {
        return getBlockState().getValue(TransformerBlock.POWERED);
    }

    @Nullable
    public ElectricPort port(@Nullable Direction side) {
        if (side == null) {
            return null;
        }
        boolean high = side == getBlockState().getValue(TransformerBlock.FACING);
        return stepsUp() ? high ? this.highOut : this.lowIn : high ? this.highIn : this.lowOut;
    }

    @Override
    public void serverTick() {
        this.outlets.run();
    }

    @Override
    public Component describe() {
        return Component.translatable(stepsUp() ? "message.rttc.transformer.up" : "message.rttc.transformer.down", (stepsUp() ? this.lowIn : this.highIn).received());
    }
}
