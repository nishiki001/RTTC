package io.github.nishiki001.rttc.content.bank;

import io.github.nishiki001.rttc.electric.ElectricBlock;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.electric.Outlets;
import io.github.nishiki001.rttc.electric.StorePort;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.machine.Panelled;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** Power goes in and out here, with the voltage that a player has chosen, or without a limit through superconducting cables. */
public class BankTerminalBlockEntity extends BlockEntity implements Panelled, ElectricBlock.Ticking, Described {
    /** Through ordinary cables: as much as a line transformer takes. */
    public static final int WATTS = 200_000;

    @Nullable
    private TerminalOwner owner; // it looks for its terminals once a second, so this isn't saved
    private StorePort port = new BankPort(ElectricPort.Role.STORAGE, Voltage.LOW, false);
    private StorePort superPort = new BankPort(ElectricPort.Role.STORAGE, Voltage.HIGH, true);
    private final Outlets outlets = new Outlets(this);

    public BankTerminalBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BANK_TERMINAL.get(), pos, state);
    }

    private final class BankPort extends StorePort {
        private final boolean cold;

        BankPort(Role role, Voltage voltage, boolean cold) {
            super(BankTerminalBlockEntity.this, role, voltage, null, true, WATTS / 20.0);
            this.cold = cold;
        }

        @Nullable
        @Override
        public EnergyStore store() {
            return owner == null ? null : owner.terminalStore();
        }

        @Override
        protected int shares() {
            return Math.max(1, owner.terminals());
        }

        @Override
        protected double rate() {
            return this.cold ? owner.mostThroughTerminals() / shares() : super.rate();
        }
    }

    public void connect(TerminalOwner owner) {
        this.owner = owner;
        if (this.port.role() != owner.terminalRole()) {
            setPorts(owner.terminalRole(), this.port.voltage());
        }
    }

    /** The cables ask for the new ones, because the old ones are no longer true. */
    private void setPorts(ElectricPort.Role role, Voltage voltage) {
        this.port = new BankPort(role, voltage, false);
        this.superPort = new BankPort(role, Voltage.HIGH, true);
        invalidateCapabilities();
        setChanged();
    }

    public StorePort superPort() {
        return this.superPort;
    }

    public StorePort port() {
        return this.port;
    }

    void setVoltage(Voltage voltage) {
        setPorts(this.port.role(), voltage);
    }

    @Override
    public void serverTick() {
        if (this.port.store() != null) {
            this.outlets.run();
        }
    }

    @Override
    public Component describe() {
        return Component.translatable(this.port.store() == null ? "message.rttc.bank_terminal.no_bank" : "message.rttc.bank_terminal.running", this.port.voltage().volts, WATTS / 1000);
    }

    @Override
    public void panel(Panel panel) {
        panel.energy(this.port::store);
        panel.button(() -> Component.translatable("gui.rttc.panel.volts", this.port.voltage().volts),
                player -> setVoltage(this.port.voltage() == Voltage.LOW ? Voltage.HIGH : Voltage.LOW));
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("high", this.port.voltage() == Voltage.HIGH);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.port = new BankPort(this.port.role(), tag.getBoolean("high") ? Voltage.HIGH : Voltage.LOW, false);
    }
}
