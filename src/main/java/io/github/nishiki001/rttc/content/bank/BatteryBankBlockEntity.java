package io.github.nishiki001.rttc.content.bank;

import io.github.nishiki001.rttc.content.gauge.Reading;
import io.github.nishiki001.rttc.electric.ElectricBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyHatchBlockEntity;
import io.github.nishiki001.rttc.electric.EnergyHatchOwner;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.multiblock.MultiblockSizes;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;

/** Holds what all its cells can. Once a second it looks at its cells; the {@link EnergyHatchBlockEntity energyHatches} do the rest. */
public class BatteryBankBlockEntity extends ElectricBlockEntity implements EnergyHatchOwner, Described, Reading.Source {
    private static final int INTERVAL = 20;

    private final MultiblockSizes sizes = new MultiblockSizes(BatteryBankBlock.SIZES);
    private boolean whole, looked;
    private int cells, energyHatches;
    private double saved, before; // in J: at the last tick, and at the last look
    private int watts; // what came in since the look before, less what went out

    public BatteryBankBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BATTERY_BANK.get(), pos, state, new EnergyStore(0, Double.MAX_VALUE));
    }

    @Override
    public void serverTick() {
        if (!this.looked || Math.floorMod(this.level.getGameTime() + this.worldPosition.hashCode(), INTERVAL) == 0) {
            this.watts = this.looked ? (int) Math.round(this.energy.energy() - this.before) : 0;
            this.before = this.energy.energy();
            look();
        }
        if (this.energy.energy() != this.saved) {
            this.saved = this.energy.energy();
            this.level.blockEntityChanged(this.worldPosition);
        }
    }

    /** While something is missing it keeps what it has. Cells that are gone for good took their part with them. */
    void look() {
        this.looked = true;
        Direction facing = getBlockState().getValue(BatteryBankBlock.FACING);
        this.whole = find(facing);
        if (!this.whole) {
            return;
        }
        this.cells = this.energyHatches = 0;
        long[] joules = {0};
        this.sizes.pattern().forEach(this.worldPosition, facing, (pos, part) -> {
            if (this.level.getBlockState(pos).getBlock() instanceof BatteryCellBlock cell) {
                joules[0] += cell.joules;
                this.cells++;
            } else if (this.level.getBlockEntity(pos) instanceof EnergyHatchBlockEntity terminal) {
                terminal.connect(this);
                this.energyHatches++;
            }
        });
        if (joules[0] != this.energy.capacity()) {
            this.energy.resize(joules[0]);
            setChanged();
        }
    }

    /** Every bank has a narrower one inside, so the widest one counts. And it only becomes narrower when no cell is left outside: one that is just missing must not cost what the others hold. */
    private boolean find(Direction facing) {
        int before = this.sizes.current(), rows = BatteryBankBlock.MOST_ROWS;
        if (this.sizes.look(this.level, this.worldPosition, facing) != MultiblockPattern.Status.FORMED) {
            return false;
        }
        int now = this.sizes.current();
        while (now + rows < BatteryBankBlock.SIZES.size() && BatteryBankBlock.SIZES.get(now + rows).status(this.level, this.worldPosition, facing) == MultiblockPattern.Status.FORMED) {
            now += rows;
        }
        if (now / rows < before / rows && hasCellsOutside(BatteryBankBlock.SIZES.get(before), BatteryBankBlock.SIZES.get(now), facing)) {
            this.sizes.setCurrent(before);
            return false;
        }
        this.sizes.setCurrent(now);
        return true;
    }

    private boolean hasCellsOutside(MultiblockPattern wide, MultiblockPattern narrow, Direction facing) {
        boolean[] found = {false};
        wide.forEach(this.worldPosition, facing, (pos, part) -> found[0] |= this.level.getBlockState(pos).getBlock() instanceof BatteryCellBlock && !narrow.isWall(this.worldPosition, facing, pos));
        return found[0];
    }

    @Override
    public Reading reading() {
        return Reading.of("energy", this.energy.energy() / 1000, this.energy.capacity() / 1000);
    }

    boolean isWhole() {
        return this.whole && !isRemoved();
    }

    @Nullable
    @Override
    public EnergyStore hatchStore() {
        return isWhole() ? this.energy : null;
    }

    @Override
    public ElectricPort.Role hatchRole() {
        return ElectricPort.Role.STORAGE;
    }

    @Override
    public int energyHatches() {
        return this.energyHatches;
    }

    @Override
    public Component describe() {
        return !isWhole() ? Component.translatable("message.rttc.battery_bank.incomplete") : this.energyHatches == 0 ? Component.translatable("message.rttc.battery_bank.no_terminal")
                : Component.translatable("message.rttc.battery_bank.running", this.cells, String.format(Locale.ROOT, "%+.1f", this.watts / 1000.0));
    }

    @Override
    protected void applyImplicitComponents(DataComponentInput input) {
        super.applyImplicitComponents(input);
        long joules = input.getOrDefault(ModDataComponents.BANK_ENERGY, 0L);
        this.energy.resize(Math.max(joules, this.energy.capacity()));
        this.energy.set(joules);
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        if (this.energy.energy() >= 1) {
            components.set(ModDataComponents.BANK_ENERGY, (long) this.energy.energy());
        }
    }

    @Override
    public void removeComponentsFromTag(CompoundTag tag) {
        super.removeComponentsFromTag(tag);
        tag.remove("energy");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putDouble("capacity", this.energy.capacity());
        tag.putInt("size", this.sizes.current());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        this.energy.resize(tag.getDouble("capacity")); // before what is in it
        super.loadAdditional(tag, registries);
        this.saved = this.energy.energy();
        this.sizes.setCurrent(tag.getInt("size"));
    }
}
