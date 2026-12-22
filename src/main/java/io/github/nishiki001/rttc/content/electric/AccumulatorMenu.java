package io.github.nishiki001.rttc.content.electric;

import io.github.nishiki001.rttc.machine.MachineMenu;
import io.github.nishiki001.rttc.registry.ModMenus;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;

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
        addSlot(new LimitedSlot(accumulator, AccumulatorBlockEntity.CHARGED, 134, 35, 1, s -> AccumulatorBlockEntity.fits(AccumulatorBlockEntity.CHARGED, s)));
        addSlot(new LimitedSlot(accumulator, AccumulatorBlockEntity.EMPTIED, 26, 35, 1, s -> AccumulatorBlockEntity.fits(AccumulatorBlockEntity.EMPTIED, s)));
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
}
