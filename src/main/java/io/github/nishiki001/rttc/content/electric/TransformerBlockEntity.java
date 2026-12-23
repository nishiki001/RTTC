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
    /** Of the one between 100 V and 1000 V, and of the one for power lines: more than a turbine makes. */
    public static final int WATTS = 10_000, LINE_WATTS = 200_000;

    private final StorePort highIn, lowOut, lowIn, highOut;
    private final Outlets outlets = new Outlets(this);

    public TransformerBlockEntity(BlockPos pos, BlockState state) {
        this(pos, state, (TransformerBlock) state.getBlock());
    }

    private TransformerBlockEntity(BlockPos pos, BlockState state, TransformerBlock block) {
        super(ModBlockEntities.TRANSFORMER.get(), pos, state, new EnergyStore(block.watts / 10.0, block.watts / 20.0));
        this.highIn = port(ElectricPort.Role.MACHINE, block.high);
        this.lowOut = port(ElectricPort.Role.SOURCE, block.low);
        this.lowIn = port(ElectricPort.Role.MACHINE, block.low);
        this.highOut = port(ElectricPort.Role.SOURCE, block.high);
    }

    private StorePort port(ElectricPort.Role role, Voltage voltage) {
        return new StorePort(this, role, voltage, this.energy, true);
    }

    private boolean stepsUp() {
        return getBlockState().getValue(TransformerBlock.POWERED);
    }

    /** For cables, or for power lines: the port at this side if it is one for them. */
    @Nullable
    public ElectricPort port(@Nullable Direction side, boolean line) {
        ElectricPort port = port(side);
        return port != null && line == (port.voltage() == Voltage.LINE) ? port : null;
    }

    @Nullable
    private ElectricPort port(@Nullable Direction side) {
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
        return Component.translatable(stepsUp() ? "message.rttc.transformer.up" : "message.rttc.transformer.down", (stepsUp() ? this.lowIn : this.highIn).received(),
                this.lowIn.voltage().volts, this.highIn.voltage().volts);
    }
}
