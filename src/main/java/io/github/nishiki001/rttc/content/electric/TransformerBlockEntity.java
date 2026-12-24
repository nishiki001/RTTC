package io.github.nishiki001.rttc.content.electric;

import io.github.nishiki001.rttc.electric.ElectricBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.electric.Outlets;
import io.github.nishiki001.rttc.electric.StorePort;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** A machine for one voltage and a source for the other. What comes in goes from one small store into the other. */
public class TransformerBlockEntity extends ElectricBlockEntity implements Described {
    public static final int WATTS = 10_000;

    protected final EnergyStore input;
    private final StorePort highIn, lowOut, lowIn, highOut;
    private final Outlets outlets = new Outlets(this);

    public TransformerBlockEntity(BlockPos pos, BlockState state) {
        this(ModBlockEntities.TRANSFORMER.get(), pos, state, Voltage.LOW, Voltage.HIGH, WATTS);
    }

    protected TransformerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, Voltage low, Voltage high, int watts) {
        super(type, pos, state, new EnergyStore(watts / 10.0, watts / 20.0));
        this.input = new EnergyStore(watts / 10.0, watts / 20.0);
        this.highIn = new HighPort(ElectricPort.Role.MACHINE, high, this.input);
        this.lowOut = new StorePort(this, ElectricPort.Role.SOURCE, low, this.energy, true);
        this.lowIn = new StorePort(this, ElectricPort.Role.MACHINE, low, this.input, true);
        this.highOut = new HighPort(ElectricPort.Role.SOURCE, high, this.energy);
    }

    private final class HighPort extends StorePort {
        HighPort(Role role, Voltage voltage, EnergyStore store) {
            super(TransformerBlockEntity.this, role, voltage, store, true);
        }

        @Override
        protected double rate() {
            return highRate();
        }
    }

    /** What gets through the side with the high voltage, in J a tick. */
    protected double highRate() {
        return this.input.rate;
    }

    /** With a redstone signal. */
    protected final boolean stepsUp() {
        return getBlockState().getValue(TransformerBlock.POWERED);
    }

    /** The one with the high voltage; all others have the low one. */
    protected Direction highSide() {
        return getBlockState().getValue(TransformerBlock.FACING);
    }

    /** The part that isn't lost. With 0 it takes nothing. */
    protected double kept() {
        return 1;
    }

    /** What comes in, in W. */
    protected int received() {
        return (stepsUp() ? this.lowIn : this.highIn).received();
    }

    @Nullable
    public ElectricPort port(@Nullable Direction side) {
        if (side == null) {
            return null;
        }
        boolean high = side == highSide();
        return stepsUp() ? high ? this.highOut : this.lowIn : high ? this.highIn : this.lowOut;
    }

    @Override
    public void serverTick() {
        double kept = kept();
        this.input.setOpen(kept > 0);
        if (kept > 0 && this.input.energy() > 0) {
            this.energy.add(this.input.use((this.energy.capacity() - this.energy.energy()) / kept) * kept);
        }
        this.outlets.run();
    }

    @Override
    public Component describe() {
        return Component.translatable(stepsUp() ? "message.rttc.transformer.up" : "message.rttc.transformer.down", received());
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putDouble("input", this.input.energy());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.input.set(tag.getDouble("input"));
    }
}
