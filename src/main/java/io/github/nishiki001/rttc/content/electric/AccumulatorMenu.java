package io.github.nishiki001.rttc.content.electric;

import io.github.nishiki001.rttc.machine.MachineMenu;
import io.github.nishiki001.rttc.registry.ModMenus;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class AccumulatorMenu extends MachineMenu {
    private final Container accumulator;
    private final ContainerData data;

    public AccumulatorMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, new SimpleContainer(AccumulatorBlockEntity.SLOTS), new SimpleContainerData(AccumulatorBlockEntity.DATA_SIZE));
    }

    AccumulatorMenu(int containerId, Inventory inventory, Container accumulator, ContainerData data) {
        super(ModMenus.ACCUMULATOR.get(), containerId);
        this.accumulator = accumulator;
        this.data = data;
        addSlot(new EnergySlot(accumulator, AccumulatorBlockEntity.CHARGED, 134, 35));
        addSlot(new EnergySlot(accumulator, AccumulatorBlockEntity.EMPTIED, 26, 35));
        addPlayerSlots(inventory, AccumulatorBlockEntity.SLOTS, 8, 84);
        addDataSlots(data);
    }

    /** In J. */
    public int energy() {
        return this.data.get(AccumulatorBlockEntity.DATA_ENERGY) * AccumulatorBlockEntity.DATA_UNIT;
    }

    public boolean isCharging() {
        return this.data.get(AccumulatorBlockEntity.DATA_CHARGING) != 0;
    }

    public boolean isEmptying() {
        return this.data.get(AccumulatorBlockEntity.DATA_EMPTYING) != 0;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.accumulator.stillValid(player);
    }

    private static final class EnergySlot extends Slot {
        EnergySlot(Container accumulator, int slot, int x, int y) {
            super(accumulator, slot, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return AccumulatorBlockEntity.fits(getContainerSlot(), stack);
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }
    }
}
