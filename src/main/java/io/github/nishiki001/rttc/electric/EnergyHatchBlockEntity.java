package io.github.nishiki001.rttc.electric;

import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import net.minecraft.world.level.Level;
import net.minecraft.core.Direction;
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

/** In the wall of every large electric machine: power goes in and out here, with the voltage that a player has chosen, or without a limit through superconducting cables. */
public class EnergyHatchBlockEntity extends BlockEntity implements Panelled, ElectricBlock.Ticking, Described {
    /** Through ordinary cables: as much as a line transformer takes. */
    public static final int WATTS = 200_000;

    @Nullable
    private EnergyHatchOwner owner; // it looks for its energyHatches once a second, so this isn't saved
    private StorePort port = new BankPort(ElectricPort.Role.STORAGE, Voltage.LOW, false);
    private StorePort superPort = new BankPort(ElectricPort.Role.STORAGE, Voltage.HIGH, true);
    private final Outlets outlets = new Outlets(this);

    public EnergyHatchBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ENERGY_HATCH.get(), pos, state);
    }

    private final class BankPort extends StorePort {
        private final boolean cold;

        BankPort(Role role, Voltage voltage, boolean cold) {
            super(EnergyHatchBlockEntity.this, role, voltage, null, true, WATTS / 20.0);
            this.cold = cold;
        }

        @Nullable
        @Override
        public EnergyStore store() {
            return owner == null ? null : owner.hatchStore();
        }

        @Override
        protected int shares() {
            return Math.max(1, owner.energyHatches());
        }

        @Override
        protected double rate() {
            return this.cold ? owner.mostThroughHatches() / shares() : super.rate();
        }
    }

    public void connect(EnergyHatchOwner owner) {
        this.owner = owner;
        if (this.port.role() != owner.hatchRole()) {
            setPorts(owner.hatchRole(), this.port.voltage());
        }
    }

    /** For a controller whose shape is complete. Returns how many of them are in its walls. */
    public static int connectAll(Level level, MultiblockPattern pattern, BlockPos controller, Direction facing, EnergyHatchOwner owner) {
        int[] found = {0};
        pattern.forEach(controller, facing, (pos, part) -> {
            if (part.optional() && level.getBlockEntity(pos) instanceof EnergyHatchBlockEntity hatch) {
                hatch.connect(owner);
                found[0]++;
            }
        });
        return found[0];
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

    public void setVoltage(Voltage voltage) {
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
        return Component.translatable(this.owner == null ? "message.rttc.energy_hatch.no_machine" : this.port.store() == null ? "message.rttc.energy_hatch.waits" : "message.rttc.energy_hatch.running", this.port.voltage().volts, WATTS / 1000);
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
